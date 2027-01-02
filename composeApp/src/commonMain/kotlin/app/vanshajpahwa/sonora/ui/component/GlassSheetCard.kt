package app.vanshajpahwa.sonora.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.isUnspecified
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.ui.theme.GlassStrength
import app.vanshajpahwa.sonora.ui.theme.LocalGlassStrength
import app.vanshajpahwa.sonora.ui.theme.SonoraColors
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import kotlin.math.max

// How bottom sheets and menus are drawn while the liquid glass theme is on.
//
// A Material ModalBottomSheet is a dialog, so it has a window of its own. A backdrop records one
// layout and is sampled by position inside that layout's window, and the screen a sheet opens over
// is in another window, so a sheet cannot blur what is behind it. It is drawn as tinted glass
// instead: the sheet colour thinned by the glass strength, a wash of the colour of the artwork that
// is playing, and a soft light along the edge. Plain draw calls only, no shader. Where the screen
// behind blurs itself for its sheets (see SheetBlur.kt) the tint is a little thinner.

/**
 * How opaque a tinted sheet is.
 *
 * Over a blurred screen shapes are already gone, so the tint only has to keep the sheet's own text
 * readable: at 0.86 the grey subtitle is still 4.5:1 with pure white directly behind the sheet.
 * With nothing blurred the tint has to hide the screen by itself, and from 0.94 up a white button
 * on the dark player differs from its surroundings by less than 1.2:1 through the sheet.
 */
private fun GlassStrength.sheetOpacity(blurredBehind: Boolean): Float =
    if (blurredBehind) 0.83f + 0.16f * surfaceOpacity else 0.93f + 0.06f * surfaceOpacity

private const val SHEET_GLOW_ALPHA = 0.45f
private const val SHEET_RIM_ALPHA = 0.35f

/**
 * The background of a sheet: [solidColor] in [shape] with the glass theme off, tinted glass with it
 * on. Everything placed on it stays plain, since glass never sits on glass.
 *
 * @param solidColor the colour the sheet has with the glass theme off.
 * @param glass whether to draw the glass style. Defaults to the theme setting.
 * @param blurredBehind whether everything behind the sheet is drawn blurred.
 * @param solid whether the glass hides everything behind it and leaves out the wash of the artwork.
 */
@Composable
fun Modifier.glassSheetBackground(
    shape: Shape,
    solidColor: Color,
    glass: Boolean = rememberGlassTheme(),
    blurredBehind: Boolean = false,
    solid: Boolean = false,
): Modifier {
    if (!glass) return this.clip(shape).background(solidColor)

    val strength = LocalGlassStrength.current
    val light = solidColor.luminance() > 0.5f
    // The same veil the glass surfaces use: darker glass on a dark sheet, whiter on a light one.
    val veil = if (light) SonoraColors.GlassLight else SonoraColors.GlassShade
    val fill = lerp(solidColor, veil, strength.tintAlpha).copy(alpha = if (solid) 1f else strength.sheetOpacity(blurredBehind))
    val artwork = ArtworkGlow.color
    // Unspecified cannot be animated to, so no artwork is the fill at zero alpha, which draws as
    // nothing. On a light sheet the colour is pulled toward white to stay a tint.
    val glowTarget =
        when {
            artwork.isUnspecified || solid -> fill.copy(alpha = 0f)
            light -> lerp(artwork, SonoraColors.GlassLight, 0.6f)
            else -> artwork
        }
    val glow by animateColorAsState(glowTarget, tween(600), label = "GlassSheetGlow")
    val rim = SonoraColors.GlassLight.copy(alpha = SHEET_RIM_ALPHA * strength.highlightAlpha)

    return this
        .clip(shape)
        .drawBehind {
            drawRect(fill)
            if (size.minDimension <= 0f) return@drawBehind
            drawRect(
                Brush.radialGradient(
                    colors = listOf(glow.copy(alpha = glow.alpha * SHEET_GLOW_ALPHA), glow.copy(alpha = 0f)),
                    center = Offset(size.width * 0.1f, 0f),
                    radius = max(size.width, size.height * 0.6f),
                ),
            )
            // The rim is brightest along the top and fades down the sides. Half of the stroke falls
            // outside the clip, so 2dp draws as 1dp.
            drawOutline(
                outline = shape.createOutline(size, layoutDirection, this),
                brush =
                    Brush.verticalGradient(
                        colors = listOf(rim, rim.copy(alpha = rim.alpha * 0.25f)),
                        startY = 0f,
                        endY = 48.dp.toPx(),
                    ),
                style = Stroke(width = 2.dp.toPx()),
            )
        }
}

/**
 * The card a bottom sheet or menu puts its content in: [solidColor] with the glass theme off,
 * tinted glass with it on, both drawn by [glassSheetBackground].
 *
 * The ModalBottomSheet around it must have a transparent container, or that colour shows through
 * the glass.
 *
 * On glass it also reports itself to the [LocalSheetBlurHost] of the screen it opens over, which
 * blurs that screen and any sheet under this one for as long as this one is composed.
 */
@Composable
fun GlassSheetCard(
    modifier: Modifier = Modifier,
    shape: Shape = SonoraShapes.SheetTop,
    solidColor: Color = rememberSurfaceDarkColors().container,
    solid: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val glass = rememberGlassTheme()
    val blurHost = LocalSheetBlurHost.current.takeIf { glass }
    val cover = rememberSheetCover(blurHost)
    val placed = if (glass) modifier.reportSheetCover(cover).blurredUnderSheets(blurHost, below = cover) else modifier
    CompositionLocalProvider(LocalContentColor provides rememberSurfaceDarkColors().content) {
        Column(
            modifier =
                placed.glassSheetBackground(
                    shape = shape,
                    solidColor = solidColor,
                    glass = glass,
                    blurredBehind = blurHost != null && !blurHost.hasUnblurredSurface,
                    solid = solid,
                ),
            content = content,
        )
    }
}
