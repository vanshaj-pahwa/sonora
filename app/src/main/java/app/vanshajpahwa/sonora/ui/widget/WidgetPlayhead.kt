package app.vanshajpahwa.sonora.ui.widget

import app.vanshajpahwa.sonora.ui.component.WAVEFORM_BARS
import kotlin.math.abs
import kotlin.math.roundToInt

private const val DRIFT_MS = 1_500L

/** Where playback stood at one moment. [readAt] is on the SystemClock.elapsedRealtime clock. */
internal data class Playhead(
    val positionMs: Long = 0L,
    val totalMs: Long = 0L,
    val readAt: Long = 0L,
    val isPlaying: Boolean = false,
) {
    val fraction: Float
        get() = if (totalMs > 0L) (positionMs.toFloat() / totalMs).coerceIn(0f, 1f) else 0f

    val playedBars: Int
        get() = (fraction * WAVEFORM_BARS).roundToInt()

    /**
     * Whether a widget still showing [drawn] is out of date. The clock on the widget runs by itself,
     * so a position it already expects is not a change; a seek, a stall or a changed speed is.
     */
    fun outdates(drawn: Playhead): Boolean {
        val expected = drawn.positionMs + if (drawn.isPlaying) readAt - drawn.readAt else 0L
        return isPlaying != drawn.isPlaying ||
            totalMs != drawn.totalMs ||
            playedBars != drawn.playedBars ||
            abs(positionMs - expected) > DRIFT_MS
    }
}
