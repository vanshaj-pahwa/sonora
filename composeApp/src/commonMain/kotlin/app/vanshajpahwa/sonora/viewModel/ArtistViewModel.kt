package app.vanshajpahwa.sonora.viewModel

import org.jetbrains.compose.resources.getString
import org.koin.core.component.inject
import app.vanshajpahwa.sonora.resources.view_count
import app.vanshajpahwa.domain.repository.PlaylistRepository
import androidx.lifecycle.viewModelScope
import app.vanshajpahwa.common.Config
import app.vanshajpahwa.domain.data.entities.ArtistEntity
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.data.model.browse.artist.Albums
import app.vanshajpahwa.domain.data.model.browse.artist.ArtistBrowse
import app.vanshajpahwa.domain.data.model.browse.artist.ArtistLogo
import app.vanshajpahwa.domain.data.model.browse.artist.Related
import app.vanshajpahwa.domain.data.model.browse.artist.ResultPlaylist
import app.vanshajpahwa.domain.data.model.browse.artist.Singles
import app.vanshajpahwa.domain.data.model.streams.YouTubeWatchEndpoint
import app.vanshajpahwa.domain.extension.now
import app.vanshajpahwa.domain.mediaservice.handler.PlaylistType
import app.vanshajpahwa.domain.mediaservice.handler.QueueData
import app.vanshajpahwa.domain.repository.ArtistRepository
import app.vanshajpahwa.domain.repository.LyricsCanvasRepository
import app.vanshajpahwa.domain.repository.SongRepository
import app.vanshajpahwa.domain.utils.Resource
import app.vanshajpahwa.sonora.extension.toArtistScreenData
import app.vanshajpahwa.sonora.viewModel.ArtistScreenState.Error
import app.vanshajpahwa.sonora.viewModel.ArtistScreenState.Loading
import app.vanshajpahwa.sonora.viewModel.ArtistScreenState.Success
import app.vanshajpahwa.sonora.viewModel.base.BaseViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.popular
import app.vanshajpahwa.sonora.resources.radio
import app.vanshajpahwa.sonora.resources.shuffle
import app.vanshajpahwa.sonora.resources.state_error_title

class ArtistViewModel(
    private val artistRepository: ArtistRepository,
    private val songRepository: SongRepository,
    private val lyricsCanvasRepository: LyricsCanvasRepository,
    private val playlistRepository: PlaylistRepository,
) : BaseViewModel() {
    private val dataStoreManager: DataStoreManager by inject()

    // It is dynamic and can be changed by the user, so separate it from the ArtistScreenData
    private var _canvasUrl: MutableStateFlow<Pair<String, SongEntity>?> = MutableStateFlow(null)
    var canvasUrl: StateFlow<Pair<String, SongEntity>?> = _canvasUrl

    // Artist name-logo image + accent color from the hidden catalog (immersive header).
    private val _artistLogo: MutableStateFlow<ArtistLogo?> = MutableStateFlow(null)
    val artistLogo: StateFlow<ArtistLogo?> = _artistLogo

    private var _followed: MutableStateFlow<Boolean> = MutableStateFlow(false)
    var followed: StateFlow<Boolean> = _followed

    private val _artistScreenState: MutableStateFlow<ArtistScreenState> = MutableStateFlow(Loading)
    val artistScreenState: StateFlow<ArtistScreenState> = _artistScreenState

    /**
     * The artist's top songs for the scrolling Popular grid.
     *
     * The artist page itself carries only five. The full list sits behind the shelf's See all as a
     * playlist, so it is fetched once the page lands. Until then, or if that fails, the five stand
     * in, so the section never waits on the second request.
     */
    private val _topSongs: MutableStateFlow<List<Track>> = MutableStateFlow(emptyList())
    val topSongs: StateFlow<List<Track>> = _topSongs

    fun browseArtist(channelId: String) {
        _artistScreenState.value = Loading
        _canvasUrl.value = null
        _artistLogo.value = null
        _followed.value = false
        viewModelScope.launch {
            artistRepository.getArtistData(channelId).collect { browse ->
                val data = browse.data
                when (browse) {
                    is Resource.Success if (data != null) -> {
                        data.channelId?.let { channelId ->
                            insertArtist(
                                ArtistEntity(
                                    channelId,
                                    data.name,
                                    data.thumbnails
                                        ?.lastOrNull()
                                        ?.url,
                                ),
                            )
                        }
                        val screenData = data.toArtistScreenData()
                        _artistScreenState.value = Success(screenData)
                        _topSongs.value = screenData.popularSongs
                        screenData.listSongParam?.let { loadTopSongs(it) }
                        // Canvas comes ONLY from the single most-popular song: take the first
                        // popular result and use its canvas if it has one. If it doesn't,
                        // leave canvas null (already reset above) — no fallback to other songs.
                        data.songs?.results?.firstOrNull()?.let { topSong ->
                            val entity = songRepository.getSongById(topSong.videoId).firstOrNull()
                            val canvasUrl = entity?.canvasUrl
                            if (entity != null && canvasUrl != null) {
                                _canvasUrl.value = Pair(canvasUrl, entity)
                                log("CanvasUrl: $canvasUrl")
                            }
                        }
                    }

                    is Resource.Error -> {
                        log("Artist failed to load: ${browse.message}")
                        _artistScreenState.value = Error(browse.message ?: "Error")
                    }

                    else -> {
                        _artistScreenState.value = Error("Error")
                    }
                }
            }
        }
    }

    private fun loadTopSongs(playlistId: String) {
        viewModelScope.launch {
            playlistRepository.getPlaylistData(playlistId, getString(Res.string.view_count)).collect { res ->
                val tracks = res.data?.first?.tracks
                if (res is Resource.Success && !tracks.isNullOrEmpty()) {
                    _topSongs.value = tracks.take(TOP_SONGS_COUNT)
                }
            }
        }
    }

    /** A song from the Popular grid, with the rest of the top songs queued around it. */
    fun playTopSong(index: Int) {
        val songs = _topSongs.value
        val track = songs.getOrNull(index) ?: return
        viewModelScope.launch {
            setQueueData(
                QueueData.Data(
                    listTracks = ArrayList(songs),
                    firstPlayedTrack = track,
                    playlistId = null,
                    playlistName = "\"${(artistScreenState.value as? Success)?.data?.title.orEmpty()}\" ${getString(Res.string.popular)}",
                    sourceName = (artistScreenState.value as? Success)?.data?.title,
                    playlistType = PlaylistType.RADIO,
                    continuation = null,
                ),
            )
            loadMediaItem(track, Config.PLAYLIST_CLICK, index)
        }
    }

    private suspend fun fetchAndCacheArtistLogo(
        channelId: String,
        artistName: String,
    ) {
        if (dataStoreManager.artistLogoLookupEnabled.first() != DataStoreManager.TRUE) return
        lyricsCanvasRepository.getArtistLogo(artistName).collectLatest { res ->
            if (res is Resource.Success) {
                val logo = res.data ?: return@collectLatest
                _artistLogo.value = logo
                artistRepository.updateArtistNameLogo(channelId, logo.logoUrl, logo.bgColorHex)
            }
        }
    }

    fun insertArtist(artist: ArtistEntity) {
        viewModelScope.launch {
            artistRepository.insertArtist(artist)
            artistRepository.updateArtistInLibrary(now(), artist.channelId)
            delay(100)
            artistRepository.getArtistById(artist.channelId).collect { artistEntity ->
                if (artistEntity != null) {
                    artist.thumbnails?.let {
                        artistRepository.updateArtistImage(artistEntity.channelId, it)
                    }
                    _followed.value = artistEntity.followed
                    log("insertArtist: ${artistEntity.followed}")
                    // Name-logo: reuse the cached one if present, else fetch + persist it.
                    val cachedLogoUrl = artistEntity.nameLogoUrl
                    if (cachedLogoUrl != null) {
                        _artistLogo.value =
                            ArtistLogo(
                                logoUrl = cachedLogoUrl,
                                bgColorHex = artistEntity.nameLogoColor,
                                width = 0,
                                height = 0,
                            )
                    } else {
                        launch { fetchAndCacheArtistLogo(artist.channelId, artist.name) }
                    }
                }
            }
        }
    }

    fun updateFollowed(
        followed: Int,
        channelId: String,
    ) {
        viewModelScope.launch {
            _followed.value = (followed == 1)
            artistRepository.updateFollowedStatus(channelId, followed)
            log("updateFollowed: ${_followed.value}")
        }
    }

    fun onRadioClick(endpoint: YouTubeWatchEndpoint) {
        viewModelScope.launch {
            songRepository.getRadioFromEndpoint(endpoint).collectLatest { res ->
                val data = res.data
                when (res) {
                    is Resource.Success if data != null && data.first.isNotEmpty() -> {
                        setQueueData(
                            QueueData.Data(
                                listTracks = data.first,
                                firstPlayedTrack = data.first.first(),
                                playlistId = endpoint.playlistId,
                                playlistName = "\"${artistScreenState.value.data.title}\" ${getString(Res.string.radio)}",
                                sourceName = artistScreenState.value.data.title,
                                playlistType = PlaylistType.RADIO,
                                continuation = data.second,
                            ),
                        )
                        loadMediaItem(
                            data.first.first(),
                            Config.PLAYLIST_CLICK,
                            0,
                        )
                    }

                    else -> {
                        log("Artist radio failed: ${res.message}")
                        makeToast(getString(Res.string.state_error_title))
                    }
                }
            }
        }
    }

    /**
     * Play the artist's popular songs, in order, from the top.
     *
     * The page's primary action used to be Shuffle, which put a differently behaving control in the
     * same slot that album and playlist use for Play. Shuffle is a way of playing, not a way of
     * starting, and asking someone to reason about that before hearing anything is the wrong trade
     * on the one button the page exists for.
     */
    fun onPlayPopularClick() {
        val songs = _topSongs.value.ifEmpty { artistScreenState.value.data.popularSongs }
        val first = songs.firstOrNull() ?: return
        viewModelScope.launch {
            setQueueData(
                QueueData.Data(
                    listTracks = ArrayList(songs),
                    firstPlayedTrack = first,
                    playlistId = null,
                    playlistName = "\"${artistScreenState.value.data.title}\" ${getString(Res.string.popular)}",
                    sourceName = artistScreenState.value.data.title,
                    playlistType = PlaylistType.RADIO,
                    continuation = null,
                ),
            )
            loadMediaItem(first, Config.PLAYLIST_CLICK, 0)
        }
    }

    fun onShuffleClick(endpoint: YouTubeWatchEndpoint) {
        viewModelScope.launch {
            songRepository.getRadioFromEndpoint(endpoint).collectLatest { res ->
                val data = res.data
                when (res) {
                    is Resource.Success if data != null && data.first.isNotEmpty() -> {
                        setQueueData(
                            QueueData.Data(
                                listTracks = data.first,
                                firstPlayedTrack = data.first.first(),
                                playlistId = endpoint.playlistId,
                                playlistName = "\"${artistScreenState.value.data.title}\" ${getString(Res.string.shuffle)}",
                                sourceName = artistScreenState.value.data.title,
                                playlistType = PlaylistType.RADIO,
                                continuation = data.second,
                            ),
                        )
                        loadMediaItem(
                            data.first.first(),
                            Config.PLAYLIST_CLICK,
                            0,
                        )
                    }

                    else -> {
                        log("Artist shuffle failed: ${res.message}")
                        makeToast(getString(Res.string.state_error_title))
                    }
                }
            }
        }
    }
}

data class ArtistScreenData(
    val title: String? = null,
    val imageUrl: String? = null,
    val subscribers: String? = null,
    val playCount: String? = null,
    val isChannel: Boolean = false,
    val channelId: String? = null,
    val radioParam: YouTubeWatchEndpoint? = null,
    val shuffleParam: YouTubeWatchEndpoint? = null,
    val description: String? = null,
    val listSongParam: String? = null,
    val popularSongs: List<Track> = emptyList(),
    val singles: Singles? = null,
    val albums: Albums? = null,
    val video: ArtistBrowse.Videos? = null,
    val related: Related? = null,
    val featuredOn: List<ResultPlaylist> = emptyList(),
)

sealed class ArtistScreenState(
    val data: ArtistScreenData = ArtistScreenData(),
    val message: String? = null,
) {
    data object Loading : ArtistScreenState()

    class Success(
        data: ArtistScreenData,
    ) : ArtistScreenState(data)

    class Error(
        message: String,
    ) : ArtistScreenState(message = message)
}

/** Five columns of four in the Popular grid. */
private const val TOP_SONGS_COUNT = 20
