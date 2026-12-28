package app.vanshajpahwa.sonora.viewModel

import androidx.lifecycle.viewModelScope
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.data.model.searchResult.songs.Thumbnail
import app.vanshajpahwa.domain.repository.AlbumRepository
import app.vanshajpahwa.domain.repository.ArtistRepository
import app.vanshajpahwa.domain.repository.LocalPlaylistRepository
import app.vanshajpahwa.domain.repository.PlaylistRepository
import app.vanshajpahwa.domain.repository.SearchRepository
import app.vanshajpahwa.domain.repository.SongRepository
import app.vanshajpahwa.domain.utils.Resource
import app.vanshajpahwa.domain.utils.isRadioPlaylistId
import app.vanshajpahwa.domain.utils.toTrack
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.downloaded
import app.vanshajpahwa.sonora.resources.favorite
import app.vanshajpahwa.sonora.resources.view_count
import app.vanshajpahwa.sonora.viewModel.base.BaseViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource

enum class EchoPickKind { Artist, Album, Playlist, OwnPlaylist, Favourites, Downloaded }

/** Something with songs in it that can be opened to play on the Echo. */
data class EchoPick(
    val kind: EchoPickKind,
    val id: String,
    val title: String,
    val subtitle: String? = null,
    val cover: String? = null,
) {
    val key: String get() = "$kind $id"
}

data class EchoLibrary(
    val playlists: List<EchoPick> = emptyList(),
    val albums: List<EchoPick> = emptyList(),
    val artists: List<EchoPick> = emptyList(),
)

/** An opened [pick]. [songs] is null while they load. */
data class EchoOpened(
    val pick: EchoPick,
    val songs: List<Track>? = null,
    val albums: List<EchoPick> = emptyList(),
    val hasFailed: Boolean = false,
)

data class EchoFound(
    val query: String,
    val songs: List<Track> = emptyList(),
    val artists: List<EchoPick> = emptyList(),
    val albums: List<EchoPick> = emptyList(),
    val playlists: List<EchoPick> = emptyList(),
    val isLoading: Boolean = false,
    val hasFailed: Boolean = false,
) {
    val isEmpty: Boolean get() = songs.isEmpty() && artists.isEmpty() && albums.isEmpty() && playlists.isEmpty()
}

/** What can be picked for the Echo: the library of the phone, and all of YouTube Music by search. */
class EchoBrowseViewModel(
    private val songs: SongRepository,
    private val albums: AlbumRepository,
    private val artists: ArtistRepository,
    private val playlists: PlaylistRepository,
    private val ownPlaylists: LocalPlaylistRepository,
    private val search: SearchRepository,
) : BaseViewModel() {
    private val lists: Flow<List<EchoPick>> =
        combine(
            songs.getLikedSongs(),
            songs.getDownloadedSongs(),
            ownPlaylists.getAllLocalPlaylists(),
            playlists.getAllPlaylists(SHOWN),
        ) { liked, downloaded, own, opened ->
            listOfNotNull(
                pickOf(EchoPickKind.Favourites, Res.string.favorite, liked),
                pickOf(EchoPickKind.Downloaded, Res.string.downloaded, downloaded.orEmpty()),
            ) + own.filter { !it.tracks.isNullOrEmpty() }.map {
                val cover = it.thumbnail ?: ownPlaylists.getPlaylistCoverThumbnails(it.id, 1).firstOrNull()
                EchoPick(EchoPickKind.OwnPlaylist, it.id.toString(), it.title, cover = cover)
            } + opened.filter { !it.id.isRadioPlaylistId() }.sortedByDescending { it.liked }.map {
                EchoPick(EchoPickKind.Playlist, it.id, it.title, it.author, it.thumbnails)
            }
        }

    val library: StateFlow<EchoLibrary> =
        combine(
            lists,
            albums.getAllAlbums(SHOWN),
            artists.getAllArtists(KNOWN_ARTISTS),
        ) { lists, albums, artists ->
            EchoLibrary(
                playlists = lists.distinctBy { it.key },
                albums =
                    albums.sortedByDescending { it.liked }.map {
                        EchoPick(EchoPickKind.Album, it.browseId, it.title, it.artistName?.joinToString(", "), it.thumbnails)
                    },
                // One artist can have several channel ids, so the name decides who is the same.
                artists =
                    artists
                        .filter { it.followed || it.thumbnails != null }
                        .sortedByDescending { it.followed }
                        .distinctBy { it.name }
                        .take(SHOWN)
                        .map { EchoPick(EchoPickKind.Artist, it.channelId, it.name, cover = it.thumbnails) },
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), EchoLibrary())

    private val _opened = MutableStateFlow<List<EchoOpened>>(emptyList())

    /** The page on top is the last one. An album opened from an artist leads back to the artist. */
    val opened: StateFlow<List<EchoOpened>> = _opened

    private val _found = MutableStateFlow<EchoFound?>(null)
    val found: StateFlow<EchoFound?> = _found
    private var searching: Job? = null

    fun open(pick: EchoPick) {
        _opened.update { it + EchoOpened(pick) }
        load(pick)
    }

    fun retry() {
        val pick = _opened.value.lastOrNull()?.pick ?: return
        change(pick) { EchoOpened(pick) }
        load(pick)
    }

    fun back() = _opened.update { it.dropLast(1) }

    fun closeAll() {
        _opened.value = emptyList()
        clearSearch()
    }

    fun clearSearch() {
        searching?.cancel()
        _found.value = null
    }

    /** Asked for once per search and not while typing: every search is four questions to YouTube. */
    fun search(typed: String) {
        val query = typed.trim()
        if (query.isEmpty()) return
        searching?.cancel()
        _found.value = EchoFound(query, isLoading = true)
        searching =
            viewModelScope.launch {
                _found.value =
                    try {
                        find(query)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        EchoFound(query, hasFailed = true)
                    }
            }
    }

    private suspend fun find(query: String): EchoFound =
        coroutineScope {
            val songs = async { search.getSearchDataSong(query, morePages = 0).lastOrNull() }
            val artists = async { search.getSearchDataArtist(query, morePages = 0).lastOrNull() }
            val albums = async { search.getSearchDataAlbum(query, morePages = 0).lastOrNull() }
            val playlists = async { search.getSearchDataPlaylist(query, morePages = 0).lastOrNull() }
            EchoFound(
                query = query,
                songs = songs.await()?.data.orEmpty().take(FOUND_SONGS).map { it.toTrack() },
                artists =
                    artists.await()?.data.orEmpty().take(FOUND).map {
                        EchoPick(EchoPickKind.Artist, it.browseId, it.artist, cover = it.thumbnails.largest())
                    },
                albums =
                    albums.await()?.data.orEmpty().take(FOUND).map { album ->
                        EchoPick(EchoPickKind.Album, album.browseId, album.title, album.artists.joinToString(", ") { it.name }, album.thumbnails.largest())
                    },
                playlists =
                    playlists
                        .await()
                        ?.data
                        .orEmpty()
                        .filter { it.resultType != "Podcast" && !it.browseId.isRadioPlaylistId() }
                        .take(FOUND)
                        .map { EchoPick(EchoPickKind.Playlist, it.browseId, it.title, it.author, it.thumbnails.largest()) },
                hasFailed = listOf(songs, artists, albums, playlists).all { it.await()?.data == null },
            )
        }

    private fun load(pick: EchoPick) {
        viewModelScope.launch {
            try {
                when (pick.kind) {
                    EchoPickKind.Favourites -> show(pick, songs.getLikedSongs().first().map { it.toTrack() })
                    EchoPickKind.Downloaded -> show(pick, songs.getDownloadedSongs().first().orEmpty().map { it.toTrack() })
                    EchoPickKind.OwnPlaylist -> show(pick, ownPlaylists.getFullPlaylistTracks(pick.id.toLong()).map { it.toTrack() })
                    EchoPickKind.Playlist -> show(pick, playlistSongs(pick.id))
                    EchoPickKind.Album -> {
                        val page = answer(albums.getAlbumData(pick.id))
                        // The songs of an album come without a picture of their own.
                        show(pick, page.tracks.map { it.copy(thumbnails = it.thumbnails ?: page.thumbnails) })
                    }
                    EchoPickKind.Artist -> loadArtist(pick)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                change(pick) { if (it.songs == null) it.copy(hasFailed = true) else it }
            }
        }
    }

    private suspend fun loadArtist(pick: EchoPick) {
        val page = answer(artists.getArtistData(pick.id))
        val top = page.songs?.results.orEmpty().map { it.toTrack() }
        val picks =
            page.albums?.results.orEmpty().map {
                EchoPick(EchoPickKind.Album, it.browseId, it.title, it.year, it.thumbnails.largest())
            } +
                page.singles?.results.orEmpty().map {
                    EchoPick(EchoPickKind.Album, it.browseId, it.title, it.year, it.thumbnails.largest())
                }
        change(pick) { it.copy(songs = top, albums = picks.distinctBy(EchoPick::key)) }
        // The page names five songs and points to the list with all of them.
        val all = page.songs?.browseId?.let { playlistSongs(it) }.orEmpty()
        if (all.size > top.size) change(pick) { it.copy(songs = all) }
    }

    private suspend fun playlistSongs(id: String): List<Track> = answer(playlists.getPlaylistData(id, getString(Res.string.view_count))).first.tracks

    private suspend fun <T> answer(flow: Flow<Resource<T>>): T = checkNotNull(flow.lastOrNull()?.data) { "no answer" }

    private fun show(
        pick: EchoPick,
        songs: List<Track>,
    ) = change(pick) { it.copy(songs = songs) }

    private fun change(
        pick: EchoPick,
        make: (EchoOpened) -> EchoOpened,
    ) = _opened.update { pages -> pages.map { if (it.pick == pick) make(it) else it } }

    private fun pickOf(
        kind: EchoPickKind,
        title: StringResource,
        songs: List<SongEntity>,
    ): EchoPick? = songs.firstOrNull()?.let { EchoPick(kind, kind.name, getString(title), cover = it.thumbnails) }

    private fun List<Thumbnail>?.largest(): String? = this?.maxByOrNull { it.width }?.url

    private companion object {
        const val SHOWN = 30
        const val KNOWN_ARTISTS = 500
        const val FOUND = 6
        const val FOUND_SONGS = 8
    }
}
