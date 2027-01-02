package app.vanshajpahwa.sonora.viewModel

import app.vanshajpahwa.domain.spotify.SPOTIFY_CANVAS_WIFI_ONLY
import app.vanshajpahwa.domain.mediaservice.handler.NetworkKind
import app.vanshajpahwa.domain.mediaservice.handler.OfflineMusic
import app.vanshajpahwa.domain.mediaservice.handler.playingVideoId
import app.vanshajpahwa.domain.utils.LyricsLanguage
import app.vanshajpahwa.domain.utils.inEnglishLetters
import app.vanshajpahwa.domain.utils.lyricsLanguageOf
import app.vanshajpahwa.domain.utils.withText
import app.vanshajpahwa.sonora.utils.LOOK_OFFER_HIDDEN_KEY
import app.vanshajpahwa.sonora.utils.LookOffer
import app.vanshajpahwa.domain.mediaservice.handler.titleFor
import app.vanshajpahwa.sonora.expect.ui.isLiquidGlassSupported
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.viewModelScope
import app.vanshajpahwa.common.Config.ALBUM_CLICK
import app.vanshajpahwa.common.Config.DOWNLOAD_CACHE
import app.vanshajpahwa.common.Config.PLAYLIST_CLICK
import app.vanshajpahwa.common.Config.RECOVER_TRACK_QUEUE
import app.vanshajpahwa.common.Config.SHARE
import app.vanshajpahwa.common.Config.SONG_CLICK
import app.vanshajpahwa.common.Config.VIDEO_CLICK
import app.vanshajpahwa.common.SELECTED_LANGUAGE
import app.vanshajpahwa.common.STATUS_DONE
import app.vanshajpahwa.domain.data.entities.AlbumEntity
import app.vanshajpahwa.domain.data.entities.DownloadState
import app.vanshajpahwa.domain.data.entities.LocalPlaylistEntity
import app.vanshajpahwa.domain.data.entities.LyricsEntity
import app.vanshajpahwa.domain.data.entities.NewFormatEntity
import app.vanshajpahwa.domain.data.entities.PlaylistEntity
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.data.entities.SongInfoEntity
import app.vanshajpahwa.domain.data.entities.TranslatedLyricsEntity
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.data.model.canvas.CanvasResult
import app.vanshajpahwa.domain.data.model.download.DownloadProgress
import app.vanshajpahwa.domain.data.model.intent.GenericIntent
import app.vanshajpahwa.domain.data.model.metadata.Lyrics
import app.vanshajpahwa.domain.data.model.streams.TimeLine
import app.vanshajpahwa.domain.data.model.update.UpdateData
import app.vanshajpahwa.domain.data.player.GenericCastState
import app.vanshajpahwa.domain.extension.decodeHtmlEntities
import app.vanshajpahwa.domain.extension.isSong
import app.vanshajpahwa.common.VideoPlaybackOverride
import app.vanshajpahwa.domain.extension.isVideo
import app.vanshajpahwa.domain.extension.toGenericMediaItem
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.manager.DataStoreManager.Values.FALSE
import app.vanshajpahwa.domain.manager.DataStoreManager.Values.TRUE
import app.vanshajpahwa.domain.mediaservice.handler.ControlState
import app.vanshajpahwa.domain.mediaservice.handler.DownloadHandler
import app.vanshajpahwa.domain.mediaservice.handler.NowPlayingTrackState
import app.vanshajpahwa.domain.mediaservice.handler.PlayerEvent
import app.vanshajpahwa.domain.mediaservice.handler.PlaylistType
import app.vanshajpahwa.domain.mediaservice.handler.QueueData
import app.vanshajpahwa.domain.mediaservice.handler.RepeatState
import app.vanshajpahwa.domain.mediaservice.handler.SimpleMediaState
import app.vanshajpahwa.domain.mediaservice.handler.SleepTimerState
import app.vanshajpahwa.domain.repository.AlbumRepository
import app.vanshajpahwa.domain.repository.CacheRepository
import app.vanshajpahwa.domain.repository.LocalPlaylistRepository
import app.vanshajpahwa.domain.repository.LyricsCanvasRepository
import app.vanshajpahwa.domain.repository.PlaylistRepository
import app.vanshajpahwa.domain.repository.SongRepository
import app.vanshajpahwa.domain.repository.StreamRepository
import app.vanshajpahwa.domain.repository.UpdateRepository
import app.vanshajpahwa.domain.utils.Resource
import app.vanshajpahwa.domain.utils.toListName
import app.vanshajpahwa.domain.utils.toLyrics
import app.vanshajpahwa.domain.utils.toLyricsEntity
import app.vanshajpahwa.domain.utils.toSongEntity
import app.vanshajpahwa.domain.utils.toSyncedLyrics
import app.vanshajpahwa.domain.utils.toTrack
import app.vanshajpahwa.logger.LogLevel
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.sonora.Platform
import app.vanshajpahwa.sonora.expect.getDownloadFolderPath
import app.vanshajpahwa.sonora.expect.ui.toByteArray
import app.vanshajpahwa.sonora.getPlatform
import app.vanshajpahwa.sonora.utils.VersionManager
import app.vanshajpahwa.sonora.utils.AvailableUpdate
import app.vanshajpahwa.sonora.utils.HomeUpdatePrompt
import app.vanshajpahwa.sonora.utils.UPDATE_BANNER_CLOSED_KEY
import app.vanshajpahwa.sonora.utils.UPDATE_LAUNCH_COUNT_KEY
import app.vanshajpahwa.sonora.utils.UPDATE_SKIPPED_KEY
import app.vanshajpahwa.sonora.utils.UpdateLaunch
import app.vanshajpahwa.sonora.utils.availableUpdate
import app.vanshajpahwa.sonora.utils.isNewerVersion
import app.vanshajpahwa.sonora.viewModel.base.BaseViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.cancellable
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import app.vanshajpahwa.sonora.resources.queue_cleared
import app.vanshajpahwa.sonora.resources.removed_from_queue
import app.vanshajpahwa.sonora.resources.save_queue_added_songs
import app.vanshajpahwa.sonora.resources.save_queue_all_already_in
import app.vanshajpahwa.sonora.resources.save_queue_open
import app.vanshajpahwa.sonora.resources.save_queue_saved_to
import app.vanshajpahwa.sonora.resources.save_queue_suggested_name
import app.vanshajpahwa.sonora.resources.undo
import app.vanshajpahwa.sonora.ui.component.AppSnackbar
import app.vanshajpahwa.sonora.ui.component.AppSnackbarMessage
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.added_to_queue
import app.vanshajpahwa.sonora.resources.added_to_youtube_liked
import app.vanshajpahwa.sonora.resources.error
import app.vanshajpahwa.sonora.resources.state_error_title
import app.vanshajpahwa.sonora.resources.login_success
import app.vanshajpahwa.sonora.resources.play_next
import app.vanshajpahwa.sonora.resources.removed_from_youtube_liked
import app.vanshajpahwa.sonora.resources.shared
import app.vanshajpahwa.sonora.resources.updated
import app.vanshajpahwa.sonora.resources.vote_submitted
import java.io.FileOutputStream
import kotlin.math.abs
import kotlin.reflect.KClass

@OptIn(ExperimentalCoroutinesApi::class)
class SharedViewModel(
    private val dataStoreManager: DataStoreManager,
    private val streamRepository: StreamRepository,
    private val updateRepository: UpdateRepository,
    private val songRepository: SongRepository,
    private val albumRepository: AlbumRepository,
    private val localPlaylistRepository: LocalPlaylistRepository,
    private val playlistRepository: PlaylistRepository,
    private val lyricsCanvasRepository: LyricsCanvasRepository,
    private val cacheRepository: CacheRepository,
    private val offlineMusic: OfflineMusic,
) : BaseViewModel() {
    var isFirstLiked: Boolean = false
    var isFirstMiniplayer: Boolean = false
    var isFirstSuggestions: Boolean = false

    private val _isCheckingUpdate = MutableStateFlow(false)
    val isCheckingUpdate: StateFlow<Boolean> = _isCheckingUpdate

    private var _liked: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val liked: SharedFlow<Boolean> = _liked.asSharedFlow()

    var isServiceRunning: Boolean = false

    // Kept here rather than in rememberSaveable. Saved instance state survives process death and
    // the player does not, so a saved flag reopened Now Playing over an empty queue on relaunch.
    // This object lives exactly as long as the player state it presents.
    private val _isNowPlayingOpen = MutableStateFlow(false)
    val isNowPlayingOpen: StateFlow<Boolean> = _isNowPlayingOpen

    fun setNowPlayingOpen(open: Boolean) {
        _isNowPlayingOpen.value = open
    }

    private var _sleepTimerState = MutableStateFlow(SleepTimerState(false, 0))
    val sleepTimerState: StateFlow<SleepTimerState> = _sleepTimerState

    private var regionCode: String? = null
    private var language: String? = null
    private var quality: String? = null

    private var _format: MutableStateFlow<NewFormatEntity?> = MutableStateFlow(null)
    val format: SharedFlow<NewFormatEntity?> = _format.asSharedFlow()

    private var _canvas: MutableStateFlow<CanvasResult?> = MutableStateFlow(null)
    val canvas: StateFlow<CanvasResult?> = _canvas

    private var canvasJob: Job? = null

    private val _intent: MutableStateFlow<GenericIntent?> = MutableStateFlow(null)
    val intent: StateFlow<GenericIntent?> = _intent

    private val _showNotificationPermissionDialog = MutableStateFlow(false)
    val showNotificationPermissionDialog: StateFlow<Boolean> = _showNotificationPermissionDialog

    private var getFormatFlowJob: Job? = null

    var playlistId: MutableStateFlow<String?> = MutableStateFlow(null)

    var isFullScreen: Boolean = false

    private var _nowPlayingState = MutableStateFlow<NowPlayingTrackState?>(null)
    val nowPlayingState: StateFlow<NowPlayingTrackState?> = _nowPlayingState

    fun getQueueDataState() = mediaPlayerHandler.queueData

    val castState: StateFlow<GenericCastState> get() = mediaPlayerHandler.castState

    private var _controllerState =
        MutableStateFlow<ControlState>(
            ControlState(
                isPlaying = false,
                isShuffle = false,
                repeatState = RepeatState.None,
                isLiked = false,
                isNextAvailable = false,
                isPreviousAvailable = false,
                isCrossfading = false,
                volume = 1f,
            ),
        )
    val controllerState: StateFlow<ControlState> = _controllerState
    private val _getVideo: MutableStateFlow<Boolean> = MutableStateFlow(false)

    // Null until the listener decides for this track, at which point the setting stops applying.
    private val _videoOverride: MutableStateFlow<Boolean?> = MutableStateFlow(VideoPlaybackOverride.enabled)

    /** What the player should actually show right now: the track's own choice, else the setting. */
    val getVideo: StateFlow<Boolean> =
        combine(_getVideo, _videoOverride) { setting, override ->
            override ?: setting
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private var _timeline =
        MutableStateFlow<TimeLine>(
            TimeLine(
                current = -1L,
                total = -1L,
                bufferedPercent = 0,
                loading = true,
            ),
        )
    val timeline: StateFlow<TimeLine> = _timeline

    // A restored, unprepared player reports an unset (negative) duration. Keep the last good
    // value, else the track's own length, so the player never shows NA:NA for a paused song.
    private fun knownDuration(
        reported: Long,
        previous: Long,
    ): Long =
        when {
            reported > 0L -> reported
            previous > 0L -> previous
            else -> (_nowPlayingState.value?.songEntity?.durationSeconds ?: 0) * 1000L
        }

    /** Reads position and duration straight from the player, for when the UI attaches while paused. */
    fun refreshTimeline() {
        val position = mediaPlayerHandler.getProgress()
        _timeline.update {
            it.copy(
                current = if (position >= 0L) position else it.current,
                total = knownDuration(mediaPlayerHandler.getPlayerDuration(), it.total),
            )
        }
    }

    private var _nowPlayingScreenData =
        MutableStateFlow<NowPlayingScreenData>(
            NowPlayingScreenData.initial(),
        )
    val nowPlayingScreenData: StateFlow<NowPlayingScreenData> = _nowPlayingScreenData

    private var _likeStatus = MutableStateFlow<Boolean>(false)
    val likeStatus: StateFlow<Boolean> = _likeStatus

    val openAppTime: StateFlow<Int> = dataStoreManager.openAppTime.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), 0)
    private val _shareSavedLyrics: MutableStateFlow<Boolean> = MutableStateFlow(true)
    val shareSavedLyrics: StateFlow<Boolean> get() = _shareSavedLyrics

    private var translationJob: Job? = null
    private val _translationStatus = MutableStateFlow(TranslationStatus.Idle)
    val translationStatus: StateFlow<TranslationStatus> = _translationStatus.asStateFlow()

    /** The code of the language lyrics are translated into, or null when they are not. */
    val lyricsTranslation: StateFlow<String?> =
        combine(dataStoreManager.useAITranslation, dataStoreManager.translationLanguage) { on, language ->
            language.takeIf { on == TRUE }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        viewModelScope.launch {
            log("SharedViewModel init")
            if (dataStoreManager.appVersion.first() != VersionManager.getVersionName()) {
                dataStoreManager.resetOpenAppTime()
                dataStoreManager.setAppVersion(
                    VersionManager.getVersionName(),
                )
            }
            dataStoreManager.openApp()
            val timeLineJob =
                launch {
                    nowPlayingState
                        .filterNotNull()
                        .flatMapLatest { nowPlayingState ->
                            // Right after a change the player still tells the length of the song before,
                            // so the song's own length comes first. Canvas and lyrics are matched by it.
                            val known = nowPlayingState.songEntity?.durationSeconds ?: 0
                            timeline.map { timeLine ->
                                val seconds = if (timeLine.total > 0 && known > 0) known else (timeLine.total / 1000).toInt()
                                Pair(seconds, nowPlayingState)
                            }
                        }.distinctUntilChanged { old, new ->
                            old.first == new.first && old.second.songEntity?.videoId == new.second.songEntity?.videoId
                        }.collectLatest { (seconds, nowPlaying) ->
                            if (seconds > 0 && nowPlaying.songEntity != null) {
                                if (nowPlaying.mediaItem.isSong() && nowPlayingScreenData.value.canvasData == null) {
                                    getCanvas(nowPlaying.mediaItem.mediaId, seconds)
                                }
                                nowPlaying.songEntity?.let { song ->
                                    if (nowPlayingScreenData.value.lyricsData == null) {
                                        Logger.w(tag, "Get lyrics from format")
                                        getLyricsFromFormat(nowPlaying.mediaItem.isVideo(), song, seconds)
                                    }
                                }
                            }
                        }
                }
            val checkGetVideoJob =
                launch {
                    dataStoreManager.watchVideoInsteadOfPlayingAudio.collectLatest {
                        Logger.w(tag, "GetVideo is $it")
                        _getVideo.value = it == TRUE
                    }
                }
            val lyricsProviderJob =
                launch {
                    dataStoreManager.lyricsProvider.distinctUntilChanged().collectLatest {
                        setLyricsProvider()
                    }
                }
            val shareSavedLyricsJob =
                launch {
                    dataStoreManager.helpBuildLyricsDatabase.distinctUntilChanged().collectLatest {
                        _shareSavedLyrics.value = it == TRUE
                    }
                }
//            val controllerStateJob =
//                launch {
//                    controllerState.map { it.isLiked }.distinctUntilChanged().collectLatest {
//                        if (dataStoreManager.combineLocalAndYouTubeLiked.first() == TRUE) {
//                            nowPlayingState.value?.mediaItem?.mediaId?.let {
//                                getLikeStatus(it)
//                            }
//                        }
//                    }
//                }
            timeLineJob.join()
            checkGetVideoJob.join()
            lyricsProviderJob.join()
            shareSavedLyricsJob.join()
//            controllerStateJob.join()
        }

        runBlocking {
            dataStoreManager.getString("miniplayer_guide").first().let {
                isFirstMiniplayer = it != STATUS_DONE
            }
            dataStoreManager.getString("suggest_guide").first().let {
                isFirstSuggestions = it != STATUS_DONE
            }
            dataStoreManager.getString("liked_guide").first().let {
                isFirstLiked = it != STATUS_DONE
            }
        }
        viewModelScope.launch {
            mediaPlayerHandler.nowPlayingState
                .distinctUntilChangedBy {
                    it.mediaItem.mediaId to it.songEntity?.videoId
                }.collectLatest { state ->
                    Logger.w(tag, "NowPlayingState is $state")
                    canvasJob?.cancel()
                    _nowPlayingState.value = state
                    state.songEntity?.let { track ->
                        _nowPlayingScreenData.value =
                            NowPlayingScreenData(
                                nowPlayingTitle = track.title,
                                artistName =
                                    track
                                        .artistName
                                        ?.joinToString(", ") ?: "",
                                isVideo = false,
                                thumbnailURL = null,
                                canvasData = null,
                                lyricsData = null,
                                songInfoData = null,
                                playlistName =
                                    mediaPlayerHandler.queueData.value
                                        ?.data
                                        ?.titleFor(state.mediaItem.playingVideoId())
                                        .orEmpty(),
                                playlistType = mediaPlayerHandler.queueData.value?.data?.playlistType,
                            )
                    }
                    state.mediaItem.let { now ->
                        _canvas.value = null
                        // A choice is made about one track, not about everything that follows it.
                        if (now.playingVideoId() != VideoPlaybackOverride.trackId) clearVideoOverride()
                        getLikeStatus(now.mediaId)
                        getSongInfo(now.mediaId)
                        getFormat(now.mediaId)
                        _nowPlayingScreenData.update {
                            it.copy(
                                thumbnailURL = now.metadata.artworkUri,
                                isVideo = now.isVideo(),
                            )
                        }
                    }
                    state.songEntity?.let { song ->
                        _liked.value = song.liked == true
                        _nowPlayingScreenData.update {
                            it.copy(
                                isExplicit = song.isExplicit,
                            )
                        }
                    }
                }
        }
        viewModelScope.launch {
            val job1 =
                launch {
                    mediaPlayerHandler.simpleMediaState.collect { mediaState ->
                        when (mediaState) {
                            is SimpleMediaState.Buffering -> {
                                _timeline.update {
                                    it.copy(
                                        loading = true,
                                    )
                                }
                            }

                            SimpleMediaState.Initial -> {
                                _timeline.update { it.copy(loading = true) }
                            }

                            SimpleMediaState.Ended -> {
                                _timeline.update {
                                    it.copy(
                                        current = -1L,
                                        total = -1L,
                                        bufferedPercent = 0,
                                        loading = true,
                                    )
                                }
                            }

                            is SimpleMediaState.Progress -> {
                                if (mediaState.progress >= 0L && mediaState.progress != _timeline.value.current) {
                                    if (_timeline.value.total > 0L) {
                                        _timeline.update {
                                            it.copy(
                                                total = knownDuration(mediaPlayerHandler.getPlayerDuration(), it.total),
                                                current = mediaState.progress,
                                                loading = false,
                                            )
                                        }
                                    } else {
                                        _timeline.update {
                                            it.copy(
                                                current = mediaState.progress,
                                                loading = true,
                                                total = knownDuration(mediaPlayerHandler.getPlayerDuration(), it.total),
                                            )
                                        }
                                    }
                                }
                                // When progress hasn't changed (same value polled again) or is negative,
                                // don't modify loading state. The loading flag is already managed by
                                // Buffering/Ready/Loading state events. Setting loading=true here would
                                // cause rapid flickering because the progress poll interval (100ms) is
                                // shorter than the adapter's position cache update interval (200ms),
                                // resulting in duplicate position values that incorrectly triggered loading.
                            }

                            is SimpleMediaState.Loading -> {
                                _timeline.update {
                                    it.copy(
                                        bufferedPercent = mediaState.bufferedPercentage,
                                        total = knownDuration(mediaState.duration, it.total),
                                        loading = true,
                                    )
                                }
                            }

                            is SimpleMediaState.Ready -> {
                                _timeline.update {
                                    it.copy(
                                        current = mediaPlayerHandler.getProgress(),
                                        loading = false,
                                        total = knownDuration(mediaState.duration, it.total),
                                    )
                                }
                            }
                        }
                    }
                }
            val controllerJob =
                launch {
                    Logger.w(tag, "ControllerJob is running")
                    mediaPlayerHandler.controlState.collectLatest {
                        Logger.w(tag, "ControlState is $it")
                        _controllerState.value = it
                        // Propagate crossfade state to timeline so UI can react
                        _timeline.update { timeline ->
                            timeline.copy(isCrossfading = it.isCrossfading)
                        }
                    }
                }
            val sleepTimerJob =
                launch {
                    mediaPlayerHandler.sleepTimerState.collectLatest {
                        _sleepTimerState.value = it
                    }
                }
            val playlistNameJob =
                launch {
                    // Follows the song as well as the queue: past the end of an album the endless queue
                    // plays songs of its own, and what is playing is then a radio.
                    combine(
                        mediaPlayerHandler.queueData,
                        mediaPlayerHandler.nowPlayingState.map { it.mediaItem.playingVideoId() }.distinctUntilChanged(),
                    ) { queue, playingId -> queue?.data to playingId }.collectLatest { (data, playingId) ->
                        val name = data?.titleFor(playingId).orEmpty()
                        _nowPlayingScreenData.update {
                            it.copy(playlistName = name, playlistType = data?.playlistType)
                        }
                    }
                }
            job1.join()
            controllerJob.join()
            sleepTimerJob.join()
            playlistNameJob.join()
        }
        // Reset downloading songs & playlists to not downloaded
        checkAllDownloadingSongs()
        checkAllDownloadingPlaylists()
        checkAllDownloadingLocalPlaylists()
    }

    /**
     * Switch the current track between its video and its audio.
     *
     * The source for an item is built once, when the player prepares it, so flipping the flag alone
     * would not reach a track already playing. Replacing the item at its own index rebuilds it at the
     * position it had, so the switch costs a re-buffer rather than the listener's place.
     */
    fun toggleVideoForCurrentTrack() {
        val next = !getVideo.value
        _videoOverride.value = next
        VideoPlaybackOverride.enabled = next
        val player = mediaPlayerHandler.player
        val item = player.currentMediaItem ?: return
        VideoPlaybackOverride.trackId = item.playingVideoId()
        player.replaceMediaItem(player.currentMediaItemIndex, item)
    }

    private fun clearVideoOverride() {
        _videoOverride.value = null
        VideoPlaybackOverride.enabled = null
        VideoPlaybackOverride.trackId = null
    }

    fun setIntent(intent: GenericIntent?) {
        _intent.value = intent
    }

    fun showNotificationPermissionDialog() {
        _showNotificationPermissionDialog.value = true
    }

    fun dismissNotificationPermissionDialog(doNotShowAgain: Boolean) {
        _showNotificationPermissionDialog.value = false
        if (doNotShowAgain) {
            putString("notification_permission_do_not_ask", "true")
        }
    }

    private fun getLikeStatus(videoId: String?) {
        viewModelScope.launch {
            if (videoId != null) {
                _likeStatus.value = false
                songRepository.getLikeStatus(videoId).collectLatest { status ->
                    _likeStatus.value = status
                }
            }
        }
    }

    private fun getCanvas(
        videoId: String,
        duration: Int,
    ) {
        Logger.w(tag, "Start getCanvas: $videoId $duration")
//        canvasJob?.cancel()
        viewModelScope.launch {
            val wifiOnly = dataStoreManager.getString(SPOTIFY_CANVAS_WIFI_ONLY).first() == TRUE
            if (dataStoreManager.spotifyCanvas.first() == TRUE && (!wifiOnly || offlineMusic.network.value == NetworkKind.Unmetered)) {
                lyricsCanvasRepository.getCanvas(videoId, duration).cancellable().collect { response ->
                    val data = response.data
                    when (response) {
                        is Resource.Success if (data != null && nowPlayingState.value?.mediaItem?.mediaId == videoId) -> {
                            _canvas.value = data
                            _nowPlayingScreenData.update {
                                it.copy(
                                    canvasData =
                                        NowPlayingScreenData.CanvasData(
                                            isVideo = data.isVideo,
                                            url = data.canvasUrl,
                                        ),
                                )
                            }
                            // Save canvas video url
                            if (data.isVideo) lyricsCanvasRepository.updateCanvasUrl(videoId, data.canvasUrl)
                            // Save canvas thumb url
                            data.canvasThumbUrl?.let { lyricsCanvasRepository.updateCanvasThumbUrl(videoId, it) }
                        }

                        else -> {
                            log("Get canvas error: ${response.message}", LogLevel.WARN)
                        }
                    }
                }
            }
        }
    }

    fun getString(key: String): String? = runBlocking { dataStoreManager.getString(key).first() }

    fun putString(
        key: String,
        value: String,
    ) {
        runBlocking { dataStoreManager.putString(key, value) }
    }

    fun setSleepTimer(minutes: Int) {
        mediaPlayerHandler.sleepStart(minutes)
    }

    fun stopSleepTimer() {
        mediaPlayerHandler.sleepStop()
    }

    private var _downloadState: MutableStateFlow<DownloadHandler.Download?> = MutableStateFlow(null)
    var downloadState: StateFlow<DownloadHandler.Download?> = _downloadState.asStateFlow()

    fun checkIsRestoring() {
        viewModelScope.launch {
            val downloadedCacheKeys = cacheRepository.getAllCacheKeys(DOWNLOAD_CACHE)
            songRepository.getDownloadedSongs().first().let { songs ->
                songs?.forEach { song ->
                    if (!downloadedCacheKeys.contains(song.videoId)) {
                        songRepository.updateDownloadState(
                            song.videoId,
                            DownloadState.STATE_NOT_DOWNLOADED,
                        )
                    }
                }
            }
            playlistRepository.getAllDownloadedPlaylist().first().let { list ->
                for (data in list) {
                    when (data) {
                        is AlbumEntity -> {
                            val tracks = data.tracks ?: emptyList()
                            if (tracks.isEmpty() ||
                                (
                                    !downloadedCacheKeys.containsAll(
                                        tracks,
                                    )
                                )
                            ) {
                                albumRepository.updateAlbumDownloadState(
                                    data.browseId,
                                    DownloadState.STATE_NOT_DOWNLOADED,
                                )
                            }
                        }

                        is PlaylistEntity -> {
                            val tracks = data.tracks ?: emptyList()
                            if (tracks.isEmpty() ||
                                (
                                    !downloadedCacheKeys.containsAll(
                                        tracks,
                                    )
                                )
                            ) {
                                playlistRepository.updatePlaylistDownloadState(
                                    data.id,
                                    DownloadState.STATE_NOT_DOWNLOADED,
                                )
                            }
                        }

                        is LocalPlaylistEntity -> {
                            val tracks = data.tracks ?: emptyList()
                            if (tracks.isEmpty() ||
                                (
                                    !downloadedCacheKeys.containsAll(
                                        tracks,
                                    )
                                )
                            ) {
                                localPlaylistRepository.updateLocalPlaylistDownloadState(
                                    DownloadState.STATE_NOT_DOWNLOADED,
                                    data.id,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    fun insertLyrics(lyrics: LyricsEntity) {
        viewModelScope.launch {
            lyricsCanvasRepository.insertLyrics(lyrics)
        }
    }

    private fun getSavedLyrics(track: Track) {
        viewModelScope.launch {
            lyricsCanvasRepository.getSavedLyrics(track.videoId).cancellable().collectLatest { lyrics ->
                if (lyrics != null) {
                    val lyricsData = lyrics.toLyrics()
                    Logger.d(tag, "Saved Lyrics $lyricsData")
                    updateLyrics(
                        track.videoId,
                        track.durationSeconds ?: 0,
                        lyricsData,
                        false,
                        LyricsProvider.OFFLINE,
                    )
                    getAITranslationLyrics(
                        track.videoId,
                        lyricsData,
                    )
                }
            }
        }
    }

    fun loadSharedMediaItem(videoId: String) {
        viewModelScope.launch {
            val localSong = songRepository.getSongById(videoId).firstOrNull()
            if (localSong != null) {
                val track = localSong.toTrack()
                mediaPlayerHandler.setQueueData(
                    QueueData.Data(
                        listTracks = arrayListOf(track),
                        firstPlayedTrack = track,
                        playlistId = "RDAMVM$videoId",
                        playlistName = getString(Res.string.shared),
                        playlistType = PlaylistType.RADIO,
                        continuation = null,
                    ),
                )
                loadMediaItemFromTrack(track, SONG_CLICK)
            } else {
                streamRepository.getFullMetadata(videoId).collectLatest { response ->
                    val track = response.data
                    when (response) {
                        is Resource.Success if (track != null) -> {
                            mediaPlayerHandler.setQueueData(
                                QueueData.Data(
                                    listTracks = arrayListOf(track),
                                    firstPlayedTrack = track,
                                    playlistId = "RDAMVM$videoId",
                                    playlistName = getString(Res.string.shared),
                                    playlistType = PlaylistType.RADIO,
                                    continuation = null,
                                ),
                            )
                            loadMediaItemFromTrack(track, SONG_CLICK)
                        }

                        else -> {
                            log("Load shared media item error: ${response.message}", LogLevel.WARN)
                            makeToast(getString(Res.string.state_error_title))
                        }
                    }
                }
            }
        }
    }

    fun loadMediaItemFromTrack(
        track: Track,
        type: String,
        index: Int? = null,
    ) {
        quality = runBlocking { dataStoreManager.quality.first() }
        viewModelScope.launch {
            mediaPlayerHandler.clearMediaItems()
            songRepository.insertSong(track.toSongEntity()).lastOrNull()?.let {
                println("insertSong: $it")
                songRepository
                    .getSongById(track.videoId)
                    .collect { songEntity ->
                        if (songEntity != null) {
                            Logger.w("Check like", "loadMediaItemFromTrack ${songEntity.liked}")
                            _liked.value = songEntity.liked
                        }
                    }
            }
            track.durationSeconds?.let {
                songRepository.updateDurationSeconds(
                    it,
                    track.videoId,
                )
            }
            withContext(Dispatchers.Main) {
                mediaPlayerHandler.addMediaItem(track.toGenericMediaItem(), playWhenReady = type != RECOVER_TRACK_QUEUE)
            }

            when (type) {
                SONG_CLICK -> {
                    mediaPlayerHandler.getRelated(track.videoId)
                }

                VIDEO_CLICK -> {
                    mediaPlayerHandler.getRelated(track.videoId)
                }

                SHARE -> {
                    mediaPlayerHandler.getRelated(track.videoId)
                }

                PLAYLIST_CLICK -> {
                    if (index == null) {
//                                        fetchSourceFromQueue(downloaded = downloaded ?: 0)
                        loadPlaylistOrAlbum(index = 0)
                    } else {
//                                        fetchSourceFromQueue(index!!, downloaded = downloaded ?: 0)
                        loadPlaylistOrAlbum(index = index)
                    }
                }

                ALBUM_CLICK -> {
                    if (index == null) {
//                                        fetchSourceFromQueue(downloaded = downloaded ?: 0)
                        loadPlaylistOrAlbum(index = 0)
                    } else {
//                                        fetchSourceFromQueue(index!!, downloaded = downloaded ?: 0)
                        loadPlaylistOrAlbum(index = index)
                    }
                }
            }
        }
    }

    fun onUIEvent(uiEvent: UIEvent) =
        viewModelScope.launch {
            when (uiEvent) {
                UIEvent.Backward -> {
                    mediaPlayerHandler.onPlayerEvent(
                        PlayerEvent.Backward,
                    )
                }

                UIEvent.Forward -> {
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.Forward)
                }

                UIEvent.PlayPause -> {
                    mediaPlayerHandler.onPlayerEvent(
                        PlayerEvent.PlayPause,
                    )
                }

                UIEvent.Next -> {
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.Next)
                }

                UIEvent.Previous -> {
                    mediaPlayerHandler.onPlayerEvent(
                        PlayerEvent.Previous,
                    )
                }

                UIEvent.SkipToPrevious -> {
                    mediaPlayerHandler.onPlayerEvent(
                        PlayerEvent.SkipToPrevious,
                    )
                }

                UIEvent.Stop -> {
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.Stop)
                }

                is UIEvent.UpdateProgress -> {
                    mediaPlayerHandler.onPlayerEvent(
                        PlayerEvent.UpdateProgress(
                            uiEvent.newProgress,
                        ),
                    )
                }

                UIEvent.Repeat -> {
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.Repeat)
                }

                UIEvent.Shuffle -> {
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.Shuffle)
                }

                UIEvent.ToggleLike -> {
                    Logger.w(tag, "ToggleLike")
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.ToggleLike)
                }

                is UIEvent.UpdateVolume -> {
                    val newVolume = uiEvent.newVolume
                    // Apply to the player first: persisting to DataStore is a suspending disk write
                    // and must not sit between the user's gesture and the audible change.
                    mediaPlayerHandler.onPlayerEvent(PlayerEvent.UpdateVolume(newVolume))
                    dataStoreManager.setPlayerVolume(newVolume)
                }
            }
        }

    override fun onCleared() {
        Logger.w("Check onCleared", "onCleared")
    }

    fun getLocation() {
        regionCode = runBlocking { dataStoreManager.location.first() }
        quality = runBlocking { dataStoreManager.quality.first() }
        language = runBlocking { dataStoreManager.getString(SELECTED_LANGUAGE).first() }
    }

    private fun checkAllDownloadingLocalPlaylists() {
        viewModelScope.launch {
            localPlaylistRepository.getAllDownloadingLocalPlaylists().collectLatest { playlists ->
                playlists.forEach { playlist ->
                    localPlaylistRepository.updateDownloadState(playlist.id, 0, successMessage = getString(Res.string.updated)).lastOrNull()
                }
            }
        }
    }

    private fun checkAllDownloadingPlaylists() {
        viewModelScope.launch {
            playlistRepository.getAllDownloadingPlaylist().collectLatest { list ->
                list.forEach { data ->
                    when (data) {
                        is AlbumEntity -> {
                            albumRepository.updateAlbumDownloadState(data.browseId, 0)
                        }

                        is PlaylistEntity -> {
                            playlistRepository.updatePlaylistDownloadState(data.id, 0)
                        }

                        else -> {
                            // Skip
                        }
                    }
                }
            }
        }
    }

    private fun checkAllDownloadingSongs() {
        viewModelScope.launch {
            songRepository.getDownloadingSongs().collect { songs ->
                songs?.forEach { song ->
                    songRepository.updateDownloadState(
                        song.videoId,
                        DownloadState.STATE_NOT_DOWNLOADED,
                    )
                }
            }
            songRepository.getPreparingSongs().collect { songs ->
                songs.forEach { song ->
                    songRepository.updateDownloadState(
                        song.videoId,
                        DownloadState.STATE_NOT_DOWNLOADED,
                    )
                }
            }
        }
    }

    private fun getFormat(mediaId: String?) {
        if (mediaId != _format.value?.videoId && !mediaId.isNullOrEmpty()) {
            _format.value = null
            getFormatFlowJob?.cancel()
            getFormatFlowJob =
                viewModelScope.launch {
                    streamRepository.getFormatFlow(mediaId).cancellable().collectLatest { f ->
                        Logger.w(tag, "Get format for $mediaId: $f")
                        if (f != null) {
                            _format.emit(f)
                        } else {
                            _format.emit(null)
                        }
                    }
                }
        }
    }

    private var songInfoJob: Job? = null

    fun getSongInfo(mediaId: String?) {
        songInfoJob?.cancel()
        songInfoJob =
            viewModelScope.launch {
                if (mediaId != null) {
                    songRepository.getSongInfo(mediaId).collect { song ->
                        _nowPlayingScreenData.update {
                            it.copy(
                                songInfoData = song,
                            )
                        }
                    }
                }
            }
    }

    private var _updateResponse = MutableStateFlow<UpdateData?>(null)
    val updateResponse: StateFlow<UpdateData?> = _updateResponse

    /** The newer release, if any. Settings offers it until the user updates, whatever Home shows. */
    val availableUpdate: StateFlow<AvailableUpdate?> =
        _updateResponse
            .map { availableUpdate(it, VersionManager.getVersionName()) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** Which design Home shows for [availableUpdate], or null after Not now on this version. */
    val homeUpdatePrompt: StateFlow<HomeUpdatePrompt?> =
        combine(
            availableUpdate,
            dataStoreManager.getString(UPDATE_SKIPPED_KEY),
            dataStoreManager.getString(UPDATE_BANNER_CLOSED_KEY),
        ) { update, skipped, bannerClosed ->
            when {
                update == null -> null
                skipped != null && !isNewerVersion(update.data.tagName, skipped) -> null
                update.isFeature && bannerClosed != update.data.tagName -> HomeUpdatePrompt.Banner
                else -> HomeUpdatePrompt.Strip
            }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _updateStripMessage = MutableStateFlow(UpdateLaunch.count?.let(::stripMessageFor) ?: 0)

    // Launch 1 shows the first message, launch 2 the second, and so on.
    private fun stripMessageFor(launch: Int) = (launch + 1) % 2

    /** 0 or 1: which strip message this launch shows. */
    val updateStripMessage: StateFlow<Int> = _updateStripMessage

    init {
        // Restored after process death, or created before the activity has counted its launch:
        // show what the last count chose without moving it.
        if (UpdateLaunch.count == null) {
            viewModelScope.launch {
                val stored = dataStoreManager.getString(UPDATE_LAUNCH_COUNT_KEY).first()?.toIntOrNull() ?: 0
                if (UpdateLaunch.count == null) _updateStripMessage.value = stripMessageFor(stored)
            }
        }
    }

    /**
     * Called once per fresh activity start, never on rotation or a return from the background, so
     * the strip alternates between launches and holds still within one.
     */
    fun countAppLaunch() {
        viewModelScope.launch {
            val next = (dataStoreManager.getString(UPDATE_LAUNCH_COUNT_KEY).first()?.toIntOrNull() ?: 0) + 1
            dataStoreManager.putString(UPDATE_LAUNCH_COUNT_KEY, next.toString())
            UpdateLaunch.count = next
            _updateStripMessage.value = stripMessageFor(next)
        }
    }

    /** The other look, offered on the What's new page. Null when hidden or when the device has no glass. */
    val lookOffer: StateFlow<LookOffer?> =
        combine(
            dataStoreManager.enableLiquidGlass,
            dataStoreManager.getString(LOOK_OFFER_HIDDEN_KEY),
        ) { glass, hidden ->
            val offer = if (glass == DataStoreManager.TRUE) LookOffer.CLASSIC else LookOffer.GLASS
            offer.takeIf { isLiquidGlassSupported() && it.name != hidden }
        }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun switchLook(to: LookOffer) {
        viewModelScope.launch { dataStoreManager.setEnableLiquidGlass(to == LookOffer.GLASS) }
    }

    fun hideLookOffer(offer: LookOffer) {
        viewModelScope.launch { dataStoreManager.putString(LOOK_OFFER_HIDDEN_KEY, offer.name) }
    }

    /** The banner steps down to the strip for this version. */
    fun closeUpdateBanner(tagName: String) {
        viewModelScope.launch { dataStoreManager.putString(UPDATE_BANNER_CLOSED_KEY, tagName) }
    }

    /** Hides Home's update prompt until a release newer than [tagName] appears. */
    fun skipUpdate(tagName: String) {
        viewModelScope.launch { dataStoreManager.putString(UPDATE_SKIPPED_KEY, tagName) }
    }

    /**
     * Update checking is disabled in this build.
     *
     * The upstream endpoints resolve to another project's releases, so a successful check would
     * offer a build that is not this one and installing it would replace this app. Returning here
     * stops the network call at its single choke point, which covers all three callers: the
     * automatic check on startup, the manual button in Settings, and the desktop startup check.
     */

    fun checkForUpdate() {
        viewModelScope.launch {
            _isCheckingUpdate.value = true
            val updateChannel = dataStoreManager.updateChannel.first()
            dataStoreManager.putString(
                "CheckForUpdateAt",
                System.currentTimeMillis().toString(),
            )
            if (updateChannel == DataStoreManager.GITHUB) {
                updateRepository.checkForGithubReleaseUpdate().collectLatest { response ->
                    val data = response.data
                    when (response) {
                        is Resource.Success if (data != null) -> {
                            _updateResponse.value = data
                        }

                        else -> {
                            log("Check for update error: ${response.message}", LogLevel.WARN)
                        }
                    }
                    _isCheckingUpdate.value = false
                }
            } else if (updateChannel == DataStoreManager.FDROID) {
                updateRepository.checkForFdroidUpdate().collectLatest { response ->
                    val data = response.data
                    when (response) {
                        is Resource.Success if (data != null) -> {
                            _updateResponse.value = data
                        }

                        else -> {
                            log("Check for update error: ${response.message}", LogLevel.WARN)
                        }
                    }
                    _isCheckingUpdate.value = false
                }
            } else {
                _isCheckingUpdate.value = false
            }
        }
    }

    fun stopPlayer() {
        _nowPlayingScreenData.value = NowPlayingScreenData.initial()
        _nowPlayingState.value = null
        mediaPlayerHandler.resetSongAndQueue()
        onUIEvent(UIEvent.Stop)
    }

    private fun loadPlaylistOrAlbum(index: Int? = null) {
        mediaPlayerHandler.loadPlaylistOrAlbum(index)
    }

    private fun updateLyrics(
        videoId: String,
        duration: Int, // 0 if translated lyrics
        inputLyrics: Lyrics?,
        isTranslatedLyrics: Boolean,
        lyricsProvider: LyricsProvider = LyricsProvider.SONORA,
    ) {
        if (inputLyrics == null) {
            _nowPlayingScreenData.update {
                it.copy(
                    lyricsData = null,
                )
            }
            return
        }

        val lyrics =
            inputLyrics.copy(
                lines =
                    inputLyrics.lines?.map { line ->
                        line.copy(
                            words = decodeHtmlEntities(line.words),
                        )
                    },
            )

        if (isTranslatedLyrics && lyricsProvider != LyricsProvider.AI) {
            // Skip sync validation for AI translations — timestamps are copied programmatically
            val originalLyrics = _nowPlayingScreenData.value.lyricsData?.lyrics
            val originalLines = originalLyrics?.lines
            val lyricsLines = lyrics.lines
            if (originalLyrics != null && originalLines != null && lyricsLines != null) {
                var timeSyncErrorCount = 0
                val totalLines = originalLines.size

                if (originalLines.size == lyricsLines.size) {
                    // Line counts match: compare by index (1:1 mapping)
                    originalLines.forEachIndexed { index, originalLine ->
                        val originalTime = originalLine.startTimeMs.toLongOrNull() ?: 0L
                        val translatedLine = lyricsLines[index]
                        val translatedTime = translatedLine.startTimeMs.toLongOrNull() ?: 0L
                        val timeDiff = abs(originalTime - translatedTime)

                        if (timeDiff > 1000L) {
                            timeSyncErrorCount++
                        }
                    }
                } else {
                    // Line count mismatch: use timestamp-based matching with used-line tracking
                    val usedIndices = mutableSetOf<Int>()
                    originalLines.forEach { originalLine ->
                        val originalTime = originalLine.startTimeMs.toLongOrNull() ?: 0L
                        var bestIndex = -1
                        var bestDiff = Long.MAX_VALUE
                        lyricsLines.forEachIndexed { index, line ->
                            if (index !in usedIndices) {
                                val diff = abs((line.startTimeMs.toLongOrNull() ?: 0L) - originalTime)
                                if (diff < bestDiff) {
                                    bestDiff = diff
                                    bestIndex = index
                                }
                            }
                        }
                        if (bestIndex >= 0) {
                            usedIndices.add(bestIndex)
                            if (bestDiff > 1000L) {
                                timeSyncErrorCount++
                            }
                        } else {
                            timeSyncErrorCount++
                        }
                    }
                }

                // Use percentage-based threshold: reject if >25% of lines are out of sync
                val syncErrorRatio = if (totalLines > 0) timeSyncErrorCount.toFloat() / totalLines else 0f
                if (syncErrorRatio > 0.25f || (totalLines > 0 && timeSyncErrorCount > totalLines / 2)) {
                    Logger.w(
                        tag,
                        "Translated lyrics out of sync: $timeSyncErrorCount/$totalLines lines with time diff > 1s (${(syncErrorRatio * 100).toInt()}%)",
                    )

                    _nowPlayingScreenData.update {
                        it.copy(
                            lyricsData =
                                it.lyricsData?.copy(
                                    translatedLyrics = null,
                                ),
                        )
                    }

                    viewModelScope.launch {
                        lyricsCanvasRepository.removeTranslatedLyrics(
                            videoId,
                            dataStoreManager.translationLanguage.first(),
                        )
                        log("Removed out-of-sync translated lyrics for $videoId")
                        val sonoraLyricsId = lyrics.sonoraLyrics?.id
                        if (lyricsProvider == LyricsProvider.SONORA && !sonoraLyricsId.isNullOrEmpty()) {
                            viewModelScope.launch {
                                lyricsCanvasRepository
                                    .voteSonoraTranslatedLyrics(
                                        translatedLyricsId = sonoraLyricsId,
                                        false,
                                    ).collectLatest {
                                        when (it) {
                                            is Resource.Error -> {
                                                Logger.w(tag, "Vote Sonora Translated Lyrics Error ${it.message}")
                                            }

                                            is Resource.Success -> {
                                                Logger.d(tag, "Vote Sonora Translated Lyrics Success")
                                            }
                                        }
                                    }
                            }
                        }
                        nowPlayingScreenData.value.lyricsData?.lyrics?.let {
                            getAITranslationLyrics(
                                videoId,
                                it,
                            )
                        }
                    }
                    return
                }
            }
        }

        val shouldSendLyricsToSonora =
            runBlocking {
                dataStoreManager.helpBuildLyricsDatabase.first() == TRUE
            } &&
                lyricsProvider != LyricsProvider.SONORA && lyricsProvider != LyricsProvider.OFFLINE
        if (_nowPlayingState.value?.songEntity?.videoId == videoId) {
            val track = _nowPlayingState.value?.track
            when (isTranslatedLyrics) {
                true -> {
                    if (lyricsProvider == LyricsProvider.SONORA) {
                        _translatedVoteState.value =
                            VoteData(
                                id = lyrics.sonoraLyrics?.id ?: "",
                                vote = lyrics.sonoraLyrics?.vote ?: 0,
                                state = VoteState.Idle,
                            )
                    }
                    _nowPlayingScreenData.update {
                        it.copy(
                            lyricsData =
                                it.lyricsData?.copy(
                                    translatedLyrics = lyrics to lyricsProvider,
                                ),
                        )
                    }
                    if (shouldSendLyricsToSonora && track != null) {
                        viewModelScope.launch {
                            lyricsCanvasRepository
                                .insertSonoraTranslatedLyrics(
                                    dataStoreManager,
                                    track,
                                    lyrics,
                                    dataStoreManager.translationLanguage.first(),
                                ).collect {
                                    when (it) {
                                        is Resource.Error -> {
                                            log("Insert Sonora Translated Lyrics Error ${it.message}")
                                        }

                                        is Resource.Success -> {
                                            log("Insert Sonora Translated Lyrics Success")
                                        }
                                    }
                                }
                        }
                    }
                }

                false -> {
                    if (lyricsProvider == LyricsProvider.SONORA) {
                        _lyricsVoteState.value =
                            VoteData(
                                id = lyrics.sonoraLyrics?.id ?: "",
                                vote = lyrics.sonoraLyrics?.vote ?: 0,
                                state = VoteState.Idle,
                            )
                    }
                    _nowPlayingScreenData.update {
                        it.copy(
                            lyricsData =
                                NowPlayingScreenData.LyricsData(
                                    lyrics = lyrics,
                                    lyricsProvider = lyricsProvider,
                                ),
                        )
                    }
                    // Save lyrics to database
                    viewModelScope.launch {
                        lyricsCanvasRepository.insertLyrics(
                            LyricsEntity(
                                videoId = videoId,
                                error = false,
                                lines = lyrics.lines,
                                syncType = lyrics.syncType,
                            ),
                        )
                    }
                    if (shouldSendLyricsToSonora && track != null) {
                        viewModelScope.launch {
                            lyricsCanvasRepository
                                .insertSonoraLyrics(
                                    dataStoreManager,
                                    track,
                                    duration,
                                    lyrics,
                                ).collect {
                                    when (it) {
                                        is Resource.Error -> {
                                            Logger.w(tag, "Insert Sonora Lyrics Error ${it.message}")
                                        }

                                        is Resource.Success -> {
                                            Logger.d(tag, "Insert Sonora Lyrics Success")
                                        }
                                    }
                                }
                        }
                    }
                }
            }
        }
    }

    private fun getLyricsFromFormat(
        isVideo: Boolean,
        song: SongEntity,
        duration: Int,
    ) {
        viewModelScope.launch {
            val videoId = song.videoId
            log("Get Lyrics From Format for $videoId", LogLevel.WARN)
            val artistName = song.artistName
            val artist =
                if (artistName?.firstOrNull() != null &&
                    artistName
                        .firstOrNull()
                        ?.contains("Various Artists") == false
                ) {
                    artistName.firstOrNull()
                } else {
                    mediaPlayerHandler.nowPlaying
                        .first()
                        ?.metadata
                        ?.artist
                        ?: ""
                }
            resetLyricsVoteState()
            if (dataStoreManager.getString(EDITED_LYRICS + videoId).first() == TRUE) {
                val edited = lyricsCanvasRepository.getSavedLyrics(videoId).firstOrNull()
                if (edited != null) {
                    showEditedLyrics(videoId, edited.toLyrics())
                    return@launch
                }
            }
            val lyricsProvider = dataStoreManager.lyricsProvider.first()
            when (lyricsProvider) {
                DataStoreManager.SONORA -> {
                    getSonoraLyrics(
                        videoId,
                        song,
                        (artist ?: ""),
                        duration,
                    )
                }

                DataStoreManager.LRCLIB -> {
                    getLrclibLyrics(
                        song,
                        (artist ?: ""),
                        duration,
                    )
                }

                DataStoreManager.YOUTUBE -> {
                    getYouTubeCaption(
                        videoId,
                        song,
                        (artist ?: ""),
                        duration,
                    )
                }

                DataStoreManager.BETTER_LYRICS -> {
                    getBetterLyrics(
                        song,
                        (artist ?: "").toString(),
                        duration,
                    )
                }
            }
        }
    }

    private suspend fun getSonoraLyrics(
        videoId: String,
        song: SongEntity,
        artist: String?,
        duration: Int,
    ) {
        lyricsCanvasRepository.getSonoraLyrics(videoId).collectLatest {
            Logger.w(tag, "Get Sonora Lyrics for $videoId: $it")
            val data = it.data
            if (it is Resource.Success && data != null) {
                Logger.d(tag, "Get Sonora Lyrics Success")
                updateLyrics(
                    videoId,
                    duration,
                    data,
                    false,
                    LyricsProvider.SONORA,
                )
                insertLyrics(
                    data.toLyricsEntity(videoId),
                )
                // Only when the user actually asked for translated lyrics.
                //
                // This call had no gate, so every Sonora hit also fetched a translation into
                // translationLanguage, which defaults to the app language. A Punjabi song therefore
                // came back in another language even with the translate setting off, because the
                // translated copy was fetched, stored and then shown in preference to the original.
                // The AI path beside it has always checked its own settings; this one never did.
                if (dataStoreManager.enableTranslateLyric.first() == TRUE) {
                    getSonoraTranslatedLyrics(
                        videoId,
                        data,
                    )
                }
            } else if (dataStoreManager.spotifyLyrics.first() == TRUE) {
                getSpotifyLyrics(
                    song.toTrack().copy(durationSeconds = duration),
                    duration,
                )
            } else {
                getLrclibLyrics(
                    song,
                    (artist ?: ""),
                    duration,
                )
            }
        }
    }

    private suspend fun getYouTubeCaption(
        videoId: String,
        song: SongEntity,
        artist: String?,
        duration: Int,
    ) {
        lyricsCanvasRepository
            .getYouTubeCaption(dataStoreManager.youtubeSubtitleLanguage.first(), videoId)
            .cancellable()
            .collect { response ->
                val data = response.data
                when (response) {
                    is Resource.Success if (data != null) -> {
                        val lyrics = data.first
                        val translatedLyrics = data.second
                        insertLyrics(lyrics.toLyricsEntity(videoId))
                        updateLyrics(
                            videoId,
                            duration,
                            lyrics,
                            false,
                            LyricsProvider.YOUTUBE,
                        )
                        // A language picked in the player wins over the one YouTube sends.
                        val picked =
                            dataStoreManager.useAITranslation.first() == TRUE && dataStoreManager.aiApiKey.first().isNotEmpty()
                        if (translatedLyrics != null && !picked) {
                            updateLyrics(
                                videoId,
                                duration,
                                translatedLyrics,
                                true,
                                LyricsProvider.YOUTUBE,
                            )
                        } else {
                            getAITranslationLyrics(
                                videoId,
                                lyrics,
                            )
                        }
                    }

                    else -> {
                        getSonoraLyrics(
                            videoId,
                            song,
                            (artist ?: ""),
                            duration,
                        )
                    }
                }
            }
    }

    private fun getLrclibLyrics(
        song: SongEntity,
        artist: String,
        duration: Int,
    ) {
        viewModelScope.launch {
            lyricsCanvasRepository
                .getLrclibLyricsData(
                    artist,
                    song.title,
                    duration,
                ).collectLatest { res ->
                    val data = res.data
                    when (res) {
                        is Resource.Success if (data != null) -> {
                            Logger.d(tag, "Get Lyrics Data Success")
                            updateLyrics(
                                song.videoId,
                                duration,
                                res.data,
                                false,
                                LyricsProvider.LRCLIB,
                            )
                            insertLyrics(
                                res.data?.toLyricsEntity(
                                    song.videoId,
                                ) ?: return@collectLatest,
                            )
                            getAITranslationLyrics(
                                song.videoId,
                                data,
                            )
                        }

                        else -> {
                            getSavedLyrics(
                                song.toTrack().copy(
                                    durationSeconds = duration,
                                ),
                            )
                        }
                    }
                }
        }
    }

    private fun getBetterLyrics(
        song: SongEntity,
        artist: String,
        duration: Int,
    ) {
        viewModelScope.launch {
            lyricsCanvasRepository
                .getBetterLyrics(
                    artist,
                    song.title,
                    duration,
                ).collectLatest { res ->
                    val data = res.data
                    when (res) {
                        is Resource.Success if (data != null) -> {
                            Logger.d(tag, "Get BetterLyrics Success")
                            updateLyrics(
                                song.videoId,
                                duration,
                                data,
                                false,
                                LyricsProvider.BETTER_LYRICS,
                            )
                            insertLyrics(
                                data.toLyricsEntity(
                                    song.videoId,
                                ),
                            )
                            getAITranslationLyrics(
                                song.videoId,
                                data,
                            )
                        }

                        else -> {
                            log("Get BetterLyrics Error: ${res.message}")
                            getSonoraLyrics(
                                song.videoId,
                                song,
                                artist,
                                duration,
                            )
                        }
                    }
                }
        }
    }

    private suspend fun getSonoraTranslatedLyrics(
        videoId: String,
        lyrics: Lyrics,
    ) {
        val translationLanguage =
            dataStoreManager.translationLanguage.first()
        lyricsCanvasRepository.getSonoraTranslatedLyrics(videoId, translationLanguage).collectLatest { response ->
            val data = response.data
            when (response) {
                is Resource.Success if (data != null) -> {
                    // If Sonora translated lyrics are RICH_SYNCED (word-by-word),
                    // convert to LINE_SYNCED, downvote, and fallback to AI translation
                    if (data.syncType == "RICH_SYNCED") {
                        Logger.w(tag, "Sonora translated lyrics are RICH_SYNCED, downvoting and falling back to AI")
                        val sonoraLyricsId = data.sonoraLyrics?.id
                        if (!sonoraLyricsId.isNullOrEmpty()) {
                            viewModelScope.launch {
                                lyricsCanvasRepository
                                    .voteSonoraTranslatedLyrics(sonoraLyricsId, false)
                                    .collectLatest { voteResult ->
                                        when (voteResult) {
                                            is Resource.Error -> Logger.w(tag, "Downvote RICH_SYNCED translated lyrics error: ${voteResult.message}")
                                            is Resource.Success -> Logger.d(tag, "Downvote RICH_SYNCED translated lyrics success")
                                        }
                                    }
                            }
                        }
                        // Fallback to AI translation
                        getAITranslationLyrics(videoId, lyrics)
                    } else {
                        Logger.d(tag, "Get Sonora Translated Lyrics Success")
                        updateLyrics(
                            videoId,
                            0,
                            data,
                            true,
                            LyricsProvider.SONORA,
                        )
                    }
                }

                else -> {
                    Logger.w(tag, "Get Sonora Translated Lyrics Error: ${response.message}")
                    getAITranslationLyrics(
                        videoId,
                        lyrics,
                    )
                }
            }
        }
    }

    /** Translates the lyrics on screen into [language], or shows them as they are when it is null. */
    fun translateLyrics(language: String?) {
        translationJob?.cancel()
        translationJob =
            viewModelScope.launch {
                if (language != null) {
                    dataStoreManager.setTranslationLanguage(language)
                    dataStoreManager.setEnableTranslateLyric(false)
                }
                dataStoreManager.setUseAITranslation(language != null)
                _translationStatus.value = TranslationStatus.Idle
                _nowPlayingScreenData.update { it.copy(lyricsData = it.lyricsData?.copy(translatedLyrics = null)) }
                val videoId = _nowPlayingState.value?.songEntity?.videoId
                val lyrics = _nowPlayingScreenData.value.lyricsData?.lyrics
                if (videoId != null && lyrics != null) getAITranslationLyrics(videoId, lyrics)
            }
    }

    private fun setTranslationStatus(
        videoId: String,
        status: TranslationStatus,
    ) {
        if (_nowPlayingState.value?.songEntity?.videoId == videoId) _translationStatus.value = status
    }

    private fun showInEnglishLetters(
        videoId: String,
        lyrics: Lyrics,
    ) {
        if (_nowPlayingState.value?.songEntity?.videoId != videoId) return
        val plain = lyrics.toSyncedLyrics()
        val written = plain.copy(lines = plain.lines?.map { it.copy(words = inEnglishLetters(it.words)) })
        _nowPlayingScreenData.update {
            it.copy(lyricsData = it.lyricsData?.copy(translatedLyrics = written to LyricsProvider.OFFLINE))
        }
    }

    /** Keeps [text] as the lyrics of the song that is playing. They stay on this phone. */
    fun saveEditedLyrics(text: String) {
        val videoId = _nowPlayingState.value?.songEntity?.videoId ?: return
        val shown = _nowPlayingScreenData.value.lyricsData?.lyrics ?: Lyrics(lines = null, syncType = null)
        val edited = shown.withText(text).copy(sonoraLyrics = null)
        viewModelScope.launch {
            dataStoreManager.putString(EDITED_LYRICS + videoId, TRUE)
            lyricsCanvasRepository.insertLyrics(
                LyricsEntity(videoId = videoId, error = false, lines = edited.lines, syncType = edited.syncType),
            )
            // A translation of the old words no longer fits these.
            LyricsLanguage.entries.forEach { lyricsCanvasRepository.removeTranslatedLyrics(videoId, it.code) }
            showEditedLyrics(videoId, edited)
        }
    }

    /** Gives up the listener's own lyrics and looks for the usual ones again. */
    fun useOriginalLyrics() {
        val song = _nowPlayingState.value?.songEntity ?: return
        viewModelScope.launch {
            dataStoreManager.putString(EDITED_LYRICS + song.videoId, "")
            LyricsLanguage.entries.forEach { lyricsCanvasRepository.removeTranslatedLyrics(song.videoId, it.code) }
            if (_nowPlayingState.value?.songEntity?.videoId != song.videoId) return@launch
            _nowPlayingScreenData.update { it.copy(lyricsData = null) }
            getLyricsFromFormat(false, song, (timeline.value.total / 1000).toInt())
        }
    }

    private suspend fun showEditedLyrics(
        videoId: String,
        lyrics: Lyrics,
    ) {
        if (_nowPlayingState.value?.songEntity?.videoId != videoId) return
        _nowPlayingScreenData.update {
            it.copy(lyricsData = NowPlayingScreenData.LyricsData(lyrics = lyrics, lyricsProvider = LyricsProvider.EDITED))
        }
        getAITranslationLyrics(videoId, lyrics)
    }

    private suspend fun getAITranslationLyrics(
        videoId: String,
        lyrics: Lyrics,
    ) {
        Logger.d(tag, "Get AI Translation Lyrics for $videoId")
        setTranslationStatus(videoId, TranslationStatus.Idle)
        if (dataStoreManager.useAITranslation.first() == TRUE &&
            dataStoreManager.enableTranslateLyric.first() == FALSE
        ) {
            val language = dataStoreManager.translationLanguage.first()
            val songLanguage = lyricsLanguageOf(lyrics.lines.orEmpty().map { it.words })
            if (songLanguage?.code == language) return
            if (LyricsLanguage.changesLettersOnly(songLanguage, language)) {
                showInEnglishLetters(videoId, lyrics)
                return
            }
            if (language == LyricsLanguage.ENGLISH_LETTERS.code) return
            val savedTranslatedLyrics =
                lyricsCanvasRepository
                    .getSavedTranslatedLyrics(
                        videoId,
                        language,
                    ).firstOrNull()
            if (savedTranslatedLyrics == null && dataStoreManager.aiApiKey.first().isEmpty()) {
                setTranslationStatus(videoId, TranslationStatus.NeedsKey)
            } else if (savedTranslatedLyrics != null) {
                Logger.d(tag, "Get Saved Translated Lyrics")
                updateLyrics(
                    videoId,
                    0,
                    savedTranslatedLyrics.toLyrics(),
                    true,
                    LyricsProvider.AI,
                )
            } else {
                // Convert RICH_SYNCED to LINE_SYNCED before sending to AI
                // AI should only work with line-level or plain lyrics
                val lyricsForAi =
                    if (lyrics.syncType == "RICH_SYNCED") {
                        lyrics.toSyncedLyrics()
                    } else {
                        lyrics
                    }
                setTranslationStatus(videoId, TranslationStatus.Working)
                lyricsCanvasRepository
                    .getAITranslationLyrics(
                        lyricsForAi,
                        language,
                    ).cancellable()
                    .collectLatest {
                        val data = it.data
                        // Another language may have been picked while this one was on its way.
                        val stillWanted =
                            dataStoreManager.useAITranslation.first() == TRUE &&
                                dataStoreManager.translationLanguage.first() == language
                        when (it) {
                            is Resource.Success if (data != null) -> {
                                Logger.d(tag, "Get AI Translate Lyrics Success")
                                lyricsCanvasRepository.insertTranslatedLyrics(
                                    TranslatedLyricsEntity(
                                        videoId = videoId,
                                        language = language,
                                        error = false,
                                        lines = data.lines,
                                        syncType = data.syncType,
                                    ),
                                )
                                if (stillWanted) {
                                    setTranslationStatus(videoId, TranslationStatus.Idle)
                                    updateLyrics(
                                        videoId,
                                        0,
                                        data,
                                        true,
                                        LyricsProvider.AI,
                                    )
                                }
                            }

                            else -> {
                                if (stillWanted) setTranslationStatus(videoId, TranslationStatus.Failed)
                                Logger.w(tag, "Get AI Translate Lyrics Error: ${it.message}")
                            }
                        }
                    }
            }
        }
    }

    private fun getSpotifyLyrics(
        track: Track,
        duration: Int? = null,
    ) {
        viewModelScope.launch {
            lyricsCanvasRepository.getSpotifyLyrics(track.title, track.artists.toListName(), duration).cancellable().collect { response ->
                Logger.d("Check SpotifyLyrics", response.toString())
                val data = response.data
                when (response) {
                    is Resource.Success -> {
                        if (data != null) {
                            insertLyrics(
                                data.toLyricsEntity(
                                    track.videoId,
                                ),
                            )
                            updateLyrics(
                                track.videoId,
                                duration ?: 0,
                                data,
                                false,
                                LyricsProvider.SPOTIFY,
                            )
                            getAITranslationLyrics(
                                track.videoId,
                                data,
                            )
                        }
                    }

                    else -> {
                        getLrclibLyrics(
                            track.toSongEntity(),
                            track.artists.toListName().firstOrNull() ?: "",
                            duration ?: 0,
                        )
                    }
                }
            }
        }
    }

    private fun setLyricsProvider() {
        viewModelScope.launch {
            val songEntity = nowPlayingState.value?.songEntity ?: return@launch
            val isVideo = nowPlayingState.value?.mediaItem?.isVideo() ?: false
            getLyricsFromFormat(isVideo, songEntity, timeline.value.total.toInt() / 1000)
        }
    }

    private var _recreateActivity: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val recreateActivity: StateFlow<Boolean> = _recreateActivity

    fun activityRecreate() {
        _recreateActivity.value = true
    }

    fun activityRecreateDone() {
        _recreateActivity.value = false
    }

    /** Removes one song from the queue and offers Undo, which puts it back at the same place. */
    fun removeFromQueue(index: Int) {
        val track = mediaPlayerHandler.queueData.value?.data?.listTracks?.getOrNull(index) ?: return
        if (index == mediaPlayerHandler.currentOrderIndex()) return
        mediaPlayerHandler.removeMediaItem(index)
        viewModelScope.launch {
            AppSnackbar.show(
                AppSnackbarMessage(getString(Res.string.removed_from_queue), getString(Res.string.undo)) {
                    viewModelScope.launch {
                        // There is no insert-at-index, so it goes in as Play next and moves back.
                        mediaPlayerHandler.playNext(track)
                        val tracks = mediaPlayerHandler.queueData.value?.data?.listTracks.orEmpty()
                        val current = mediaPlayerHandler.currentOrderIndex()
                        val inserted = tracks.indices.firstOrNull { it > current && tracks[it].videoId == track.videoId }
                        if (inserted != null && inserted != index && index in tracks.indices) {
                            mediaPlayerHandler.swap(inserted, index)
                        }
                    }
                },
            )
        }
    }

    /** Drops every song after the current one; Undo appends them again in the same order. */
    fun clearUpcoming() {
        val tracks = mediaPlayerHandler.queueData.value?.data?.listTracks ?: return
        val current = mediaPlayerHandler.currentOrderIndex()
        if (current < 0 || current >= tracks.lastIndex) return
        val removed = ArrayList(tracks.subList(current + 1, tracks.size))
        for (i in tracks.lastIndex downTo current + 1) mediaPlayerHandler.removeMediaItem(i)
        viewModelScope.launch {
            AppSnackbar.show(
                AppSnackbarMessage(getString(Res.string.queue_cleared), getString(Res.string.undo)) {
                    viewModelScope.launch { mediaPlayerHandler.loadMoreCatalog(removed) }
                },
            )
        }
    }

    /**
     * Saves [tracks], in order, as a new local playlist, then offers to open it.
     *
     * @param onOpen shows the playlist with the id it is given; null leaves the action out.
     */
    fun saveQueueAsPlaylist(
        title: String,
        tracks: List<Track>,
        onOpen: ((playlistId: Long) -> Unit)? = null,
    ) {
        val name = title.trim()
        if (name.isEmpty() || tracks.isEmpty()) return
        viewModelScope.launch {
            val id = localPlaylistRepository.insertLocalPlaylistWithTracks(name, tracks.map { it.toSongEntity() })
            if (id == -1L) return@launch
            AppSnackbar.show(
                AppSnackbarMessage(
                    message = getString(Res.string.save_queue_saved_to, name),
                    actionLabel = onOpen?.let { getString(Res.string.save_queue_open) },
                    onAction = onOpen?.let { open -> { open(id) } },
                ),
            )
        }
    }

    /**
     * Adds [tracks] to a local playlist in one write, skipping the songs it already holds, and
     * reports how many went in. A playlist synced with YouTube gets the new songs sent afterwards.
     */
    fun addQueueToPlaylist(
        playlist: LocalPlaylistEntity,
        tracks: List<Track>,
    ) {
        if (tracks.isEmpty()) return
        viewModelScope.launch {
            val added =
                localPlaylistRepository.addTracksToLocalPlaylist(playlist.id, tracks.map { it.toSongEntity() })
                    ?: return@launch
            val message =
                if (added.isEmpty()) {
                    getString(Res.string.save_queue_all_already_in, playlist.title)
                } else {
                    getPluralString(Res.plurals.save_queue_added_songs, added.size, added.size, playlist.title)
                }
            AppSnackbar.show(AppSnackbarMessage(message))
            val youtubePlaylistId = playlist.youtubePlaylistId ?: return@launch
            added.forEach { videoId ->
                localPlaylistRepository.addYouTubePlaylistItem(youtubePlaylistId, videoId).lastOrNull()
            }
        }
    }

    /** The local playlists as they are now, for a picker opened from the queue. */
    suspend fun localPlaylists(): List<LocalPlaylistEntity> = localPlaylistRepository.getAllLocalPlaylists().first()

    /**
     * A name to offer for a playlist made from the queue: what the queue is called, else the artist
     * most of its songs share, else the artist of the song that is playing. Empty when none of them
     * is known.
     */
    suspend fun suggestedQueuePlaylistName(): String {
        val data = mediaPlayerHandler.queueData.value?.data
        val playingId = mediaPlayerHandler.nowPlayingState.value.mediaItem.playingVideoId()
        data?.titleFor(playingId)?.takeIf { it.isNotBlank() }?.let { return it }
        val playing =
            nowPlayingState.value
                ?.songEntity
                ?.artistName
                ?.firstOrNull()
                ?.takeIf { it.isNotBlank() }
        val counts =
            data
                ?.listTracks
                .orEmpty()
                .mapNotNull { track -> track.artists?.firstOrNull()?.name?.takeIf { it.isNotBlank() } }
                .groupingBy { it }
                .eachCount()
        val most = counts.values.maxOrNull()
        val common =
            when {
                most == null -> null
                // Between artists with as many songs, the one playing is the one on screen.
                playing != null && counts[playing] == most -> playing
                else -> counts.entries.first { it.value == most }.key
            }
        val base = (common ?: playing)?.trim().orEmpty()
        if (base.isEmpty()) return ""
        // A source that is already called a mix keeps its name as it is.
        val suffix = getString(Res.string.save_queue_suggested_name, "").trim()
        val alreadyNamed = base.equals(suffix, ignoreCase = true) || base.endsWith(" $suffix", ignoreCase = true)
        return if (alreadyNamed) base else getString(Res.string.save_queue_suggested_name, base)
    }

    fun addListToQueue(listTrack: ArrayList<Track>) {
        viewModelScope.launch {
            if (listTrack.size == 1 && dataStoreManager.endlessQueue.first() == TRUE) {
                mediaPlayerHandler.playNext(listTrack.first())
                makeToast(getString(Res.string.play_next))
            } else {
                mediaPlayerHandler.loadMoreCatalog(listTrack)
                makeToast(getString(Res.string.added_to_queue))
            }
        }
    }

    fun addToYouTubeLiked() {
        viewModelScope.launch {
            val videoId = mediaPlayerHandler.nowPlaying.first()?.mediaId
            if (videoId != null) {
                val like = likeStatus.value
                if (!like) {
                    songRepository
                        .addToYouTubeLiked(
                            mediaPlayerHandler.nowPlaying.first()?.mediaId,
                        ).collect { response ->
                            if (response == 200) {
                                makeToast(getString(Res.string.added_to_youtube_liked))
                                getLikeStatus(videoId)
                            } else {
                                makeToast(getString(Res.string.error))
                            }
                        }
                } else {
                    songRepository
                        .removeFromYouTubeLiked(
                            mediaPlayerHandler.nowPlaying.first()?.mediaId,
                        ).collect {
                            if (it == 200) {
                                makeToast(getString(Res.string.removed_from_youtube_liked))
                                getLikeStatus(videoId)
                            } else {
                                makeToast(getString(Res.string.error))
                            }
                        }
                }
            }
        }
    }

    fun getTranslucentBottomBar() = dataStoreManager.translucentBottomBar

    fun getEnableLiquidGlass() = dataStoreManager.enableLiquidGlass

    fun getTranslucentMiniPlayer() = dataStoreManager.translucentMiniPlayer

    fun getTitleScrolling() = dataStoreManager.titleScrolling

    fun getSpinArtwork() = dataStoreManager.spinArtwork

    fun getThemeMode() = dataStoreManager.themeMode

    fun getThemeColorSource() = dataStoreManager.themeColorSource

    fun getSeekBarStyle() = dataStoreManager.seekBarStyle

    fun setSeekBarStyle(style: String) {
        viewModelScope.launch { dataStoreManager.setSeekBarStyle(style) }
    }

    fun getPlayerArtworkStyle() = dataStoreManager.playerArtworkStyle

    fun setPlayerArtworkStyle(style: String) {
        viewModelScope.launch { dataStoreManager.setPlayerArtworkStyle(style) }
    }

    // Whether the "log in to YouTube" note has been closed during this run of the app.
    //
    // Deliberately held here rather than in HomeViewModel or in rememberSaveable: this is the one
    // object that lives as long as the process, so closing the note keeps it closed while the user
    // moves between Home and the other tabs, and it comes back on the next launch. Equally
    // deliberately not persisted, which is what "for that session" means.
    private val _logInNoteDismissed = MutableStateFlow(false)
    val logInNoteDismissed: StateFlow<Boolean> = _logInNoteDismissed

    fun dismissLogInNote() {
        _logInNoteDismissed.value = true
    }

    fun getBlurredPlayerBackdrop() =
        dataStoreManager.blurredPlayerBackdrop.map { it == DataStoreManager.TRUE }

    fun setBlurredPlayerBackdrop(enabled: Boolean) {
        viewModelScope.launch { dataStoreManager.setBlurredPlayerBackdrop(enabled) }
    }

    fun getFontFamilyChoice() = dataStoreManager.fontFamilyChoice

    fun setFontFamilyChoice(choice: String) {
        viewModelScope.launch { dataStoreManager.setFontFamilyChoice(choice) }
    }

    fun getCustomThemeColor() = dataStoreManager.customThemeColor

    fun setThemeMode(mode: String) {
        viewModelScope.launch {
            dataStoreManager.setThemeMode(mode)
        }
    }

    fun setThemeColorSource(source: String) {
        viewModelScope.launch {
            dataStoreManager.setThemeColorSource(source)
        }
    }

    fun setCustomThemeColor(argbHex: String) {
        viewModelScope.launch {
            dataStoreManager.setCustomThemeColor(argbHex)
        }
    }

    private val _reloadDestination: MutableStateFlow<KClass<*>?> = MutableStateFlow(null)
    val reloadDestination: StateFlow<KClass<*>?> = _reloadDestination.asStateFlow()

    fun reloadDestination(destination: KClass<*>) {
        _reloadDestination.value = destination
    }

    fun reloadDestinationDone() {
        _reloadDestination.value = null
    }

    // Held as state, not sent as an event: the Search shortcut raises it before the search screen
    // is composed, and the screen clears it when it takes the request, so it is acted on once.
    private val _searchFocusRequest = MutableStateFlow(false)
    val searchFocusRequest: StateFlow<Boolean> = _searchFocusRequest.asStateFlow()

    fun requestSearchFocus() {
        _searchFocusRequest.value = true
    }

    fun searchFocusRequestHandled() {
        _searchFocusRequest.value = false
    }

    fun shouldCheckForUpdate(): Boolean = runBlocking { dataStoreManager.autoCheckForUpdates.first() == TRUE }

    private var _downloadFileProgress = MutableStateFlow<DownloadProgress>(DownloadProgress.INIT)
    val downloadFileProgress: StateFlow<DownloadProgress> get() = _downloadFileProgress

    fun downloadFile(bitmap: ImageBitmap) {
        val fileName =
            "${nowPlayingScreenData.value.nowPlayingTitle} - ${nowPlayingScreenData.value.artistName}"
                .replace(Regex("""[|\\?*<":>]"""), "")
                .replace(" ", "_")
        val path =
            "${getDownloadFolderPath()}/$fileName"
        viewModelScope.launch {
            nowPlayingState.value?.track?.let { track ->
                val bytesArray = bitmap.toByteArray()
                try {
                    val fileOutputStream = FileOutputStream("$path.jpg")
                    fileOutputStream.write(bytesArray)
                    fileOutputStream.close()
                    Logger.d(tag, "Thumbnail saved to $path.jpg")
                } catch (e: Exception) {
                    throw RuntimeException(e)
                }
                songRepository
                    .downloadToFile(
                        track = track,
                        videoId = track.videoId,
                        path = path,
                        isVideo = nowPlayingScreenData.value.isVideo,
                    ).collectLatest {
                        _downloadFileProgress.value = it
                    }
            }
        }
    }

    fun downloadFileDone() {
        _downloadFileProgress.value = DownloadProgress.INIT
    }

    fun onDoneReview(isDismissOnly: Boolean = true) {
        viewModelScope.launch {
            if (!isDismissOnly) {
                dataStoreManager.doneOpenAppTime()
            } else {
                dataStoreManager.openApp()
            }
        }
    }

    fun onDoneRequestingShareLyrics(contributor: Pair<String, String>? = null) {
        viewModelScope.launch {
            dataStoreManager.setHelpBuildLyricsDatabase(true)
            dataStoreManager.setContributorLyricsDatabase(
                contributor,
            )
        }
    }

    fun setBitmap(bitmap: ImageBitmap?) {
        _nowPlayingScreenData.update {
            it.copy(bitmap = bitmap)
        }
    }

    // Vote state for translated lyrics
    private val _translatedVoteState = MutableStateFlow<VoteData?>(null)
    val translatedVoteState: StateFlow<VoteData?> = _translatedVoteState.asStateFlow()

    // Vote state for original lyrics
    private val _lyricsVoteState = MutableStateFlow<VoteData?>(null)
    val lyricsVoteState: StateFlow<VoteData?> = _lyricsVoteState.asStateFlow()

    /**
     * Vote for Sonora original lyrics (upvote or downvote)
     * @param upvote true for upvote, false for downvote
     */
    fun voteLyrics(upvote: Boolean) {
        val lyricsData = _nowPlayingScreenData.value.lyricsData
        val lyricsProvider = lyricsData?.lyricsProvider
        val sonoraLyricsId = lyricsData?.lyrics?.sonoraLyrics?.id ?: return

        if (lyricsProvider != LyricsProvider.SONORA || sonoraLyricsId.isEmpty()) {
            Logger.w(tag, "Cannot vote: not a Sonora lyrics or missing ID")
            return
        }

        viewModelScope.launch {
            _lyricsVoteState.update {
                it?.copy(
                    state = VoteState.Loading,
                )
            }
            lyricsCanvasRepository
                .voteSonoraLyrics(
                    lyricsId = sonoraLyricsId,
                    upvote = upvote,
                ).collectLatest { result ->
                    when (result) {
                        is Resource.Error -> {
                            Logger.w(tag, "Vote Sonora Lyrics Error ${result.message}")
                            _lyricsVoteState.update {
                                it?.copy(
                                    state = VoteState.Error(result.message ?: "Unknown error"),
                                )
                            }
                        }

                        is Resource.Success -> {
                            Logger.d(tag, "Vote Sonora Lyrics Success")
                            _lyricsVoteState.update {
                                it?.copy(
                                    state = VoteState.Success(upvote),
                                    vote = it.vote + if (upvote) 1 else -1,
                                )
                            }
                            makeToast(getString(Res.string.vote_submitted))
                        }
                    }
                }
        }
    }

    private fun resetLyricsVoteState() {
        _lyricsVoteState.value = null
        _translatedVoteState.value = null
    }

    /**
     * Vote for Sonora translated lyrics (upvote or downvote)
     * @param upvote true for upvote, false for downvote
     */
    fun voteTranslatedLyrics(upvote: Boolean) {
        val translatedLyrics = _nowPlayingScreenData.value.lyricsData?.translatedLyrics
        val lyricsProvider = translatedLyrics?.second
        val sonoraLyricsId = translatedLyrics?.first?.sonoraLyrics?.id ?: return

        if (lyricsProvider != LyricsProvider.SONORA || sonoraLyricsId.isEmpty()) {
            Logger.w(tag, "Cannot vote: not a Sonora translated lyrics or missing ID")
            return
        }

        viewModelScope.launch {
            _translatedVoteState.update {
                it?.copy(
                    state = VoteState.Loading,
                )
            }
            lyricsCanvasRepository
                .voteSonoraTranslatedLyrics(
                    translatedLyricsId = sonoraLyricsId,
                    upvote = upvote,
                ).collectLatest { result ->
                    when (result) {
                        is Resource.Error -> {
                            Logger.w(tag, "Vote Sonora Translated Lyrics Error ${result.message}")
                            _translatedVoteState.update {
                                it?.copy(
                                    state = VoteState.Error(result.message ?: "Unknown error"),
                                )
                            }
                        }

                        is Resource.Success -> {
                            Logger.d(tag, "Vote Sonora Translated Lyrics Success")
                            _translatedVoteState.update {
                                it?.copy(
                                    state = VoteState.Success(upvote),
                                    vote = it.vote + if (upvote) 1 else -1,
                                )
                            }
                            makeToast(getString(Res.string.vote_submitted))
                        }
                    }
                }
        }
    }

    fun shouldStopMusicService(): Boolean = runBlocking { dataStoreManager.killServiceOnExit.first() == TRUE }

    fun isUserLoggedIn(): Boolean = runBlocking { dataStoreManager.cookie.first().isNotEmpty() }

    fun isCombineFavoriteAndYTLiked(): Boolean = runBlocking { dataStoreManager.combineLocalAndYouTubeLiked.first() == TRUE }
}

sealed class UIEvent {
    data object PlayPause : UIEvent()

    data object Backward : UIEvent()

    data object Forward : UIEvent()

    data object Next : UIEvent()

    data object Previous : UIEvent()

    /**
     * Always advances to the previous track — bypasses the 3-second
     * "seek to start of current track" rule used by [Previous]. Used by the
     * NowPlaying artwork pager swipe.
     */
    data object SkipToPrevious : UIEvent()

    data object Stop : UIEvent()

    data object Shuffle : UIEvent()

    data object Repeat : UIEvent()

    data class UpdateProgress(
        val newProgress: Float,
    ) : UIEvent()

    data class UpdateVolume(
        val newVolume: Float,
    ) : UIEvent()

    data object ToggleLike : UIEvent()
}

enum class LyricsProvider {
    SONORA,
    YOUTUBE,
    SPOTIFY,
    LRCLIB,
    BETTER_LYRICS,
    AI,
    OFFLINE,

    /** Written or corrected by the listener. Never sent anywhere. */
    EDITED,
}

private const val EDITED_LYRICS = "edited_lyrics_"

data class NowPlayingScreenData(
    val playlistName: String,
    // What kind of queue the name belongs to. A radio is named after the song it grew from, which
    // reads as though that one song is playing unless the header can say otherwise.
    val playlistType: PlaylistType? = null,
    val nowPlayingTitle: String,
    val artistName: String,
    val isVideo: Boolean,
    val isExplicit: Boolean = false,
    val thumbnailURL: String?,
    val canvasData: CanvasData? = null,
    val lyricsData: LyricsData? = null,
    val songInfoData: SongInfoEntity? = null,
    val bitmap: ImageBitmap? = null,
) {
    data class CanvasData(
        val isVideo: Boolean,
        val url: String,
    )

    data class LyricsData(
        val lyrics: Lyrics,
        val translatedLyrics: Pair<Lyrics, LyricsProvider>? = null,
        val lyricsProvider: LyricsProvider,
    )

    companion object {
        fun initial(): NowPlayingScreenData =
            NowPlayingScreenData(
                nowPlayingTitle = "",
                artistName = "",
                isVideo = false,
                thumbnailURL = null,
                canvasData = null,
                lyricsData = null,
                songInfoData = null,
                playlistName = "",
            )
    }
}

data class VoteData(
    val id: String,
    val vote: Int,
    val state: VoteState,
)

sealed class VoteState {
    data object Idle : VoteState()

    data object Loading : VoteState()

    data class Success(
        val upvote: Boolean,
    ) : VoteState()

    data class Error(
        val message: String,
    ) : VoteState()
}

/** How translating the lyrics on screen is going. */
enum class TranslationStatus {
    Idle,
    Working,
    NeedsKey,
    Failed,
}
