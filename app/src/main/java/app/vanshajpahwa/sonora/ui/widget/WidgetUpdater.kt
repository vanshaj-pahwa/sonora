package app.vanshajpahwa.sonora.ui.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.mediaservice.handler.MediaPlayerHandler
import app.vanshajpahwa.logger.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import java.util.concurrent.atomic.AtomicBoolean

private const val SETTLE_MS = 300L

/**
 * Redraws the placed widgets when what they show changes.
 *
 * A Glance composition lives for under a minute after the last interaction. Once it is gone
 * nothing observes the player, and a widget would stay on the old song until it is touched. This
 * is one collector for the whole process, outside any composition, so a redraw cannot start
 * another collector. It reacts to changes in what is shown and never runs on a timer.
 */
internal object WidgetUpdater : KoinComponent {
    private val started = AtomicBoolean(false)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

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
            ) { track, control, queue, glass -> listOf(track, control, queue, glass) }
                .distinctUntilChanged()
                // A track change arrives as several emissions in a row. Conflating them while
                // the collector waits turns that into one redraw, or two at most.
                .conflate()
                .collect {
                    delay(SETTLE_MS)
                    redrawAll(appContext)
                }
        }
    }

    // A widget whose composition is still running is redrawn as it already is, because that
    // composition observes the same state itself. One whose composition has ended gets a new one.
    private suspend fun redrawAll(context: Context) {
        try {
            MainAppWidget().updateAll(context)
            CardAppWidget().updateAll(context)
            PanelAppWidget().updateAll(context)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.w("WidgetUpdater", "Widget redraw failed: ${e.message}")
        }
    }
}
