package app.vanshajpahwa.sonora.ui.component

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.layout.padding
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Indication
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.LinearGradientShader
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.sonora.Platform
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.expect.ui.isLiquidGlassSupported
import app.vanshajpahwa.sonora.expect.ui.layerBackdrop
import app.vanshajpahwa.sonora.extension.smoothScrimBrush
import app.vanshajpahwa.sonora.getPlatform
import app.vanshajpahwa.sonora.ui.theme.LocalIsDarkTheme
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.map
import org.koin.compose.koinInject
import app.vanshajpahwa.sonora.ui.theme.SonoraColors

// The setting as the last screen read it. A screen opened later starts from this instead of from
// off, so its glow is there on the first frame and does not pop in once the store answers.
private var lastGlassTheme = false

/**
 * Whether a screen draws the liquid glass theme: the setting is on and the device has the runtime
 * shaders the glass needs. A screen gates its artwork glow and every glass surface on this, so with
 * the setting off, or on a device without the shaders, nothing about the screen changes.
 */
@Composable
fun rememberGlassTheme(sharedViewModel: SharedViewModel = koinInject()): Boolean {
    val supported = remember { getPlatform() == Platform.Android && isLiquidGlassSupported() }
    val setting =
        remember(sharedViewModel) {
            sharedViewModel.getEnableLiquidGlass().map { it == DataStoreManager.TRUE }
        }
    val enabled by setting.collectAsStateWithLifecycle(lastGlassTheme)
    LaunchedEffect(enabled) { lastGlassTheme = enabled }
    return enabled && supported
}

/**
 * The body of a screen that has a pinned top bar: the artwork glow with [content] over it, recorded
 * as [backdrop] so the bar can blur both. The glow sits outside the scrolling content, so it stays
 * still while the list moves.
 *
 * The bar that samples [backdrop] goes beside this body in the same parent, never inside it, and
 * nothing in [content] may sample [backdrop] either: glass inside the layer it samples is a render
 * feedback loop. A card in [content] that is drawn as glass samples [glowBackdrop] instead, which
 * records the glow alone and so is that card's sibling. With [glassTheme] off this is a plain Box
 * around [content].
 */
@Composable
fun GlassPageBody(
    glassTheme: Boolean,
    backdrop: PlatformBackdrop,
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.TopStart,
    glowBackdrop: PlatformBackdrop? = null,
    glowColor: Color = ArtworkGlow.color,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier =
            modifier.underSideBar().then(
                // The backdrop draws its source twice, once to the screen and once into its own
                // layer. The graphics layer after it makes both a replay of one recording, so the
                // list is not drawn again for every backdrop it sits in.
                if (glassTheme) Modifier.layerBackdrop(backdrop).graphicsLayer() else Modifier,
            ),
        propagateMinConstraints = true,
    ) {
        if (glassTheme) {
            ArtworkGlowBackground(
                glowColor,
                Modifier
                    .matchParentSize()
                    .then(if (glowBackdrop != null) Modifier.layerBackdrop(glowBackdrop) else Modifier),
            )
        }
        Box(Modifier.padding(start = LocalSideBarInset.current), contentAlignment = contentAlignment, content = content)
    }
}

/**
 * The fill of a card, tile or row on a page that has the artwork glow behind it: a thin veil, so
 * the glow tints the card instead of stopping at its edge, and a slightly stronger one while
 * [pressed]. Cards are never glass and carry no outline.
 *
 * The veil is white on the dark theme. On the light theme white would vanish into the page, so
 * it is the text colour there.
 */
@Composable
fun glassPageCardFill(pressed: Boolean = false): Color {
    val veil = if (LocalIsDarkTheme.current) SonoraColors.GlassLight else MaterialTheme.colorScheme.onSurface
    return veil.copy(alpha = if (pressed) 0.14f else 0.08f)
}

/**
 * [glassPageCardFill] as a background that answers presses on [interactionSource] with the
 * stronger veil. Give the same source to the card's clickable, with [pageCardIndication] as its
 * indication, so the veil takes the place of the ripple.
 */
@Composable
fun Modifier.glassPageCardBackground(
    interactionSource: InteractionSource,
    shape: Shape = RectangleShape,
): Modifier = background(glassPageCardFill(pressed = pressShown(interactionSource)), shape)

/**
 * The press indication of a card whose fill may be [glassPageCardBackground]. With [glass] the fill
 * itself answers the press and a ripple over it would say the same thing twice, so only the shrink
 * of [ScaleIndication] is left.
 */
@Composable
fun pageCardIndication(glass: Boolean): Indication? = if (glass) ScaleIndication else LocalIndication.current

// A tap in a scrolling list reports its press and its release together, inside one frame. The
// pressed state is held this long after the release so that a tap still shows.
private const val PRESS_SHOWN_MILLIS = 120L

@Composable
private fun pressShown(interactionSource: InteractionSource): Boolean {
    var shown by remember(interactionSource) { mutableStateOf(false) }
    LaunchedEffect(interactionSource) {
        var down = 0
        interactionSource.interactions.collectLatest { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    down++
                    shown = true
                }
                is PressInteraction.Release, is PressInteraction.Cancel -> {
                    if (down > 0) down--
                }
            }
            if (down == 0 && shown) {
                delay(PRESS_SHOWN_MILLIS)
                shown = false
            }
        }
    }
    return shown
}

/**
 * Fades the content out to nothing over its lower part, starting [startFraction] of the way down,
 * so artwork melts into the glow behind it. A colour scrim ends in one flat colour, and that shows
 * as an edge against a glow that changes across the screen.
 */
fun Modifier.fadeOutBottom(startFraction: Float): Modifier =
    this
        // Offscreen, or the mask would cut through whatever is behind the content as well.
        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithContent {
            drawContent()
            drawRect(
                brush =
                    smoothScrimBrush(
                        from = SonoraColors.GlassShade,
                        to = SonoraColors.GlassShade.copy(alpha = 0f),
                        startFraction = startFraction,
                    ),
                blendMode = BlendMode.DstIn,
            )
        }

/** How far the bottom edge of a pinned bar, and the top edge of a list under one, takes to fade. */
val PinnedBarFade = 24.dp

/**
 * An alpha mask that is opaque except for a ramp of [fadePx] at the bottom edge, or at the top edge
 * with [atTop]. The size is only known when it is drawn, which a plain gradient cannot wait for.
 */
internal data class EdgeFadeBrush(
    val fadePx: Float,
    val atTop: Boolean = false,
) : ShaderBrush() {
    override fun createShader(size: Size): Shader =
        LinearGradientShader(
            from = Offset(0f, if (atTop) fadePx else size.height - fadePx),
            to = Offset(0f, if (atTop) 0f else size.height),
            colors = EdgeFadeColors,
            colorStops = EdgeFadeStops,
        )
}

private const val EDGE_FADE_STEPS = 12
private val EdgeFadeStops = List(EDGE_FADE_STEPS + 1) { it / EDGE_FADE_STEPS.toFloat() }

// Eased, because a linear ramp shows where it starts.
private val EdgeFadeColors =
    EdgeFadeStops.map { t -> SonoraColors.GlassShade.copy(alpha = 1f - t * t * (3f - 2f * t)) }

/**
 * Fades the content out to nothing over its last [height], so a surface pinned over a list ends
 * without an edge.
 */
fun Modifier.fadeOutBottom(height: Dp): Modifier =
    this
        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithCache {
            val mask = EdgeFadeBrush(height.toPx())
            onDrawWithContent {
                drawContent()
                drawRect(brush = mask, blendMode = BlendMode.DstIn)
            }
        }

/**
 * Fades the content in from nothing over its first [height], so a list that starts under a pinned
 * surface is not cut in a line there. [height] is read when drawing, so it can be animated, and at
 * zero the content is drawn as it is.
 */
fun Modifier.fadeInTop(height: () -> Dp): Modifier =
    this
        .graphicsLayer {
            compositingStrategy =
                if (height() > 0.dp) CompositingStrategy.Offscreen else CompositingStrategy.Auto
        }.drawWithContent {
            drawContent()
            val fadePx = height().toPx()
            if (fadePx > 0f) {
                drawRect(brush = EdgeFadeBrush(fadePx, atTop = true), blendMode = BlendMode.DstIn)
            }
        }

/**
 * The glass behind a pinned top bar. It draws nothing while the list rests at its top, so the glow
 * reaches the top edge of the screen unbroken, and fades in once content has moved under the bar.
 *
 * Place it beside the [GlassPageBody] that carries [backdrop], under the bar's own content, with
 * the position and size of the bar in [modifier]. A null [backdrop] draws nothing at all.
 *
 * The surface runs [PinnedBarFade] past the bottom of [modifier] and fades out over that tail.
 *
 * @param backdrop the backdrop of the page body, or null when liquid glass is off.
 * @param visible whether content sits under the bar, for example `{ listState.canScrollBackward }`.
 * It is read here and only with glass on, so a change recomposes this surface and not the screen.
 */
@Composable
fun GlassPinnedBar(
    backdrop: PlatformBackdrop?,
    visible: () -> Boolean,
    modifier: Modifier = Modifier,
) {
    if (backdrop == null) return
    AnimatedVisibility(
        visible = visible(),
        modifier = modifier.underSideBar(),
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(200)),
    ) {
        CompositionLocalProvider(LocalSideBarInset provides 0.dp) {
            GlassTopBarSurface(backdrop = backdrop, modifier = Modifier.fillMaxSize()) {}
        }
    }
}
