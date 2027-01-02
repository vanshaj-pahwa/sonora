package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.expect.ui.isLiquidGlassSupported
import app.vanshajpahwa.sonora.ui.theme.LocalIsDarkTheme
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect

// Glass for the floating parts of a screen that are bigger than a button. Every one of these
// follows the same two rules.
//
// The backdrop: the caller creates it with rememberBackdrop and puts layerBackdrop(backdrop) on
// the element the glass should blur. That element and the glass surface must be siblings in the
// same parent and the same window. Glass placed inside its own source samples the layer it is
// drawn into, a render feedback loop that takes the RuntimeShader down.
//
// Off and unsupported: pass a null backdrop when liquid glass is off. A null backdrop, or a device
// without runtime shaders, draws the plain fallback colour in the same shape, so pass the colour
// the surface has today and nothing changes for those users.

/**
 * The background of a large glass surface: blurred backdrop, a veil from the glass strength and a
 * soft rim. Use it where a wrapping composable does not fit; [GlassSheetSurface] and
 * [GlassTopBarSurface] are this plus a Box.
 *
 * @param backdrop the backdrop of a sibling source, or null when liquid glass is off.
 * @param shape any shape. A shape without corner radii gets no rim.
 * @param fallbackColor what the surface is filled with when it is not drawn as glass.
 */
@Composable
fun Modifier.glassPanelBackground(
    backdrop: PlatformBackdrop?,
    shape: Shape,
    fallbackColor: Color,
): Modifier =
    if (backdrop != null && isLiquidGlassSupported()) {
        this.liquidGlassPanel(backdrop, shape).clip(shape)
    } else {
        this.clip(shape).background(fallbackColor)
    }

/**
 * A bottom sheet or menu drawn as glass, with plain [content] inside it. Rows, buttons and cards in
 * the sheet take no glass of their own: glass never sits on glass.
 *
 * The caller provides [backdrop] from a source that is a sibling of this surface. A Material
 * ModalBottomSheet is a window of its own, so the screen underneath cannot be its source: either
 * host the sheet in the screen's own layout, or give the sheet a source inside its window, for
 * example an [ArtworkGlowBackground] behind this surface.
 *
 * @param backdrop the backdrop of a sibling source, or null when liquid glass is off.
 * @param fallbackColor the sheet colour used when it is not drawn as glass.
 */
@Composable
fun GlassSheetSurface(
    backdrop: PlatformBackdrop?,
    modifier: Modifier = Modifier,
    shape: Shape = SonoraShapes.SheetTop,
    fallbackColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier.glassPanelBackground(backdrop, shape, fallbackColor),
        contentAlignment = contentAlignment,
        content = content,
    )
}

/**
 * The background of a bar pinned over scrolling content. It covers the bar and runs [PinnedBarFade]
 * past its bottom edge, fading out over that tail, so the bar ends without a line. The tail is
 * drawn outside the bar's own bounds and takes no room in the layout.
 *
 * With a [backdrop] it is glass, blurred at least [PinnedBarMinBlur] wide whatever the glass
 * strength, so text passing under the bar cannot be read. Without one it blurs [hazeState] under a
 * veil of [fallbackColor], and with neither it is [fallbackColor] alone.
 *
 * @param backdrop the backdrop of a sibling source, or null when liquid glass is off.
 * @param hazeState the haze source behind the bar, for when it is not drawn as glass.
 */
@Composable
fun Modifier.pinnedBarBackground(
    backdrop: PlatformBackdrop?,
    hazeState: HazeState? = null,
    fallbackColor: Color = MaterialTheme.colorScheme.background,
): Modifier {
    val surface =
        when {
            backdrop != null && isLiquidGlassSupported() -> {
                Modifier
                    .fadeOutBottom(PinnedBarFade)
                    .liquidGlassPanel(backdrop, RectangleShape, minBlurRadius = PinnedBarMinBlur)
                    .then(
                        // Dark covers passing under light glass would swallow the dark clock and icons.
                        if (LocalIsDarkTheme.current) {
                            Modifier
                        } else {
                            Modifier.background(fallbackColor.copy(alpha = PINNED_BAR_LIGHT_VEIL))
                        },
                    )
            }

            hazeState != null -> {
                val fadePx = with(LocalDensity.current) { PinnedBarFade.toPx() }
                val fade = remember(fadePx) { EdgeFadeBrush(fadePx) }
                Modifier.hazeEffect(hazeState) {
                    blurEnabled = true
                    blurRadius = PinnedBarHazeBlur
                    backgroundColor = fallbackColor
                    tints = listOf(HazeTint(fallbackColor.copy(alpha = PINNED_BAR_HAZE_VEIL)))
                    mask = fade
                }
            }

            else -> {
                Modifier.fadeOutBottom(PinnedBarFade).background(fallbackColor)
            }
        }
    // The fill runs behind the side bar, and what the bar holds stays beside it.
    return this.underSideBar().fadingPinnedBar(surface).padding(start = LocalSideBarInset.current)
}

/**
 * Draws [surface] behind a pinned bar and [PinnedBarFade] past its bottom edge, fading out over
 * that tail. For a bar whose fill is its own: [pinnedBarBackground] is this with the app's glass
 * and blur.
 */
fun Modifier.fadingPinnedBar(surface: Modifier): Modifier =
    this
        .overhangBelow(PinnedBarFade)
        .then(surface)
        .padding(bottom = PinnedBarFade)

/** [fadingPinnedBar] for a [surface] that has no fade of its own, such as a plain colour. */
fun Modifier.fadingPinnedBarFill(surface: Modifier): Modifier =
    fadingPinnedBar(Modifier.fadeOutBottom(PinnedBarFade).then(surface))

// Measures what follows this much taller and reports the height without it, so the extra part is
// drawn below the element and nothing around it moves.
private fun Modifier.overhangBelow(extra: Dp): Modifier =
    layout { measurable, constraints ->
        val extraPx = extra.roundToPx()
        val placeable =
            measurable.measure(
                constraints.copy(
                    minHeight = constraints.minHeight + extraPx,
                    maxHeight =
                        if (constraints.hasBoundedHeight) constraints.maxHeight + extraPx else constraints.maxHeight,
                ),
            )
        layout(placeable.width, (placeable.height - extraPx).coerceAtLeast(0)) {
            placeable.place(0, 0)
        }
    }

/** The least blur behind a pinned bar drawn as glass. */
private val PinnedBarMinBlur = 24.dp

private val PinnedBarHazeBlur = 40.dp
private const val PINNED_BAR_HAZE_VEIL = 0.72f
private const val PINNED_BAR_LIGHT_VEIL = 0.5f

/**
 * A pinned top bar drawn as glass: a full width band with square corners and no rim, so the only
 * thing marking it is the blur of the list passing underneath. It fades out below its bottom edge
 * as [pinnedBarBackground] describes.
 *
 * The caller provides [backdrop] from the scrolling content the bar floats over, and places this
 * bar beside that content in the same Box, never inside it. Size and insets come from [modifier].
 *
 * @param backdrop the backdrop of a sibling source, or null when liquid glass is off.
 * @param fallbackColor the bar colour used when it is not drawn as glass.
 */
@Composable
fun GlassTopBarSurface(
    backdrop: PlatformBackdrop?,
    modifier: Modifier = Modifier,
    fallbackColor: Color = MaterialTheme.colorScheme.background,
    contentAlignment: Alignment = Alignment.CenterStart,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier.pinnedBarBackground(backdrop, fallbackColor = fallbackColor),
        contentAlignment = contentAlignment,
        content = content,
    )
}

/**
 * The background of a search field drawn as glass: the same recipe as the glass buttons, lens
 * included, without the press response so typing does not make the field bulge.
 *
 * The caller provides [backdrop] from a source that is a sibling of the field. The text field
 * inside must have a transparent container, or it paints over the glass.
 *
 * @param backdrop the backdrop of a sibling source, or null when liquid glass is off.
 * @param fallbackColor the field colour used when it is not drawn as glass.
 * @param shape the field shape. Only a shape with corner radii can carry the lens; any other
 * shape is drawn with the flat panel recipe.
 */
@Composable
fun Modifier.glassSearchFieldBackground(
    backdrop: PlatformBackdrop?,
    fallbackColor: Color,
    shape: Shape = SonoraShapes.Capsule,
): Modifier =
    if (backdrop != null && isLiquidGlassSupported() && shape is CornerBasedShape) {
        this.liquidGlass(backdrop, shape, interactive = false).clip(shape)
    } else {
        this.glassPanelBackground(backdrop, shape, fallbackColor)
    }
