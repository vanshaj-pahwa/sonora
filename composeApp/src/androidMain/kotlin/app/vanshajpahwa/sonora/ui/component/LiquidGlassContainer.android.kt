package app.vanshajpahwa.sonora.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastFirstOrNull
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.backdrops.LayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.ui.theme.GlassStrength
import app.vanshajpahwa.sonora.ui.theme.LocalGlassStrength
import app.vanshajpahwa.sonora.ui.theme.LocalIsDarkTheme
import androidx.compose.foundation.shape.CornerBasedShape
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.sign
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import app.vanshajpahwa.sonora.ui.theme.SonoraColors

@Composable
actual fun Modifier.liquidGlass(
    backdrop: PlatformBackdrop,
    shape: Shape,
    interactive: Boolean,
): Modifier {
    val isDark = LocalIsDarkTheme.current
    val strength = LocalGlassStrength.current
    val layer = rememberGraphicsLayer()
    val interaction = rememberGlassInteraction()
    return this.drawInteractiveGlass(
        isDark = isDark,
        backdrop = backdrop,
        layer = layer,
        luminanceAnimation = 0.5f,
        shape = shape,
        interaction = if (interactive) interaction else null,
        strength = strength,
    )
}

@Composable
actual fun Modifier.liquidGlass(
    backdrop: PlatformBackdrop,
    layer: GraphicsLayer,
    luminanceAnimation: Float,
    shape: Shape,
    interactive: Boolean,
): Modifier {
    val isDark = LocalIsDarkTheme.current
    val strength = LocalGlassStrength.current
    val interaction = rememberGlassInteraction()
    return this.drawInteractiveGlass(
        isDark = isDark,
        backdrop = backdrop,
        layer = layer,
        luminanceAnimation = luminanceAnimation,
        shape = shape,
        interaction = if (interactive) interaction else null,
        // MiniPlayer (the only caller of this layer + luminance overload) is a wide surface, so the
        // shared 1.12 press scale bulges too hard; use a gentler scale here.
        pressedScale = 1.04f,
        strength = strength,
        carriesText = true,
    )
}

@Composable
actual fun Modifier.liquidGlassPanel(
    backdrop: PlatformBackdrop,
    shape: Shape,
    minBlurRadius: Dp,
): Modifier {
    val isDark = LocalIsDarkTheme.current
    val strength = LocalGlassStrength.current
    val edge = softGlassHighlight(strength)
    // The rim shader needs corner radii, so a shape without them gets no rim at all.
    val highlight: (() -> Highlight)? = if (shape is CornerBasedShape) ({ edge }) else null
    return this.drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            // No lens: over a surface this size the refraction band would bend whole rows, and a
            // sheet redraws it on every frame of its slide.
            // Blur first: after another effect it also samples past the screen edge, where there is
            // nothing, and the rows behind the panel show through along that edge.
            blur(maxOf(strength.blurRadius.toPx() * PANEL_BLUR_SCALE, minBlurRadius.toPx()))
            vibrancy()
            colorControls(
                brightness = 0.05f,
                contrast = 1f,
                saturation = 1.5f,
            )
        },
        highlight = highlight,
        shadow = null,
        onDrawSurface = {
            drawRect((if (isDark) SonoraColors.GlassShade else SonoraColors.GlassLight).copy(alpha = strength.surfaceOpacity))
        },
    )
}

@Composable
actual fun Modifier.liquidGlassButtonBlur(
    backdrop: PlatformBackdrop,
    shape: Shape,
    minBlurRadius: Dp,
): Modifier {
    val strength = LocalGlassStrength.current
    return this.drawBackdrop(
        backdrop = backdrop,
        shape = { shape },
        effects = {
            vibrancy()
            blur(maxOf(strength.blurRadius.toPx() * PANEL_BLUR_SCALE, minBlurRadius.toPx()))
        },
        highlight = null,
        shadow = null,
    )
}

/** A panel carries rows of text over whatever scrolls behind it, so it blurs wider than a button. */
private const val PANEL_BLUR_SCALE = 1.5f

/**
 * The only edge a glass surface has: a wide, blurred, dim rim light. The library default is a
 * crisp half-dp line at full strength, which reads as an outline around the surface.
 */
internal fun softGlassHighlight(strength: GlassStrength): Highlight =
    Highlight.Default.copy(
        width = 1.dp,
        blurRadius = 1.dp,
        alpha = strength.highlightAlpha,
    )

/**
 * Press/hold state holder for a single liquid-glass surface.
 *
 * Project-local, dependency-light reimplementation of Kyant's catalog
 * `InteractiveHighlight`: instead of the library-internal AGSL highlight shader
 * (whose public helpers are not exposed in backdrop 2.0.0-alpha03) we drive a
 * plain [Brush.radialGradient] from [touchPosition] and a spring-animated
 * [pressProgress]. The drag detection is observe-only so wrapped buttons keep
 * receiving their own clicks.
 */
class GlassInteraction(
    private val animationScope: CoroutineScope,
) {
    private val pressSpec = spring(dampingRatio = 0.5f, stiffness = 300f, visibilityThreshold = 0.001f)
    private val pressAnimation = Animatable(0f, 0.001f)

    /** 0f at rest, animating to 1f while pressed. Read in draw/effect/layer blocks. */
    val pressProgress: Float get() = pressAnimation.value

    /** Local-space touch point used as the centre of the press glow. */
    var touchPosition by mutableStateOf(Offset.Zero)
        private set

    suspend fun detectPress(pointer: PointerInputScope) =
        with(pointer) {
            inspectDragGestures(
                onDragStart = { down ->
                    touchPosition = down.position
                    animationScope.launch { pressAnimation.animateTo(1f, pressSpec) }
                },
                onDragEnd = { animationScope.launch { pressAnimation.animateTo(0f, pressSpec) } },
                onDragCancel = { animationScope.launch { pressAnimation.animateTo(0f, pressSpec) } },
            ) { change, _ ->
                touchPosition = change.position
            }
        }
}

@Composable
fun rememberGlassInteraction(): GlassInteraction {
    val scope = rememberCoroutineScope()
    return remember(scope) { GlassInteraction(scope) }
}

/**
 * Draws the liquid-glass effect with the same look as the legacy
 * `drawBackdropCustomShape`, plus an optional press response driven by
 * [interaction]: the surface scales up a touch, the refraction/blur deepen and a
 * radial glow follows the finger. Pass `interaction = null` for a static surface.
 *
 * [luminanceAnimation] keeps the brightness/contrast curve of the original
 * wrapper (the bottom navigation bar animates it; static surfaces pass `0.5f`).
 *
 * [strength] sets the blur, the veil and the rim. Composable callers pass
 * [LocalGlassStrength], so the setting reaches every surface drawn through here.
 *
 * [carriesText] is for the nav bar and the mini player: the veil, drawn over the blurred backdrop
 * and under the content, then follows [GlassStrength.barTintAlphaFor] and has a floor.
 */
fun Modifier.drawInteractiveGlass(
    isDark: Boolean,
    backdrop: LayerBackdrop,
    layer: GraphicsLayer,
    luminanceAnimation: Float,
    shape: Shape,
    interaction: GlassInteraction?,
    pressedScale: Float = 1.12f,
    strength: GlassStrength = GlassStrength.Balanced,
    carriesText: Boolean = false,
): Modifier {
    val edge = softGlassHighlight(strength)
    return this
        .drawBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                val l = (luminanceAnimation * 2f - 1f).let { sign(it) * it * it }
                val press = interaction?.pressProgress ?: 0f
                vibrancy()
                colorControls(
                    // Brightness and contrast stay neutral, or the glass washes out to white over a
                    // bright backdrop. The veil in onDrawSurface does the darkening.
                    brightness = 0.05f,
                    contrast = 1f,
                    saturation = 1.5f,
                )
                // A quarter wider over a bright backdrop and a quarter narrower over a dark one,
                // because light content shows through a blur more readily than dark content does.
                blur(strength.blurRadius.toPx() * (1f + 0.25f * l) + 2f.dp.toPx() * press)
                // refractionHeight stays below the stadium inradius (minDimension / 2) so the
                // top and bottom refraction never meet at the medial axis — that meeting point on
                // a wide pill is what produced the dark horizontal seam. depthEffect is off to
                // match the crisp Kyant demo look and avoid the radial discontinuity at the centre.
                lens(size.minDimension / 4f + 2f.dp.toPx() * press, size.minDimension / 2f, false)
            },
            highlight = { edge },
            onDrawBackdrop = { drawBackdrop ->
                drawBackdrop()
                layer.record { drawBackdrop() }
            },
            onDrawSurface = {
                // The veil thickens as the backdrop brightens, so the glass never washes out.
                val veil =
                    if (carriesText) {
                        strength.barTintAlphaFor(luminanceAnimation, isDark)
                    } else {
                        strength.tintAlphaFor(luminanceAnimation)
                    }
                drawRect((if (isDark) SonoraColors.GlassShade else SonoraColors.GlassLight).copy(alpha = veil))
                val press = interaction?.pressProgress ?: 0f
                if (press > 0f) {
                    drawRect(
                        brush =
                            Brush.radialGradient(
                                colors =
                                    listOf(
                                        SonoraColors.GlassLight.copy(alpha = 0.18f * press),
                                        Color.Transparent,
                                    ),
                                center = interaction?.touchPosition ?: Offset(size.width / 2f, size.height / 2f),
                                radius = size.minDimension * 1.2f,
                            ),
                        blendMode = BlendMode.Plus,
                    )
                }
            },
            layerBlock =
                if (interaction != null) {
                    {
                        val scale = lerp(1f, pressedScale, interaction.pressProgress)
                        scaleX = scale
                        scaleY = scale
                    }
                } else {
                    null
                },
        ).then(
            if (interaction != null) {
                // The swell above is this surface's press feedback, so what sits on it does not
                // shrink as well.
                Modifier.ownPressResponse().pointerInput(interaction) { interaction.detectPress(this) }
            } else {
                Modifier
            },
        )
}

/**
 * Observe-only drag/press recogniser ported from Kyant's catalog
 * `DragGestureInspector`. It never consumes events, so a glass surface can react
 * to a press while the buttons it wraps still handle their own taps.
 */
internal suspend fun PointerInputScope.inspectDragGestures(
    onDragStart: (down: PointerInputChange) -> Unit = {},
    onDragEnd: (change: PointerInputChange) -> Unit = {},
    onDragCancel: () -> Unit = {},
    onDrag: (change: PointerInputChange, dragAmount: Offset) -> Unit,
) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)

        val down = awaitFirstDown(requireUnconsumed = false)

        onDragStart(down)
        onDrag(down, Offset.Zero)
        val upEvent =
            drag(
                pointerId = down.id,
                onDrag = { onDrag(it, it.positionChange()) },
            )
        if (upEvent == null) {
            onDragCancel()
        } else {
            onDragEnd(upEvent)
        }
    }
}

private suspend inline fun AwaitPointerEventScope.drag(
    pointerId: PointerId,
    onDrag: (PointerInputChange) -> Unit,
): PointerInputChange? {
    val isPointerUp = currentEvent.changes.fastFirstOrNull { it.id == pointerId }?.pressed != true
    if (isPointerUp) {
        return null
    }
    var pointer = pointerId
    while (true) {
        val change = awaitDragOrUp(pointer) ?: return null
        if (change.isConsumed) {
            return null
        }
        if (change.changedToUpIgnoreConsumed()) {
            return change
        }
        onDrag(change)
        pointer = change.id
    }
}

private suspend inline fun AwaitPointerEventScope.awaitDragOrUp(pointerId: PointerId): PointerInputChange? {
    var pointer = pointerId
    while (true) {
        val event = awaitPointerEvent()
        val dragEvent = event.changes.fastFirstOrNull { it.id == pointer } ?: return null
        if (dragEvent.changedToUpIgnoreConsumed()) {
            val otherDown = event.changes.fastFirstOrNull { it.pressed }
            if (otherDown == null) {
                return dragEvent
            } else {
                pointer = otherDown.id
            }
        } else {
            val hasDragged = dragEvent.previousPosition != dragEvent.position
            if (hasDragged) {
                return dragEvent
            }
        }
    }
}
