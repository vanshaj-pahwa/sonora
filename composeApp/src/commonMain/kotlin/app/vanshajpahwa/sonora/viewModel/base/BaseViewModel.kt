package app.vanshajpahwa.sonora.viewModel.base

import app.vanshajpahwa.sonora.resources.offline_song_not_saved
import app.vanshajpahwa.domain.mediaservice.handler.OfflineMusic
import app.vanshajpahwa.domain.mediaservice.handler.NetworkKind
import app.vanshajpahwa.domain.data.model.browse.album.Track
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.vanshajpahwa.domain.mediaservice.handler.MediaPlayerHandler
import app.vanshajpahwa.domain.mediaservice.handler.QueueData
import app.vanshajpahwa.logger.LogLevel
import app.vanshajpahwa.logger.Logger
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.StringResource
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.error
import app.vanshajpahwa.sonora.resources.loading
import app.vanshajpahwa.sonora.ui.component.AppSnackbar
import app.vanshajpahwa.sonora.ui.component.AppSnackbarMessage

abstract class BaseViewModel :
    ViewModel(),
    KoinComponent {
    protected val mediaPlayerHandler: MediaPlayerHandler by inject<MediaPlayerHandler>()
    private val _nowPlayingVideoId: MutableStateFlow<String> = MutableStateFlow("")

    /**
     * The id of the song that is loaded in the player, paused or not. Empty when there is none.
     */
    val nowPlayingVideoId: StateFlow<String> get() = _nowPlayingVideoId

    /**
     * Tag for logging
     */
    protected val tag: String = this::class.simpleName ?: "BaseViewModel"

    /**
     * Log with viewModel tag
     */
    protected fun log(
        message: String,
        logType: LogLevel = LogLevel.WARN,
    ) {
        when (logType) {
            LogLevel.DEBUG -> Logger.d(tag, message)
            LogLevel.INFO -> Logger.i(tag, message)
            LogLevel.WARN -> Logger.w(tag, message)
            LogLevel.ERROR -> Logger.e(tag, message)
        }
    }

    /**
     * Cancel all jobs
     */
    override fun onCleared() {
        super.onCleared()
        viewModelScope.cancel()
        log("ViewModel cleared", LogLevel.WARN)
    }

    init {
        getNowPlayingVideoId()
    }

    fun makeToast(message: String?) {
        AppSnackbar.show(AppSnackbarMessage(message ?: getString(Res.string.error)))
    }

    protected fun getString(resId: StringResource): String =
        runBlocking {
            org.jetbrains.compose.resources
                .getString(resId)
        }

    // Loading dialog
    private val _showLoadingDialog: MutableStateFlow<Pair<Boolean, String>> = MutableStateFlow(false to getString(Res.string.loading))
    val showLoadingDialog: StateFlow<Pair<Boolean, String>> get() = _showLoadingDialog

    fun showLoadingDialog(message: String? = null) {
        _showLoadingDialog.value = true to (message ?: getString(Res.string.loading))
    }

    fun hideLoadingDialog() {
        _showLoadingDialog.value = false to getString(Res.string.loading)
    }

    private fun getNowPlayingVideoId() {
        viewModelScope.launch {
            mediaPlayerHandler.nowPlayingState.collect { _nowPlayingVideoId.value = it.songEntity?.videoId ?: "" }
        }
    }

    private val offlineMusic: OfflineMusic by inject()

    /** Set when nothing in the queue asked for can play, so the music that plays goes on. */
    private var queueRefused = false

    /** The song a queue starts with when the one asked for cannot play. */
    private var startsWith: IndexedValue<Track>? = null

    /**
     * Communicate with SimpleMediaServiceHandler to load media item
     */
    fun setQueueData(queueData: QueueData.Data) {
        val first = queueData.firstPlayedTrack
        startsWith = null
        queueRefused = false
        if (first != null && offlineMusic.network.value == NetworkKind.None && !offlineMusic.canPlay(first.videoId)) {
            val tracks = queueData.listTracks.withIndex().toList()
            val from = tracks.indexOfFirst { it.value.videoId == first.videoId }.coerceAtLeast(0)
            startsWith = (tracks.drop(from) + tracks.take(from)).firstOrNull { offlineMusic.canPlay(it.value.videoId) }
            if (startsWith == null) {
                queueRefused = true
                makeToast(getString(Res.string.offline_song_not_saved))
                return
            }
        }
        mediaPlayerHandler.reset()
        mediaPlayerHandler.setQueueData(queueData.copy(firstPlayedTrack = startsWith?.value ?: first))
    }

    fun <T> loadMediaItem(
        anyTrack: T,
        type: String,
        index: Int? = null,
    ) {
        if (queueRefused) return
        val other = startsWith
        viewModelScope.launch {
            if (other != null) {
                mediaPlayerHandler.loadMediaItem(anyTrack = other.value, type = type, index = other.index)
            } else {
                mediaPlayerHandler.loadMediaItem(anyTrack = anyTrack, type = type, index = index)
            }
        }
    }

    fun shufflePlaylist(firstPlayIndex: Int = 0) {
        if (!queueRefused) mediaPlayerHandler.shufflePlaylist(firstPlayIndex)
    }
}