package app.vanshajpahwa.sonora.viewModel

import androidx.lifecycle.viewModelScope
import app.vanshajpahwa.common.Config
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.data.player.GenericMediaItem
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.mediaservice.handler.NetworkKind
import app.vanshajpahwa.domain.mediaservice.handler.OfflineMusic
import app.vanshajpahwa.domain.mediaservice.handler.PlayerEvent
import app.vanshajpahwa.domain.mediaservice.handler.PlaylistType
import app.vanshajpahwa.domain.mediaservice.handler.QueueData
import app.vanshajpahwa.domain.mediaservice.player.PlaybackStall
import app.vanshajpahwa.domain.repository.SongRepository
import app.vanshajpahwa.domain.utils.connectArtists
import app.vanshajpahwa.domain.utils.toArrayListTrack
import app.vanshajpahwa.domain.utils.toTrack
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.big_controls_resume
import app.vanshajpahwa.sonora.resources.downloaded
import app.vanshajpahwa.sonora.resources.favorite
import app.vanshajpahwa.sonora.viewModel.base.BaseViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource

enum class BigControlsPhase { Nothing, Playing, Paused, Loading, NoConnection }

data class BigControlsState(
    val phase: BigControlsPhase,
    val title: String = "",
    val artist: String = "",
    val cover: String? = null,
    val hasPrevious: Boolean = false,
    val hasNext: Boolean = false,
)

/** What can be started while nothing plays. An empty list has no button. */
data class BigControlsChoices(
    val resume: List<SongEntity>,
    val favourites: List<SongEntity>,
    val downloaded: List<SongEntity>,
)

internal fun bigControlsPhase(
    hasSong: Boolean,
    isPlaying: Boolean,
    isStarting: Boolean,
    stall: PlaybackStall,
    isSlow: Boolean,
): BigControlsPhase =
    when {
        !hasSong -> if (isStarting) BigControlsPhase.Loading else BigControlsPhase.Nothing
        stall == PlaybackStall.NoConnection -> BigControlsPhase.NoConnection
        isPlaying -> BigControlsPhase.Playing
        // A short load between two songs keeps the look of playing instead of flashing grey.
        stall == PlaybackStall.Loading -> if (isSlow) BigControlsPhase.Loading else BigControlsPhase.Playing
        isStarting -> BigControlsPhase.Loading
        else -> BigControlsPhase.Paused
    }

@OptIn(ExperimentalCoroutinesApi::class)
class BigControlsViewModel(
    dataStoreManager: DataStoreManager,
    songRepository: SongRepository,
    offline: OfflineMusic,
) : BaseViewModel() {
    private val player get() = mediaPlayerHandler.player

    /** The song asked for from the start buttons, until the player has taken it over. */
    private val starting = MutableStateFlow<SongEntity?>(null)
    private var startLimit: Job? = null

    private val stall =
        player.stall.transformLatest { stall ->
            emit(stall to false)
            if (stall == PlaybackStall.Loading) {
                delay(SLOW_LOAD_MS)
                emit(stall to true)
            }
        }

    val state: StateFlow<BigControlsState?> =
        combine(mediaPlayerHandler.nowPlaying, mediaPlayerHandler.controlState, stall, starting) { item, control, (stall, slow), asked ->
            val song = item?.takeIf { it != GenericMediaItem.EMPTY }
            val phase = bigControlsPhase(song != null, control.isPlaying, asked != null, stall, slow)
            BigControlsState(
                phase = phase,
                title = song?.metadata?.title ?: asked?.title.orEmpty(),
                artist = song?.metadata?.artist ?: asked?.artistName?.connectArtists().orEmpty(),
                cover = song?.metadata?.artworkUri ?: asked?.thumbnails,
                hasPrevious = song != null && control.isPreviousAvailable,
                hasNext = song != null && control.isNextAvailable,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** Null until the library has been read. Without a connection only songs on the phone count. */
    val choices: StateFlow<BigControlsChoices?> =
        combine(
            dataStoreManager.recentMediaId
                .distinctUntilChanged()
                .flatMapLatest { id -> if (id.isBlank()) flowOf(null) else songRepository.getSongAsFlow(id) },
            songRepository.getRecentSongsAsFlow(RECENT_SONGS),
            songRepository.getLikedSongs(),
            songRepository.getDownloadedSongs(),
            combine(offline.network, offline.ids, ::Pair),
        ) { last, recent, liked, downloaded, (network, ids) ->
            fun List<SongEntity>.playable() = if (network == NetworkKind.None) filter { ids.canPlay(it.videoId) } else this
            BigControlsChoices(
                resume = (listOfNotNull(last) + recent).distinctBy { it.videoId }.playable(),
                favourites = liked.sortedByDescending { it.favoriteAt }.playable(),
                downloaded = downloaded.orEmpty().sortedByDescending { it.downloadedAt },
            )
        }.flowOn(Dispatchers.Default)
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        viewModelScope.launch {
            combine(mediaPlayerHandler.controlState, player.stall) { control, stall -> control.isPlaying || stall != PlaybackStall.None }
                .collect { if (it) starting.value = null }
        }
    }

    fun playPause() {
        // While a song loads or waits for the connection the player counts as not playing, so a
        // toggle would ask it to play once more instead of pausing it.
        if (player.stall.value != PlaybackStall.None) player.pause() else send(PlayerEvent.PlayPause)
    }

    fun next() = send(PlayerEvent.Next)

    fun previous() = send(PlayerEvent.Previous)

    private fun send(event: PlayerEvent) {
        viewModelScope.launch { mediaPlayerHandler.onPlayerEvent(event) }
    }

    fun resume() = start(choices.value?.resume, Res.string.big_controls_resume)

    fun playFavourites() = start(choices.value?.favourites, Res.string.favorite)

    fun playDownloaded() = start(choices.value?.downloaded, Res.string.downloaded)

    private fun start(
        songs: List<SongEntity>?,
        name: StringResource,
    ) {
        val first = songs?.firstOrNull() ?: return
        starting.value = first
        startLimit?.cancel()
        startLimit =
            viewModelScope.launch {
                delay(START_LIMIT_MS)
                starting.value = null
            }
        setQueueData(
            QueueData.Data(
                listTracks = songs.toArrayListTrack(),
                firstPlayedTrack = first.toTrack(),
                playlistId = null,
                playlistName = getString(name),
                playlistType = PlaylistType.RADIO,
                continuation = null,
            ),
        )
        loadMediaItem(first.toTrack(), Config.PLAYLIST_CLICK, 0)
    }

    private companion object {
        const val SLOW_LOAD_MS = 400L
        const val START_LIMIT_MS = 10_000L
        const val RECENT_SONGS = 50
    }
}
