package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import app.vanshajpahwa.sonora.ui.theme.SonoraColors
import kotlin.math.PI
import kotlin.math.cos

/** The five bars of the app logo, measured in the units of the launcher icon. */
internal object LogoBars {
    const val STROKE = 7f

    /** From the middle of one bar to the middle of the next. */
    const val STEP = 11f

    /** The length of each line; the rounded ends add half a [STROKE] on both sides. */
    val lengths = listOf(14.6f, 28f, 36f, 28f, 14.6f)

    val WIDTH = STEP * (lengths.size - 1) + STROKE
    val HEIGHT = lengths.max() + STROKE

    /** How long each bar takes to shrink or to grow, in milliseconds. */
    val moves = listOf(920f, 1060f, 880f, 1120f, 1010f)

    /** Where in its move each bar is, so that they never rise and fall as one. */
    private val offsets = listOf(0.9f, 0.6f, 0.3f, 0.4f, 1.2f)

    private const val SHORTEST = 0.25f

    /** How long the bars take to leave the shape of the logo, in milliseconds. */
    private const val SETTLE = 600f

    /** The part of its logo length a bar has after [millis]: 1 at the start, then its own rise and fall. */
    fun scale(
        index: Int,
        millis: Float,
    ): Float {
        val fall = 0.5f - 0.5f * cos(PI.toFloat() * (millis / moves[index] + offsets[index]))
        return 1f - (1f - SHORTEST) * fall * (millis / SETTLE).coerceAtMost(1f)
    }
}

/** The logo alone: its five bars, still, with nothing behind them. */
@Composable
internal fun LogoMark(modifier: Modifier = Modifier) {
    Canvas(modifier.aspectRatio(LogoBars.WIDTH / LogoBars.HEIGHT)) {
        val unit = size.width / LogoBars.WIDTH
        LogoBars.lengths.forEachIndexed { index, length ->
            val x = (LogoBars.STROKE / 2 + index * LogoBars.STEP) * unit
            val half = length * unit / 2
            drawLine(
                color = SonoraColors.Logo,
                start = Offset(x, center.y - half),
                end = Offset(x, center.y + half),
                strokeWidth = LogoBars.STROKE * unit,
                cap = StrokeCap.Round,
            )
        }
    }
}
