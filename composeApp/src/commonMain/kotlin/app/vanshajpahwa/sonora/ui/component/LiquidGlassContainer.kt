package app.vanshajpahwa.sonora.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.ui.theme.LocalIsDarkTheme
import org.jetbrains.compose.resources.DrawableResource
import kotlin.math.abs
import app.vanshajpahwa.sonora.ui.theme.SonoraColors

/**
 * Applies the Sonora liquid-glass effect to any element.
 *
 * This is the single platform-specific primitive behind the glass buttons that
 * used to be hand-wired inline on every screen. It encapsulates the per-surface
 * [androidx.compose.ui.graphics.layer.GraphicsLayer], the Kyant `drawBackdrop`
 * effect stack and — on Android — the press/hold "liquid" interaction (a slight
 * scale-up, deeper refraction and a radial glow that follows the finger, springing
 * back on release). The press gesture is observe-only, so wrapped click handlers
 * keep working.
 *
 * The element MUST be a sibling of the backdrop source (the box carrying
 * [app.vanshajpahwa.sonora.expect.ui.layerBackdrop]); nesting it inside the source
 * creates a render-feedback loop that crashes the RuntimeShader.
 *
 * On desktop (JVM) the underlying backdrop modifiers are no-ops, so this only
 * clips to [shape] and the look degrades gracefully.
 *
 * @param interactive Android only — set false for a static glass surface.
 */
@Composable
expect fun Modifier.liquidGlass(
    backdrop: PlatformBackdrop,
    shape: Shape = CircleShape,
    interactive: Boolean = true,
): Modifier

/**
 * Overload of [liquidGlass] for surfaces that sample their own background luminance
 * (e.g. the MiniPlayer and the bottom bar capsule): the caller owns the [layer] the
 * glass records into and drives [luminanceAnimation], so the glass keeps adapting to
 * the content behind it — unlike the [liquidGlass] above, which uses a fixed
 * mid-luminance. On Android it adds the same press/hold interaction; on desktop it
 * degrades to a plain clip.
 */
@Composable
expect fun Modifier.liquidGlass(
    backdrop: PlatformBackdrop,
    layer: GraphicsLayer,
    luminanceAnimation: Float,
    shape: Shape = CircleShape,
    interactive: Boolean = true,
): Modifier

/**
 * Glass for a large surface that carries rows of text: a sheet, a menu, a pinned top bar. It blurs
 * wider than [liquidGlass], takes its veil from the surface opacity of the glass strength, has no
 * lens and no press response, and accepts any [shape].
 *
 * The same sibling rule applies: the element must sit beside the box carrying
 * [app.vanshajpahwa.sonora.expect.ui.layerBackdrop], never inside it. Callers normally reach this
 * through the surfaces in GlassSurfaces.kt, which add the fallback for when glass is off.
 *
 * @param minBlurRadius a floor under the blur of the glass strength, for a surface that has to hide
 * what is behind it at every strength.
 */
@Composable
expect fun Modifier.liquidGlassPanel(
    backdrop: PlatformBackdrop,
    shape: Shape,
    minBlurRadius: Dp = 0.dp,
): Modifier

/**
 * The blur behind a glass button, and nothing else: no veil, no lens, no rim and no press response.
 * The caller draws its own fill and edge over it. The sibling rule of [liquidGlass] applies.
 *
 * @param minBlurRadius a floor under the blur of the glass strength, for a surface that has to hide
 * what is behind it at every strength.
 */
@Composable
expect fun Modifier.liquidGlassButtonBlur(
    backdrop: PlatformBackdrop,
    shape: Shape,
    minBlurRadius: Dp = 0.dp,
): Modifier

private const val LUMINANCE_STEP = 0.04f

/**
 * Fades towards a new [sample] of the brightness behind a glass bar. Samples of a still page differ
 * by a hair, and a fade for each would keep the whole page drawing, so those are left alone.
 */
internal suspend fun Animatable<Float, AnimationVector1D>.followLuminance(sample: Float) {
    val target = sample.coerceIn(0.3f, 0.8f)
    if (abs(target - value) > LUMINANCE_STEP) animateTo(target, tween(500))
}

/**
 * A liquid-glass surface wrapping arbitrary [content] (e.g. a pill of icon
 * buttons). Thin convenience over [liquidGlass]; pure common code.
 */
@Composable
fun LiquidGlassContainer(
    backdrop: PlatformBackdrop,
    modifier: Modifier = Modifier,
    shape: Shape = CircleShape,
    interactive: Boolean = true,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier.liquidGlass(backdrop, shape, interactive),
        contentAlignment = contentAlignment,
        content = content,
    )
}

/**
 * Convenience wrapper around [LiquidGlassContainer] for the common single-icon
 * case (e.g. the circular back button shared by the detail screens).
 */
@Composable
fun LiquidGlassIconButton(
    backdrop: PlatformBackdrop,
    imageVector: ImageVector,
    modifier: Modifier = Modifier.size(48.dp),
    shape: Shape = CircleShape,
    tint: Color = SonoraColors.OnArtwork,
    interactive: Boolean = true,
    // Null keeps the label RippleIconButton knows for a stock icon.
    contentDescription: String? = null,
    onClick: () -> Unit,
) {
    LiquidGlassContainer(
        backdrop = backdrop,
        modifier = modifier,
        shape = shape,
        interactive = interactive,
    ) {
        if (contentDescription != null) {
            RippleIconButton(
                imageVector = imageVector,
                tint = tint,
                contentDescription = contentDescription,
                onClick = onClick,
            )
        } else {
            RippleIconButton(
                imageVector = imageVector,
                tint = tint,
                onClick = onClick,
            )
        }
    }
}