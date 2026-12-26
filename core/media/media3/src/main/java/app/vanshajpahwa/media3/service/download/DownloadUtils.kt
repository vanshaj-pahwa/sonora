package app.vanshajpahwa.media3.service.download

import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import app.vanshajpahwa.media3.utils.NetworkWatcher
import app.vanshajpahwa.domain.mediaservice.handler.NetworkKind
import androidx.media3.exoplayer.scheduler.Requirements
import android.content.Context
import androidx.core.net.toUri
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.DatabaseProvider
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadManager
import androidx.media3.exoplayer.offline.DownloadNotificationHelper
import androidx.media3.exoplayer.offline.DownloadRequest
import androidx.media3.exoplayer.offline.DownloadService
import coil3.ImageLoader
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import app.vanshajpahwa.common.MERGING_DATA_TYPE
import app.vanshajpahwa.domain.data.entities.DownloadState
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.mediaservice.handler.DownloadHandler
import app.vanshajpahwa.domain.repository.SongRepository
import app.vanshajpahwa.domain.repository.StreamRepository
import app.vanshajpahwa.logger.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.Executor

@UnstableApi
internal class DownloadUtils(
    private val context: Context,
    private val playerCache: SimpleCache,
    private val downloadCache: SimpleCache,
    private val dataStoreManager: DataStoreManager,
    private val streamRepository: StreamRepository,
    private val songRepository: SongRepository,
    private val network: NetworkWatcher,
    private val extras: SongExtras,
    databaseProvider: DatabaseProvider,
) : DownloadHandler {
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val mainScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private val dataSourceFactory =
        downloadStreamResolverFactory(playerCache, downloadCache, streamRepository, dataStoreManager)
    val downloadNotificationHelper =
        DownloadNotificationHelper(
            context,
            MusicDownloadService.Companion.CHANNEL_ID,
        )
    val downloadManager: DownloadManager =
        DownloadManager(
            context,
            databaseProvider,
            downloadCache,
            dataSourceFactory,
            Executor(Runnable::run),
        ).apply {
            maxParallelDownloads = 4
            minRetryCount = 3
            // Until the setting has been read, the stricter rule holds.
            requirements = Requirements(Requirements.NETWORK_UNMETERED)
            addListener(
                MusicDownloadService.TerminalStateNotificationHelper(
                    context = context,
                    notificationHelper = downloadNotificationHelper,
                    nextNotificationId = MusicDownloadService.NOTIFICATION_ID + 1,
                    isPartOfFlight = { it in flightIds },
                ),
            )
        }

    /** Songs that belong to the flight being prepared. They share one notification. */
    @Volatile
    private var flightIds: Set<String> = emptySet()

    /** Set while only the flight may use mobile data. */
    @Volatile
    private var holdingOthers = false

    private val _waitsForWifi = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override val waitsForWifi: SharedFlow<Unit> = _waitsForWifi

    private var _downloads = MutableStateFlow<Map<String, Pair<DownloadHandler.Download?, DownloadHandler.Download?>>>(emptyMap())

    // Audio / Video
    override val downloads: StateFlow<Map<String, Pair<DownloadHandler.Download?, DownloadHandler.Download?>>>
        get() = _downloads
    private val _downloadTask = MutableStateFlow<Map<String, Int>>(emptyMap())
    override val downloadTask: StateFlow<Map<String, Int>> get() = _downloadTask

    /**
     * Use thumbnail to check video or audio
     */
    override suspend fun downloadTrack(
        videoId: String,
        title: String,
        thumbnail: String,
        audioOnly: Boolean,
    ) {
        val isVideo = !audioOnly && isVideoCover(thumbnail)
        val stopReason = if (holdingOthers) STOP_HELD else Download.STOP_REASON_NONE
        DownloadService.sendAddDownload(
            context,
            MusicDownloadService::class.java,
            audioRequest(videoId, title),
            stopReason,
            false,
        )
        if (isVideo) {
            val id = MERGING_DATA_TYPE.VIDEO + videoId
            val downloadRequestVideo =
                DownloadRequest
                    .Builder(id, id.toUri())
                    .setData("Video $title".toByteArray())
                    .setCustomCacheKey(id)
                    .build()
            DownloadService.sendAddDownload(
                context,
                MusicDownloadService::class.java,
                downloadRequestVideo,
                stopReason,
                false,
            )
        }
        if (network.kind.value == NetworkKind.Metered && dataStoreManager.downloadWifiOnly.first()) _waitsForWifi.tryEmit(Unit)
        scheduleWork(replace = false)
    }

    /** A music video has a wide cover, a song a square one. */
    private suspend fun isVideoCover(thumbnail: String): Boolean {
        val request =
            ImageRequest
                .Builder(context)
                .data(thumbnail)
                .diskCachePolicy(CachePolicy.ENABLED)
                .build()
        val image = ImageLoader(context).execute(request).image ?: return false
        return image.height != image.width
    }

    fun audioRequest(
        videoId: String,
        title: String,
    ): DownloadRequest =
        DownloadRequest
            .Builder(videoId, videoId.toUri())
            .setData(title.toByteArray())
            .setCustomCacheKey(videoId)
            .build()

    /** Keeps the process alive while downloads run. Android refuses it in the background. */
    fun startService() {
        runCatching { DownloadService.start(context, MusicDownloadService::class.java) }
            .onFailure { Logger.w("Download", "service not started: ${it.message}") }
    }

    fun scheduleWork(replace: Boolean) {
        val wifiOnly = downloadManager.requirements.isUnmeteredNetworkRequired
        runCatching { DownloadWorker.schedule(context, wifiOnly, replace) }
            .onFailure { Logger.w("Download", "work not scheduled: ${it.message}") }
    }

    fun allowNetwork(wifiOnly: Boolean) {
        val wanted = Requirements(if (wifiOnly) Requirements.NETWORK_UNMETERED else Requirements.NETWORK)
        if (downloadManager.requirements == wanted) return
        downloadManager.requirements = wanted
        if (hasWork()) scheduleWork(replace = true)
    }

    fun holdOthers(
        flight: Set<String>,
        hold: Boolean,
    ) {
        flightIds = flight
        holdingOthers = hold
        downloadManager.currentDownloads.forEach { download ->
            val held = hold && download.request.id !in flight
            if (held && download.stopReason == Download.STOP_REASON_NONE) {
                downloadManager.setStopReason(download.request.id, STOP_HELD)
            } else if (!held && download.stopReason == STOP_HELD) {
                downloadManager.setStopReason(download.request.id, Download.STOP_REASON_NONE)
            }
        }
    }

    fun resumeDownloads() = downloadManager.resumeDownloads()

    fun hasWork(): Boolean =
        !downloadManager.isInitialized ||
            extras.pending.value.isNotEmpty() ||
            downloadManager.currentDownloads.any { it.stopReason == Download.STOP_REASON_NONE }

    /** Whether any download is still on its way, for keeping the process when the app is closed. */
    fun isBusy(): Boolean = downloadManager.isInitialized && !downloadManager.isWaitingForRequirements && hasWork()

    /**
     * Runs for every finished download whenever any download changes. A state that is already
     * stored is not written again, because the write also sets the date it was downloaded.
     *
     * A search suggestion carries no length, so a song downloaded from one is stored with zero.
     * The stream it was downloaded from does report it, and is already saved here.
     */
    private suspend fun markDownloaded(videoId: String) {
        val song = songRepository.getSongById(videoId).firstOrNull()
        if (song?.downloadState != DownloadState.STATE_DOWNLOADED) {
            songRepository.updateDownloadState(videoId, DownloadState.STATE_DOWNLOADED)
        }
        if (song == null || song.durationSeconds > 0) return
        val seconds = streamRepository.getNewFormat(videoId).firstOrNull()?.lengthSeconds ?: return
        if (seconds > 0) songRepository.updateDurationSeconds(seconds, videoId)
    }

    override fun removeDownload(videoId: String) {
        DownloadService.sendRemoveDownload(
            context,
            MusicDownloadService::class.java,
            videoId,
            false,
        )
        val id = MERGING_DATA_TYPE.VIDEO + videoId
        DownloadService.sendRemoveDownload(
            context,
            MusicDownloadService::class.java,
            id,
            false,
        )
    }

    override fun removeAllDownloads() {
        _downloads.value = emptyMap()
        _downloadTask.value = emptyMap()
        downloadManager.removeAllDownloads()
    }

    init {
        coroutineScope.launch {
            var known = emptyMap<String, Pair<DownloadHandler.Download?, DownloadHandler.Download?>>()
            downloads.collect { download ->
                val changed = download.filter { known[it.key] != it.value }
                val removed = known.keys - download.keys
                known = download
                removed.forEach { videoId ->
                    _downloadTask.update { it - videoId }
                    songRepository.updateDownloadState(videoId, DownloadState.STATE_NOT_DOWNLOADED)
                }
                changed.forEach {
                    val videoId = it.key
                    val audio = it.value.first?.state
                    val video = it.value.second?.state
                    val combineState =
                        when (audio to video) {
                            Download.STATE_COMPLETED to Download.STATE_COMPLETED -> DownloadState.STATE_DOWNLOADED
                            Download.STATE_FAILED to Download.STATE_FAILED -> DownloadState.STATE_NOT_DOWNLOADED
                            Download.STATE_QUEUED to Download.STATE_QUEUED -> DownloadState.STATE_PREPARING
                            Download.STATE_COMPLETED to null -> DownloadState.STATE_DOWNLOADED
                            Download.STATE_FAILED to null -> DownloadState.STATE_NOT_DOWNLOADED
                            Download.STATE_QUEUED to null -> DownloadState.STATE_PREPARING
                            null to Download.STATE_COMPLETED -> DownloadState.STATE_DOWNLOADING
                            null to Download.STATE_QUEUED -> DownloadState.STATE_PREPARING
                            null to Download.STATE_FAILED -> DownloadState.STATE_NOT_DOWNLOADED
                            Download.STATE_STOPPED to null -> DownloadState.STATE_PREPARING
                            Download.STATE_STOPPED to Download.STATE_STOPPED -> DownloadState.STATE_PREPARING
                            Download.STATE_REMOVING to null -> DownloadState.STATE_NOT_DOWNLOADED
                            Download.STATE_REMOVING to Download.STATE_REMOVING -> DownloadState.STATE_NOT_DOWNLOADED
                            else -> DownloadState.STATE_DOWNLOADING
                        }
                    _downloadTask.update {
                        it.toMutableMap().apply {
                            set(videoId, combineState)
                        }
                    }
                    when (combineState) {
                        DownloadState.STATE_DOWNLOADED -> {
                            markDownloaded(videoId)
                        }
                        DownloadState.STATE_DOWNLOADING -> {
                            songRepository.updateDownloadState(videoId, DownloadState.STATE_DOWNLOADING)
                        }
                        DownloadState.STATE_NOT_DOWNLOADED -> {
                            songRepository.updateDownloadState(videoId, DownloadState.STATE_NOT_DOWNLOADED)
                        }
                        DownloadState.STATE_PREPARING -> {
                            songRepository.updateDownloadState(videoId, DownloadState.STATE_PREPARING)
                        }
                    }
                }
            }
        }

        // Pair Audio and Video
        val result = mutableMapOf<String, Pair<DownloadHandler.Download?, DownloadHandler.Download?>>()
        val cursor = downloadManager.downloadIndex.getDownloads()
        var unfinished = false
        while (cursor.moveToNext()) {
            val id = cursor.download.request.id
            if (!cursor.download.isTerminalState) unfinished = true
            val isVideo = id.contains(MERGING_DATA_TYPE.VIDEO)
            val songId =
                if (id.contains(MERGING_DATA_TYPE.VIDEO)) {
                    id.removePrefix(MERGING_DATA_TYPE.VIDEO)
                } else {
                    id
                }
            result[songId] =
                if (isVideo) {
                    result[songId]?.copy(second = DownloadHandler.Download(cursor.download.state))
                        ?: Pair(null, DownloadHandler.Download(cursor.download.state))
                } else {
                    result[songId]?.copy(first = DownloadHandler.Download(cursor.download.state))
                        ?: Pair(DownloadHandler.Download(cursor.download.state), null)
                }
        }
        cursor.close()
        _downloads.value = result
        // Downloads start paused in a new process and nothing else asks for them.
        if (unfinished) {
            mainScope.launch {
                downloadManager.resumeDownloads()
                startService()
                scheduleWork(replace = false)
            }
        }
        coroutineScope.launch { extras.fillIn() }
        downloadManager.addListener(
            object : DownloadManager.Listener {
                override fun onDownloadChanged(
                    downloadManager: DownloadManager,
                    download: Download,
                    finalException: Exception?,
                ) {
                    download.request.id.let { id ->
                        var isVideo = false
                        val songId =
                            if (id.contains(MERGING_DATA_TYPE.VIDEO)) {
                                isVideo = true
                                id.removePrefix(MERGING_DATA_TYPE.VIDEO)
                            } else {
                                id
                            }
                        _downloads.update { map ->
                            map.toMutableMap().apply {
                                val current = map.getOrDefault(songId, null)
                                if (isVideo) {
                                    set(
                                        songId,
                                        current?.copy(second = DownloadHandler.Download(download.state))
                                            ?: Pair(null, DownloadHandler.Download(download.state)),
                                    )
                                } else {
                                    set(
                                        songId,
                                        current?.copy(first = DownloadHandler.Download(download.state))
                                            ?: Pair(DownloadHandler.Download(download.state), null),
                                    )
                                }
                            }
                        }
                        when (download.state) {
                            Download.STATE_COMPLETED -> {
                                playerCache.removeResource(id)
                                if (!isVideo) extras.save(songId)
                            }
                            else -> {
                            }
                        }
                    }
                }

                override fun onDownloadRemoved(
                    downloadManager: DownloadManager,
                    download: Download,
                ) {
                    val id = download.request.id
                    val songId = id.removePrefix(MERGING_DATA_TYPE.VIDEO)
                    _downloads.update { map ->
                        val current = map[songId] ?: return@update map
                        val left = if (id == songId) current.copy(first = null) else current.copy(second = null)
                        if (left.first == null && left.second == null) map - songId else map + (songId to left)
                    }
                    coverCleanup?.cancel()
                    coverCleanup =
                        coroutineScope.launch {
                            delay(CLEANUP_DELAY_MS)
                            extras.deleteUnusedCovers()
                        }
                }
            },
        )
    }

    private var coverCleanup: Job? = null

    private companion object {
        const val STOP_HELD = 1
        const val CLEANUP_DELAY_MS = 3_000L
    }
}
