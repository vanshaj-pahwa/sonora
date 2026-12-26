package app.vanshajpahwa.media3.service.download

import android.content.Context
import android.os.StatFs
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.offline.Download
import androidx.media3.exoplayer.offline.DownloadManager
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.mediaservice.handler.DownloadHandler
import app.vanshajpahwa.domain.mediaservice.handler.FlightHandler
import app.vanshajpahwa.domain.mediaservice.handler.FlightList
import app.vanshajpahwa.domain.mediaservice.handler.FlightPhase
import app.vanshajpahwa.domain.mediaservice.handler.FlightSong
import app.vanshajpahwa.domain.mediaservice.handler.FlightStatus
import app.vanshajpahwa.domain.mediaservice.handler.FlightTrip
import app.vanshajpahwa.domain.mediaservice.handler.NetworkKind
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.media3.utils.NetworkWatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Prepares a flight. The songs and lists are stored here; what is saved and what failed is read
 * from the download index, which is on the phone too, so both survive the app and a restart.
 */
@UnstableApi
internal class FlightHandlerImpl(
    private val context: Context,
    private val downloads: DownloadUtils,
    private val extras: SongExtras,
    private val settings: DataStoreManager,
    private val network: NetworkWatcher,
) : FlightHandler {
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private val main = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val manager = downloads.downloadManager
    private val file = File(context.filesDir, "flight.json")
    private val json = Json { ignoreUnknownKeys = true }

    private val trip = MutableStateFlow(read())
    private val full = MutableStateFlow(false)
    private val tick = MutableStateFlow(0)

    private val _status = MutableStateFlow<FlightStatus?>(null)
    override val status: StateFlow<FlightStatus?> = _status

    init {
        scope.launch {
            combine(
                trip,
                downloads.downloads,
                combine(network.kind, settings.downloadWifiOnly, ::Pair),
                full,
                combine(extras.pending, tick, ::Pair),
            ) { trip, states, (kind, wifiOnly), full, (extras, _) ->
                trip?.let { statusOf(it, states, kind, wifiOnly, full, extras) }
            }.distinctUntilChanged().collect { _status.value = it }
        }
        scope.launch(Dispatchers.IO) { trip.drop(1).collect(::write) }
        scope.launch {
            combine(trip.map { it?.useMobileData == true }.distinctUntilChanged(), settings.downloadWifiOnly, network.kind, ::Triple)
                .collect { withContext(Dispatchers.Main) { applyRules() } }
        }
        scope.launch {
            _status.map { it?.running == true }.distinctUntilChanged().collectLatest { running ->
                while (running) {
                    checkSpace()
                    tick.update { it + 1 }
                    delay(TICK_MS)
                }
                if (full.value) resumeAfterFull()
            }
        }
        FlightNotification(context, status, scope)
        manager.addListener(
            object : DownloadManager.Listener {
                // A song removed from the phone while the flight is being prepared leaves the flight.
                override fun onDownloadRemoved(
                    downloadManager: DownloadManager,
                    download: Download,
                ) {
                    val current = trip.value ?: return
                    if (current.songs.none { it.videoId == download.request.id }) return
                    trip.value = current.copy(songs = current.songs.filter { it.videoId != download.request.id }).takeIf { it.songs.isNotEmpty() }
                }
            },
        )
        if (trip.value != null) main.launch { addMissing() }
    }

    private fun statusOf(
        trip: FlightTrip,
        states: Map<String, Pair<DownloadHandler.Download?, DownloadHandler.Download?>>,
        kind: NetworkKind,
        wifiOnly: Boolean,
        full: Boolean,
        extras: Set<String>,
    ): FlightStatus {
        val byState = trip.songs.groupBy { states[it.videoId]?.first?.state }
        val done = byState[Download.STATE_COMPLETED].orEmpty()
        val failed = byState[Download.STATE_FAILED].orEmpty()
        val active = byState[Download.STATE_DOWNLOADING].orEmpty()
        val waiting = trip.songs.size - done.size - failed.size
        val finishing = done.firstOrNull { it.videoId in extras }
        val phase =
            when {
                waiting == 0 && finishing != null && kind != NetworkKind.None -> FlightPhase.Downloading
                waiting == 0 && failed.isEmpty() -> FlightPhase.Ready
                waiting == 0 -> FlightPhase.SomeFailed
                full -> FlightPhase.PhoneFull
                kind == NetworkKind.None -> FlightPhase.WaitingForConnection
                kind == NetworkKind.Metered && wifiOnly && !trip.useMobileData -> FlightPhase.WaitingForWifi
                else -> FlightPhase.Downloading
            }
        val loaded = manager.currentDownloads.associate { it.request.id to it.bytesDownloaded }
        val bytesLeft =
            trip.songs.sumOf { song ->
                val state = states[song.videoId]?.first?.state
                if (state == Download.STATE_COMPLETED || state == Download.STATE_FAILED) {
                    0L
                } else {
                    (song.bytes - (loaded[song.videoId] ?: 0L)).coerceAtLeast(0L)
                }
            }
        return FlightStatus(trip, phase, done.size, failed, active.firstOrNull() ?: finishing, bytesLeft)
    }

    override suspend fun start(
        lists: List<FlightList>,
        songs: List<FlightSong>,
        useMobileData: Boolean,
    ) {
        val wanted = songs.distinctBy { it.videoId }
        if (wanted.isEmpty()) return
        withContext(Dispatchers.Main) {
            trip.value = FlightTrip(lists, wanted, useMobileData)
            applyRules()
            addMissing(retry = true)
        }
    }

    /** With [retry] a song that failed before gets another try. */
    private suspend fun addMissing(retry: Boolean = false) {
        val songs = trip.value?.songs ?: return
        val missing =
            withContext(Dispatchers.IO) {
                songs.filter { song ->
                    val state = manager.downloadIndex.getDownload(song.videoId)?.state
                    state == null || (retry && state == Download.STATE_FAILED)
                }
            }
        missing.forEach { manager.addDownload(downloads.audioRequest(it.videoId, it.title)) }
        downloads.startService()
        downloads.scheduleWork(replace = true)
    }

    override fun stop() {
        main.launch {
            val current = trip.value ?: return@launch
            trip.value = null
            val states = downloads.downloads.value
            current.songs
                .filter { states[it.videoId]?.first?.state != Download.STATE_COMPLETED }
                .forEach { manager.removeDownload(it.videoId) }
            applyRules()
        }
    }

    override fun useMobileData() {
        main.launch {
            trip.update { it?.copy(useMobileData = true) }
            applyRules()
            downloads.startService()
        }
    }

    override fun retryFailed() {
        main.launch {
            status.value?.failed.orEmpty().forEach { manager.addDownload(downloads.audioRequest(it.videoId, it.title)) }
            downloads.startService()
            downloads.scheduleWork(replace = true)
        }
    }

    override fun skipFailed() {
        main.launch {
            val failed = status.value?.failed.orEmpty().map { it.videoId }.toSet()
            trip.update { current -> current?.copy(songs = current.songs.filter { it.videoId !in failed })?.takeIf { it.songs.isNotEmpty() } }
            failed.forEach(manager::removeDownload)
        }
    }

    override fun finish() {
        trip.value = null
    }

    override fun freeBytes(): Long = runCatching { StatFs(context.filesDir.path).availableBytes }.getOrDefault(0L)

    /**
     * Mobile data may be allowed for this flight only, so with Wi-Fi only set, everything else that
     * is waiting is held back while the flight uses it.
     */
    private suspend fun applyRules() {
        val wifiOnly = settings.downloadWifiOnly.first()
        val current = trip.value
        val exception = wifiOnly && current?.useMobileData == true
        downloads.allowNetwork(wifiOnly = wifiOnly && !exception)
        downloads.holdOthers(
            flight = current?.songs?.map { it.videoId }?.toSet().orEmpty(),
            hold = exception && network.kind.value == NetworkKind.Metered,
        )
    }

    private suspend fun checkSpace() {
        val free = freeBytes()
        if (!full.value && free < FULL_BELOW) {
            full.value = true
            withContext(Dispatchers.Main) { manager.pauseDownloads() }
        } else if (full.value && free > ROOM_ABOVE) {
            resumeAfterFull()
        }
    }

    private suspend fun resumeAfterFull() {
        full.value = false
        withContext(Dispatchers.Main) {
            manager.resumeDownloads()
            downloads.startService()
        }
    }

    private fun read(): FlightTrip? =
        runCatching { if (file.exists()) json.decodeFromString(FlightTrip.serializer(), file.readText()) else null }
            .onFailure { Logger.w("Flight", "stored flight unreadable: ${it.message}") }
            .getOrNull()

    private fun write(trip: FlightTrip?) {
        if (trip == null) {
            file.delete()
            return
        }
        val part = File(file.path + ".part")
        part.writeText(json.encodeToString(FlightTrip.serializer(), trip))
        part.renameTo(file)
    }

    private companion object {
        const val TICK_MS = 2_000L
        const val FULL_BELOW = 150L * 1024 * 1024
        const val ROOM_ABOVE = 200L * 1024 * 1024
    }
}
