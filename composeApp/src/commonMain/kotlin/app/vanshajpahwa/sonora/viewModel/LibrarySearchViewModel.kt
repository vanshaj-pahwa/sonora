package app.vanshajpahwa.sonora.viewModel

import androidx.lifecycle.viewModelScope
import app.vanshajpahwa.common.Config
import app.vanshajpahwa.domain.data.entities.AlbumEntity
import app.vanshajpahwa.domain.data.entities.ArtistEntity
import app.vanshajpahwa.domain.data.entities.PlaylistEntity
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.data.type.RecentlyType
import app.vanshajpahwa.domain.mediaservice.handler.PlaylistType
import app.vanshajpahwa.domain.mediaservice.handler.QueueData
import app.vanshajpahwa.domain.repository.ArtistRepository
import app.vanshajpahwa.domain.repository.CommonRepository
import app.vanshajpahwa.domain.repository.SongRepository
import app.vanshajpahwa.domain.utils.isRadioPlaylistId
import app.vanshajpahwa.domain.utils.toTrack
import app.vanshajpahwa.sonora.ui.component.libraryRowTitle
import app.vanshajpahwa.sonora.viewModel.base.BaseViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn

data class LibraryHit<T>(
    val item: T,
    val marks: List<IntRange>,
)

data class LibraryResults(
    val query: String,
    val playlists: List<LibraryHit<LibraryPlaylistRow>> = emptyList(),
    val songs: List<LibraryHit<SongEntity>> = emptyList(),
    val albums: List<LibraryHit<LibraryPlaylistRow>> = emptyList(),
    val artists: List<LibraryHit<ArtistEntity>> = emptyList(),
) {
    val isEmpty: Boolean get() = playlists.isEmpty() && songs.isEmpty() && albums.isEmpty() && artists.isEmpty()
}

/** Finds what is kept in the library. Everything is read from the phone, so it works offline. */
@OptIn(ExperimentalCoroutinesApi::class)
class LibrarySearchViewModel(
    songRepository: SongRepository,
    artistRepository: ArtistRepository,
    commonRepository: CommonRepository,
) : BaseViewModel() {
    private class Entry<T>(
        val item: T,
        val name: FoldedText,
        val below: FoldedText?,
    )

    private val query = MutableStateFlow("")
    private val playlistRows = MutableStateFlow<List<LibraryPlaylistRow>>(emptyList())

    private val songs: Flow<List<Entry<SongEntity>>> =
        songRepository.getLibrarySongs().mapLatest { songs ->
            songs.map { Entry(it, FoldedText(it.title), FoldedText(it.artistName.orEmpty().joinToString(" "))) }
        }

    /** Followed artists, then everyone else a song in the library is by. */
    private val artists: Flow<List<Entry<ArtistEntity>>> =
        combine(songRepository.getLibrarySongs(), artistRepository.getAllArtists(KNOWN_ARTISTS)) { songs, known ->
            val byId = known.associateBy { it.channelId }
            val ofSongs =
                songs.flatMap { song ->
                    song.artistId.orEmpty().zip(song.artistName.orEmpty()) { id, name ->
                        if (id.isBlank() || name.isBlank()) null else byId[id] ?: ArtistEntity(channelId = id, name = name, thumbnails = null)
                    }
                }.filterNotNull()
            // One artist can have several channel ids, so the name decides who is the same.
            (known.filter { it.followed } + ofSongs.sortedBy { it.thumbnails == null })
                .map { Entry(it, FoldedText(it.name), null) }
                .distinctBy { it.name.text }
                .distinctBy { it.item.channelId }
        }

    private val collections: Flow<List<Entry<LibraryPlaylistRow>>> =
        playlistRows.map { rows ->
            rows.map { row ->
                val item = row.sources.values.first()
                Entry(row, FoldedText(item.libraryRowTitle()), (item as? AlbumEntity)?.artistName?.let { FoldedText(it.joinToString(" ")) })
            }
        }

    /** Null until the library has been read once. */
    val results: StateFlow<LibraryResults?> =
        combine(query, collections, songs, artists) { typed, collections, songs, artists ->
            val words = LibraryQuery(typed)
            if (words.isEmpty) {
                LibraryResults(typed)
            } else {
                val (albums, playlists) = collections.partition { it.item.isAlbum }
                LibraryResults(
                    query = typed,
                    playlists = playlists.search(words),
                    songs = songs.search(words),
                    albums = albums.search(words),
                    artists = artists.search(words),
                )
            }
        }.flowOn(Dispatchers.Default)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private fun <T> List<Entry<T>>.search(words: LibraryQuery): List<LibraryHit<T>> =
        mapNotNull { entry -> words.match(entry.name, entry.below)?.let { entry to it } }
            .sortedBy { it.second.rank }
            .take(MAX_HITS)
            .map { (entry, match) -> LibraryHit(entry.item, match.marks) }

    /** The last things opened, newest first. Null until they have been read. */
    val recentlyOpened: StateFlow<List<RecentlyType>?> =
        commonRepository
            .getAllRecentData()
            .map { recent ->
                recent
                    .filter { item ->
                        when (item) {
                            is SongEntity -> item.inLibrary != Config.REMOVED_SONG_DATE_TIME
                            is PlaylistEntity -> !item.id.isRadioPlaylistId()
                            is ArtistEntity -> item.inLibrary != Config.REMOVED_SONG_DATE_TIME
                            is AlbumEntity -> true
                            else -> false
                        }
                    }.take(MAX_RECENT)
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun search(typed: String) {
        query.value = typed.trim()
    }

    fun setPlaylists(rows: List<LibraryPlaylistRow>) {
        playlistRows.value = rows
    }

    fun play(song: SongEntity) {
        val track = song.toTrack()
        setQueueData(
            QueueData.Data(
                listTracks = arrayListOf(track),
                firstPlayedTrack = track,
                playlistId = "RDAMVM${song.videoId}",
                playlistName = song.title,
                playlistType = PlaylistType.RADIO,
                continuation = null,
            ),
        )
        loadMediaItem(track, type = Config.SONG_CLICK)
    }

    private companion object {
        const val MAX_RECENT = 5
        const val MAX_HITS = 50
        const val KNOWN_ARTISTS = 5_000
    }
}
