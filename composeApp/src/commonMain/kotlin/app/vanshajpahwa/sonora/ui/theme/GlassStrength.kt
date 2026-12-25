package app.vanshajpahwa.sonora.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import app.vanshajpahwa.domain.manager.DataStoreManager

/**
 * How strong every liquid glass surface is: how far it blurs what is behind it, and how dark and
 * opaque the glass itself sits on top. Glass surfaces read it from [LocalGlassStrength], so one
 * value restyles all of them.
 *
 * The veil is black on the dark theme and white on the light one, so a higher alpha means darker
 * glass in one and whiter glass in the other.
 *
 * @param blurRadius blur applied to the content behind a glass part. It has to be wide enough that
 * text scrolling underneath stops being readable, or it competes with the text on the glass.
 * @param tintAlpha veil alpha of a floating part (bar, button, capsule) over a dark backdrop.
 * @param brightTintAlpha veil alpha of the same part over a bright backdrop, where more is needed
 * to keep the glass from washing out.
 * @param surfaceOpacity veil alpha of a large surface that carries rows of text (sheet, menu, pinned
 * top bar).
 * @param highlightAlpha strength of the soft light along the rim, the only edge glass has.
 */
@Immutable
data class GlassStrength(
    val blurRadius: Dp,
    val tintAlpha: Float,
    val brightTintAlpha: Float,
    val surfaceOpacity: Float,
    val highlightAlpha: Float,
) {
    /** Veil alpha for a floating part whose backdrop has the given sampled [luminance] (0..1). */
    fun tintAlphaFor(luminance: Float): Float =
        lerp(tintAlpha, brightTintAlpha, ((luminance - 0.3f) / 0.5f).coerceIn(0f, 1f))

    /**
     * Veil alpha for the nav bar and the mini player, which carry icons and text over whatever
     * scrolls behind them. It never drops below [BAR_TINT_FLOOR], and the floor rises toward the
     * backdrop that works against the text: a bright one under the white text of the dark theme, a
     * dark one under the dark text of the light theme. A strength that already veils more keeps
     * its own value.
     */
    fun barTintAlphaFor(
        luminance: Float,
        isDark: Boolean,
    ): Float {
        val bright = ((luminance - 0.3f) / 0.5f).coerceIn(0f, 1f)
        val floor = lerp(BAR_TINT_FLOOR, BAR_TINT_CONTRAST_FLOOR, if (isDark) bright else 1f - bright)
        return maxOf(tintAlphaFor(luminance), floor)
    }

    companion object {
        /** The least veil under the nav bar and the mini player. */
        const val BAR_TINT_FLOOR = 0.35f

        // At 0.60 the text on the bar keeps a 4.5:1 contrast over a pure white backdrop in the
        // dark theme and over a pure black one in the light theme.
        private const val BAR_TINT_CONTRAST_FLOOR = 0.60f

        // Clear has to read as a different material at a glance, not as a slightly weaker
        // Balanced: over the app's dark screens a small change in veil is invisible, so the
        // difference is carried by the blur. At 4dp shapes and colours behind the glass stay
        // recognisable, which is the point of the setting and the price the user chose.
        val Clear =
            GlassStrength(
                blurRadius = 4.dp,
                tintAlpha = 0f,
                brightTintAlpha = 0.22f,
                surfaceOpacity = 0.20f,
                highlightAlpha = 0.85f,
            )

        val Balanced =
            GlassStrength(
                blurRadius = 24.dp,
                tintAlpha = 0.12f,
                brightTintAlpha = 0.50f,
                surfaceOpacity = 0.45f,
                highlightAlpha = 0.60f,
            )

        val Tinted =
            GlassStrength(
                blurRadius = 32.dp,
                tintAlpha = 0.42f,
                brightTintAlpha = 0.72f,
                surfaceOpacity = 0.70f,
                highlightAlpha = 0.45f,
            )

        /** Maps a stored `GLASS_STRENGTH_` value to its preset. Anything unknown is [Balanced]. */
        fun fromKey(key: String?): GlassStrength =
            when (key) {
                DataStoreManager.GLASS_STRENGTH_CLEAR -> Clear
                DataStoreManager.GLASS_STRENGTH_TINTED -> Tinted
                else -> Balanced
            }
    }
}

/** The glass strength chosen in Settings. Provided at the app root; [GlassStrength.Balanced] outside it. */
val LocalGlassStrength = staticCompositionLocalOf { GlassStrength.Balanced }
