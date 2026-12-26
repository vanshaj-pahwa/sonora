package app.vanshajpahwa.sonora.ui.widget

import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.PowerManager
import android.os.SystemClock
import androidx.core.content.ContextCompat
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.updateAll
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.mediaservice.handler.MediaPlayerHandler
import app.vanshajpahwa.logger.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import java.util.concurrent.atomic.AtomicBoolean

private const val SETTLE_MS = 300L
private const val PLAYING_POLL_MS = 1_000L
private const val PAUSED_POLL_MS = 3_000L

/**
 * Redraws the placed widgets when what they show changes.
 *
 * A Glance composition lives for under a minute after the last interaction. Once it is gone
 * nothing observes the player, and a widget would stay on the old song until it is touched. This
 * is one collector for the whole process, outside any composition, so a redraw cannot start
 * another collector.
 *
 * Playback moves without any event to react to, so while the screen is on [followPlayback] reads
 * the position and redraws when a widget would show it differently: about once per waveform bar.
 */
internal object WidgetUpdater : KoinComponent {
    private val started = AtomicBoolean(false)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val _playhead = MutableStateFlow(Playhead())
    val playhead: StateFlow<Playhead> = _playhead.asStateFlow()

    fun start(context: Context) {
        if (!started.compareAndSet(false, true)) return
        val appContext = context.applicationContext
        scope.launch {
            val handler = get<MediaPlayerHandler>()
            val dataStoreManager = get<DataStoreManager>()
            combine(
                handler.nowPlaying.map { it?.mediaId },
                // Only the fields a widget draws. The whole state also carries the volume, which
                // changes far more often than anything on a widget.
                handler.controlState.map {
                    listOf(it.isPlaying, it.isLiked, it.isShuffle, it.isNextAvailable, it.isPreviousAvailable)
                },
                handler.queueData.map { it?.data?.listTracks },
                dataStoreManager.enableLiquidGlass,
                dataStoreManager.seekBarStyle,
            ) { track, control, queue, glass, seekBar -> listOf(track, control, queue, glass, seekBar) }
                .distinctUntilChanged()
                // A track change arrives as several emissions in a row. Conflating them while
                // the collector waits turns that into one redraw, or two at most.
                .conflate()
                .collect {
                    delay(SETTLE_MS)
                    refreshPlayhead()
                    redraw(appContext, MainAppWidget(), CardAppWidget(), PanelAppWidget())
                }
        }
        scope.launch { followPlayback(appContext) }
    }

    /** Reads the position now, for a composition that is about to draw it. */
    suspend fun refreshPlayhead() {
        val now = readPlayhead()
        if (now.outdates(_playhead.value)) _playhead.value = now
    }

    private suspend fun followPlayback(context: Context) {
        val playing = get<MediaPlayerHandler>().controlState.map { it.isPlaying }.distinctUntilChanged()
        combine(context.screenOn(), playing) { screenOn, isPlaying -> screenOn to isPlaying }
            .collectLatest { (screenOn, isPlaying) ->
                // Kept apart from the shared position, which a running composition may refresh first.
                var redrawn = Playhead()
                while (screenOn) {
                    val now = readPlayhead()
                    if (now.outdates(redrawn)) {
                        redrawn = now
                        _playhead.value = now
                        if (context.hasPlacedWidget(AppWidgetReceiver::class.java)) redraw(context, MainAppWidget())
                        if (context.hasPlacedWidget(CardWidgetReceiver::class.java)) redraw(context, CardAppWidget())
                        if (context.hasPlacedWidget(PanelWidgetReceiver::class.java)) redraw(context, PanelAppWidget())
                    }
                    delay(if (isPlaying) PLAYING_POLL_MS else PAUSED_POLL_MS)
                }
            }
    }

    // Read from the player itself, on its own thread. The view model's timeline keeps the previous
    // track's position for a moment after a skip.
    private suspend fun readPlayhead(): Playhead =
        withContext(Dispatchers.Main) {
            val handler = get<MediaPlayerHandler>()
            val position = runCatching { handler.getProgress() }.getOrDefault(0L)
            val reported = runCatching { handler.getPlayerDuration() }.getOrDefault(0L)
            val total =
                if (reported > 0L) {
                    reported
                } else {
                    // The player has no duration until the stream is prepared.
                    val state = handler.nowPlayingState.value
                    (state.songEntity?.durationSeconds ?: state.track?.durationSeconds ?: 0) * 1000L
                }
            Playhead(
                positionMs = position.coerceAtLeast(0L),
                totalMs = total,
                readAt = SystemClock.elapsedRealtime(),
                isPlaying = handler.controlState.value.isPlaying,
            )
        }

    private fun Context.hasPlacedWidget(receiver: Class<*>): Boolean =
        runCatching {
            AppWidgetManager.getInstance(this).getAppWidgetIds(ComponentName(this, receiver)).isNotEmpty()
        }.getOrDefault(false)

    private fun Context.screenOn(): Flow<Boolean> =
        callbackFlow {
            val receiver =
                object : BroadcastReceiver() {
                    override fun onReceive(
                        context: Context,
                        intent: Intent,
                    ) {
                        trySend(intent.action == Intent.ACTION_SCREEN_ON)
                    }
                }
            val filter =
                IntentFilter().apply {
                    addAction(Intent.ACTION_SCREEN_ON)
                    addAction(Intent.ACTION_SCREEN_OFF)
                }
            ContextCompat.registerReceiver(this@screenOn, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
            trySend(getSystemService(PowerManager::class.java)?.isInteractive != false)
            awaitClose { unregisterReceiver(receiver) }
        }.distinctUntilChanged()

    // A widget whose composition is still running is redrawn as it already is, because that
    // composition observes the same state itself. One whose composition has ended gets a new one.
    private suspend fun redraw(
        context: Context,
        vararg widgets: GlanceAppWidget,
    ) {
        try {
            widgets.forEach { it.updateAll(context) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.w("WidgetUpdater", "Widget redraw failed: ${e.message}")
        }
    }
}
