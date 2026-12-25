package app.vanshajpahwa.sonora.ui.component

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
    val moves = listOf(930f, 1080f, 1000f, 1150f, 970f)

    private const val SHORTEST = 0.08f

    /** The part of its logo length a bar has after [millis]: 1 at the start, then down and up again. */
    fun scale(
        index: Int,
        millis: Float,
    ): Float {
        val wave = 0.5f + 0.5f * cos(PI.toFloat() * millis / moves[index])
        return SHORTEST + (1f - SHORTEST) * wave
    }
}
