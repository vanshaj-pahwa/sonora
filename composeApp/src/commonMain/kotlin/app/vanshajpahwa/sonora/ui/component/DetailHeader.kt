package app.vanshajpahwa.sonora.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.expect.ui.isLiquidGlassSupported
import app.vanshajpahwa.sonora.extension.smoothScrimBrush
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.navigate_back
import app.vanshajpahwa.sonora.resources.pause
import app.vanshajpahwa.sonora.resources.play
import app.vanshajpahwa.sonora.ui.icon.ArrowBackIosNew
import app.vanshajpahwa.sonora.ui.icon.PauseFilled
import app.vanshajpahwa.sonora.ui.icon.PlayArrowFilled
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.theme.LocalIsDarkTheme
import app.vanshajpahwa.sonora.ui.theme.LocalReduceMotion
import app.vanshajpahwa.sonora.ui.theme.typo
import coil3.compose.AsyncImage
import org.jetbrains.compose.resources.stringResource
import app.vanshajpahwa.sonora.ui.theme.SonoraColors
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes

/** The shape of the small picture in a [DetailHeader]. */
enum class DetailHeaderPicture { Circle, Square }

private val BarHeight = 56.dp

// The colour and the blur run out over this much below the bar, so the header has no bottom edge.
private val FadeTail = 24.dp
private val BackTouch = 48.dp
private val BackArrow = 20.dp

// The arrow is 16dp from the screen edge, in the middle of its touch target.
private val BackStart = 16.dp - (BackTouch - BackArrow) / 2
private val BackChip = 40.dp
private const val GLASS_TINT_ALPHA = 0.85f
private const val MIN_TEXT_CONTRAST = 4.5f

/**
 * Where the big Play of a detail page is against its scrolled header. The page puts [playModifier]
 * on the big Play and asks [playReached] whether the header may show.
 *
 * The position is the real one on screen, so the answer holds at any font size and any header
 * height. It is written on every scroll frame; read [playReached] inside a `derivedStateOf` so only
 * a change of the answer recomposes anything.
 *
 * @param scrolledPast whether the list has moved past the item that holds the big Play. An item
 * that has left the list reports no position, and the last one it gave may be old.
 */
@Stable
class DetailHeaderState(
    private val scrolledPast: () -> Boolean,
) {
    private var playTop by mutableFloatStateOf(Float.NaN)
    private var playBottom by mutableFloatStateOf(Float.NaN)
    private var barBottom by mutableFloatStateOf(0f)

    val playModifier: Modifier =
        Modifier.onGloballyPositioned {
            playTop = it.positionInWindow().y
            playBottom = playTop + it.size.height
        }

    internal val barModifier: Modifier =
        Modifier.onGloballyPositioned { barBottom = it.positionInWindow().y + it.size.height }

    /**
     * Whether the big Play has reached the header's bar. The bar comes in at this point, so no
     * button is ever scrolled up against the back arrow.
     */
    val playReached: Boolean get() = scrolledPast() || playTop <= barBottom

    /** Whether the whole of the big Play is under the bar, which is when the bar's own may show. */
    internal val playCovered: Boolean get() = scrolledPast() || playBottom <= barBottom
}

/**
 * The header of a detail page once its big Play has scrolled away: back arrow, small picture, name
 * and Play on one line, 56dp high under the status bar, on the artwork colour of the page. Its
 * colour and blur fade out over a further 24dp below that, drawn outside its own bounds.
 *
 * It also owns the back button of the page. While the header is hidden the arrow sits in a round
 * chip over the photo; as the header fades in the chip fades out and the arrow stays where it is.
 * The page therefore draws no back button of its own.
 *
 * Place it over the page content at the top of the same Box. It must be a sibling of the element
 * that carries [backdrop], never inside it.
 *
 * @param visible whether the big Play has reached the bar, normally [DetailHeaderState.playReached]
 * behind a `derivedStateOf`. The header's own Play waits until the bar has covered the big one, so
 * the two are never on screen together.
 * @param color the artwork colour of the page. It is darkened, or lightened on the light theme,
 * until the name reads against it. Unspecified uses the page background.
 * @param onPlay null leaves the Play button out.
 * @param pictureUrl the small picture, left out when null.
 * @param backdrop the backdrop of the page body, blurred behind the header on the glass theme.
 * Null draws the header as a solid colour.
 * @param overPhoto whether the top of the page is artwork. The round chip is a dark scrim there
 * and the fill of a Quiet button anywhere else.
 */
@Composable
fun DetailHeader(
    title: String,
    state: DetailHeaderState,
    visible: () -> Boolean,
    isPlaying: Boolean,
    onPlay: (() -> Unit)?,
    onBack: () -> Unit,
    color: Color,
    modifier: Modifier = Modifier,
    pictureUrl: String? = null,
    picture: DetailHeaderPicture = DetailHeaderPicture.Square,
    backdrop: PlatformBackdrop? = null,
    overPhoto: Boolean = true,
    playEnabled: Boolean = true,
) {
    val shown = visible()
    val progress by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = if (LocalReduceMotion.current) snap() else tween(200),
    )
    val playCovered by remember(state) { derivedStateOf { state.playCovered } }
    val playProgress by animateFloatAsState(
        targetValue = if (shown && playCovered) 1f else 0f,
        animationSpec = if (LocalReduceMotion.current || !shown || !playCovered) snap() else tween(120),
    )
    val composed by remember { derivedStateOf { progress > 0f } }
    val chipComposed by remember { derivedStateOf { progress < 1f } }

    val dark = LocalIsDarkTheme.current
    val glass = backdrop != null && rememberGlassTheme() && isLiquidGlassSupported()
    val page = MaterialTheme.colorScheme.background
    val content = if (dark) SonoraColors.OnArtwork else SonoraColors.Ink
    val fill =
        remember(color, dark, glass, page) {
            detailHeaderFill(
                artwork = if (color.isSpecified && color.alpha > 0f) color.copy(alpha = 1f) else page,
                content = content,
                dark = dark,
                alpha = if (glass) GLASS_TINT_ALPHA else 1f,
            )
        }
    val restingArrow = if (overPhoto) SonoraColors.OnArtwork else quietButtonContentColor()

    Box(modifier = modifier.fillMaxWidth()) {
        if (composed) {
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .underSideBar()
                        // The tail hangs below the header, outside its bounds, so what the page
                        // lays out under the header starts at the bar and not under the fade.
                        .layout { measurable, constraints ->
                            val tail = FadeTail.roundToPx()
                            val placeable =
                                measurable.measure(
                                    constraints.copy(
                                        minHeight = constraints.minHeight + tail,
                                        maxHeight = constraints.maxHeight + tail,
                                    ),
                                )
                            layout(placeable.width, constraints.maxHeight) { placeable.place(0, 0) }
                        }
                        // Offscreen, so the mask below cuts the header and not the page under it.
                        .graphicsLayer {
                            alpha = progress
                            compositingStrategy = CompositingStrategy.Offscreen
                        }.drawWithCache {
                            val fade =
                                smoothScrimBrush(
                                    from = SonoraColors.Shade,
                                    to = SonoraColors.Shade.copy(alpha = 0f),
                                    startFraction = 1f - FadeTail.toPx() / size.height,
                                )
                            onDrawWithContent {
                                drawContent()
                                drawRect(brush = fade, blendMode = BlendMode.DstIn)
                            }
                        }.then(
                            if (glass && backdrop != null) {
                                Modifier.liquidGlassButtonBlur(backdrop, RectangleShape, minBlurRadius = 32.dp)
                            } else {
                                Modifier
                            },
                        ),
            ) {
                Box(Modifier.matchParentSize().background(if (glass) fill.copy(alpha = GLASS_TINT_ALPHA) else fill))
            }
        }
        Column(modifier = Modifier.fillMaxWidth()) {
            Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(BarHeight)
                        .then(state.barModifier)
                        // A tap on the bar must not reach the row scrolled under it.
                        .then(if (shown) Modifier.pointerInput(Unit) { detectTapGestures { } } else Modifier),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(Modifier.width(BackStart))
                val backSource = remember { MutableInteractionSource() }
                Box(
                    modifier =
                        Modifier
                            .pressScale(backSource)
                            .size(BackTouch)
                            .clickable(
                                interactionSource = backSource,
                                indication = null,
                                role = Role.Button,
                                onClick = onBack,
                            ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (chipComposed) {
                        Box(
                            Modifier
                                .size(BackChip)
                                .graphicsLayer { alpha = 1f - progress }
                                .then(
                                    when {
                                        !overPhoto -> Modifier.quietButtonSurface(backdrop)
                                        glass && backdrop != null -> Modifier.liquidGlass(backdrop, CircleShape, interactive = false)
                                        else -> Modifier.artworkControlScrim()
                                    },
                                ),
                        )
                    }
                    Icon(
                        imageVector = SonoraIcons.ArrowBackIosNew,
                        contentDescription = stringResource(Res.string.navigate_back),
                        tint = lerp(restingArrow, content, progress),
                        modifier = Modifier.size(BackArrow),
                    )
                }
                if (composed) {
                    Row(
                        modifier = Modifier.weight(1f).graphicsLayer { alpha = progress },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (pictureUrl != null) {
                            Spacer(Modifier.width(2.dp))
                            AsyncImage(
                                model = pictureUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier =
                                    Modifier
                                        .size(32.dp)
                                        .clip(if (picture == DetailHeaderPicture.Circle) CircleShape else SonoraShapes.SmallMedia),
                            )
                        }
                        Text(
                            text = title,
                            color = content,
                            style = typo().titleMedium.copy(fontWeight = FontWeight.Medium),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(start = if (pictureUrl != null) 10.dp else 2.dp, end = 10.dp),
                        )
                    }
                    if (onPlay != null) {
                        val playLabel = stringResource(if (isPlaying) Res.string.pause else Res.string.play)
                        MainIconButton(
                            icon = SonoraIcons.PlayArrowFilled,
                            contentDescription = playLabel,
                            onClick = onPlay,
                            enabled = playEnabled && shown && playCovered,
                            // It comes in after the bar has covered the big Play and goes the moment
                            // the big Play shows again.
                            modifier =
                                Modifier.graphicsLayer { alpha = playProgress },
                        ) { tint ->
                            PlayPauseIcon(
                                isPlaying = isPlaying,
                                modifier = Modifier.size(22.dp),
                                tint = tint,
                                playIcon = SonoraIcons.PlayArrowFilled,
                                pauseIcon = SonoraIcons.PauseFilled,
                                contentDescription = null,
                            )
                        }
                    }
                    // The circle is 40dp inside a 48dp target, which leaves it 16dp from the edge.
                    Spacer(Modifier.width(12.dp))
                } else {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * The round back button of a detail page on its own, in the place the [DetailHeader] keeps it, for
 * the states of the page that have no header: loading and error. Align it to the top start.
 */
@Composable
fun DetailBackButton(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val source = remember { MutableInteractionSource() }
    Column(modifier = modifier) {
        Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
        Box(
            modifier =
                Modifier
                    .padding(start = BackStart)
                    .height(BarHeight)
                    .pressScale(source)
                    .width(BackTouch)
                    .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onBack),
            contentAlignment = Alignment.Center,
        ) {
            Box(Modifier.size(BackChip).artworkControlScrim())
            Icon(
                imageVector = SonoraIcons.ArrowBackIosNew,
                contentDescription = stringResource(Res.string.navigate_back),
                tint = SonoraColors.OnArtwork,
                modifier = Modifier.size(BackArrow),
            )
        }
    }
}

/**
 * The header colour for [artwork]: the colour itself on the dark theme and a light tint of it on
 * the light theme, moved towards black or white until [content] has a contrast of 4.5:1 on it.
 *
 * With [alpha] below one the header is translucent, and the contrast is checked against the worst
 * thing that can show through: white under the dark theme, black under the light one.
 */
internal fun detailHeaderFill(
    artwork: Color,
    content: Color,
    dark: Boolean,
    alpha: Float,
): Color {
    val base = if (dark) artwork else lerp(SonoraColors.GlassLight, artwork, 0.25f)
    val limit = if (dark) SonoraColors.GlassShade else SonoraColors.GlassLight
    val behind = if (dark) SonoraColors.GlassLight else SonoraColors.GlassShade
    var step = 0
    while (step <= 20) {
        val candidate = lerp(base, limit, step / 20f)
        if (contrastRatio(content, lerp(behind, candidate, alpha)) >= MIN_TEXT_CONTRAST) return candidate
        step++
    }
    return limit
}

/** The WCAG contrast ratio of two opaque colours, from 1 to 21. */
internal fun contrastRatio(
    a: Color,
    b: Color,
): Float {
    val la = a.luminance()
    val lb = b.luminance()
    return (maxOf(la, lb) + 0.05f) / (minOf(la, lb) + 0.05f)
}
