package app.vanshajpahwa.sonora.ui.screen.player

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.sonora.expect.ui.toImageBitmap
import app.vanshajpahwa.sonora.extension.KeepScreenOn
import app.vanshajpahwa.sonora.extension.toClearColor
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.app_name
import app.vanshajpahwa.sonora.resources.big_controls_no_connection
import app.vanshajpahwa.sonora.resources.big_controls_no_connection_text
import app.vanshajpahwa.sonora.resources.big_controls_resume
import app.vanshajpahwa.sonora.resources.big_controls_start
import app.vanshajpahwa.sonora.resources.close
import app.vanshajpahwa.sonora.resources.downloaded
import app.vanshajpahwa.sonora.resources.favorite
import app.vanshajpahwa.sonora.resources.loading
import app.vanshajpahwa.sonora.resources.mono
import app.vanshajpahwa.sonora.resources.now_playing_sign_paused
import app.vanshajpahwa.sonora.resources.pause
import app.vanshajpahwa.sonora.resources.play
import app.vanshajpahwa.sonora.resources.skip_next
import app.vanshajpahwa.sonora.resources.skip_previous
import app.vanshajpahwa.sonora.ui.component.ArtworkColors
import app.vanshajpahwa.sonora.ui.component.SonoraSpinner
import app.vanshajpahwa.sonora.ui.icon.Close
import app.vanshajpahwa.sonora.ui.icon.Download
import app.vanshajpahwa.sonora.ui.icon.Favorite
import app.vanshajpahwa.sonora.ui.icon.PauseFilled
import app.vanshajpahwa.sonora.ui.icon.PlayArrowFilled
import app.vanshajpahwa.sonora.ui.icon.SkipNextFilled
import app.vanshajpahwa.sonora.ui.icon.SkipPreviousFilled
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.icon.WifiOff
import app.vanshajpahwa.sonora.ui.theme.SonoraColors
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.bigTextStyle
import app.vanshajpahwa.sonora.ui.theme.bigTitleStyle
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.BigControlsChoices
import app.vanshajpahwa.sonora.viewModel.BigControlsPhase
import app.vanshajpahwa.sonora.viewModel.BigControlsState
import app.vanshajpahwa.sonora.viewModel.BigControlsViewModel
import coil3.SingletonImageLoader
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import com.kmpalette.rememberPaletteState
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeSource

private val PanelGap = 10.dp
private val CloseSize = 64.dp
private val SecondTapLimit = 300.milliseconds

/** White on this luminance has a contrast of 7:1. */
private const val MAX_PANEL_LUMINANCE = 1.05f / 7f - 0.05f

/** Anything darker is lost on the black page. */
private const val MIN_PANEL_LUMINANCE = 0.035f

/** The colour of a cover, made dark enough for white signs and light enough to see on black. */
internal fun bigPanelColor(cover: Color): Color {
    var color = cover.copy(alpha = 1f)
    while (color.luminance() > MAX_PANEL_LUMINANCE) {
        color = Color(color.red * 0.94f, color.green * 0.94f, color.blue * 0.94f)
    }
    // Scaled first, which keeps the hue, and only then mixed with white, which washes it out.
    while (color.luminance() < MIN_PANEL_LUMINANCE && maxOf(color.red, color.green, color.blue) in 0.05f..0.9f) {
        color = Color(color.red * 1.06f, color.green * 1.06f, color.blue * 1.06f)
    }
    // The share grows from a fixed colour: near black, a small step rounds back to the same colour.
    val scaled = color
    var white = 0f
    while (color.luminance() < MIN_PANEL_LUMINANCE) {
        white += 0.02f
        color = lerp(scaled, SonoraColors.OnArtwork, white)
    }
    return color
}

/**
 * The player as a few very large buttons on black, for hands that are wet, gloved or moving. The
 * panels keep their place and size whatever plays, so they can be hit without looking.
 */
@Composable
fun BigControlsScreen(
    onClose: () -> Unit,
    viewModel: BigControlsViewModel = koinViewModel(),
) {
    KeepScreenOn()
    val state by viewModel.state.collectAsStateWithLifecycle()
    Box(Modifier.fillMaxSize().background(SonoraColors.Shade)) {
        val shown = state ?: return@Box
        val choices = if (shown.phase == BigControlsPhase.Nothing) viewModel.choices.collectAsStateWithLifecycle().value else null
        BoxWithConstraints(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout))
                .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
        ) {
            val sideways = maxWidth > maxHeight
            // One line of title where two would leave too little for the panels.
            val titleRoom = maxHeight * (if (sideways) 0.42f else 0.34f)
            val lineHeights =
                with(LocalDensity.current) { lineHeight(bigTitleStyle()) to lineHeight(bigTextStyle()) }
            val titleLines = if (lineHeights.first * 2 + lineHeights.second <= titleRoom) 2 else 1
            val titleHeight = lineHeights.first * titleLines + lineHeights.second
            if (sideways) {
                Column(Modifier.fillMaxSize()) {
                    Row(
                        Modifier.fillMaxWidth().height(maxOf(titleHeight, CloseSize)),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TitleBlock(shown, titleLines, Modifier.weight(1f).padding(start = 12.dp, end = 16.dp))
                        if (shown.phase != BigControlsPhase.Playing && shown.phase != BigControlsPhase.Nothing) {
                            StatusLabel(shown.phase, Modifier.padding(end = 16.dp))
                        }
                        CloseButton(onClose)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PanelGap)) {
                        if (shown.phase == BigControlsPhase.Nothing) {
                            StartPanels(choices, viewModel) { Modifier.weight(1f).fillMaxHeight() }
                        } else {
                            PreviousPanel(shown, viewModel::previous, Modifier.weight(1f).fillMaxHeight())
                            PlayPanel(shown, viewModel::playPause, Modifier.weight(1.5f).fillMaxHeight())
                            NextPanel(shown, viewModel::next, Modifier.weight(1f).fillMaxHeight())
                        }
                    }
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    Row(Modifier.fillMaxWidth().height(CloseSize), verticalAlignment = Alignment.CenterVertically) {
                        StatusLabel(shown.phase, Modifier.weight(1f).padding(start = 12.dp, end = 12.dp))
                        CloseButton(onClose)
                    }
                    Spacer(Modifier.height(8.dp))
                    TitleBlock(shown, titleLines, Modifier.fillMaxWidth().height(titleHeight).padding(horizontal = 12.dp))
                    Spacer(Modifier.height(14.dp))
                    Column(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(PanelGap)) {
                        if (shown.phase == BigControlsPhase.Nothing) {
                            StartPanels(choices, viewModel) { Modifier.weight(1f).fillMaxWidth() }
                        } else {
                            PlayPanel(shown, viewModel::playPause, Modifier.weight(1.9f).fillMaxWidth())
                            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(PanelGap)) {
                                PreviousPanel(shown, viewModel::previous, Modifier.weight(1f).fillMaxHeight())
                                NextPanel(shown, viewModel::next, Modifier.weight(1f).fillMaxHeight())
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusLabel(
    phase: BigControlsPhase,
    modifier: Modifier = Modifier,
) {
    Box(modifier) {
        when (phase) {
            BigControlsPhase.NoConnection ->
                Icon(
                    imageVector = SonoraIcons.WifiOff,
                    contentDescription = null,
                    tint = SonoraColors.OnArtworkMuted,
                    modifier = Modifier.size(24.dp),
                )
            BigControlsPhase.Paused, BigControlsPhase.Loading ->
                Text(
                    text =
                        stringResource(
                            if (phase == BigControlsPhase.Paused) Res.string.now_playing_sign_paused else Res.string.loading,
                        ),
                    style = typo().bodyMedium,
                    color = SonoraColors.OnArtworkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            else ->
                // The bars start 10dp into the drawable, and belong on the line of the title.
                Icon(
                    painter = painterResource(Res.drawable.mono),
                    contentDescription = stringResource(Res.string.app_name),
                    tint = SonoraColors.OnArtworkMuted,
                    modifier = Modifier.offset(x = (-10).dp).size(48.dp),
                )
        }
    }
}

/** Android enlarges small text more than large text, and a line of text grows with its letters. */
private fun Density.lineHeight(style: TextStyle): Dp = style.fontSize.toDp() * (style.lineHeight.value / style.fontSize.value)

@Composable
private fun TitleBlock(
    state: BigControlsState,
    titleLines: Int,
    modifier: Modifier = Modifier,
) {
    val title =
        when (state.phase) {
            BigControlsPhase.NoConnection -> stringResource(Res.string.big_controls_no_connection)
            BigControlsPhase.Nothing -> stringResource(Res.string.big_controls_start)
            else -> state.title
        }
    val below =
        when (state.phase) {
            BigControlsPhase.NoConnection -> stringResource(Res.string.big_controls_no_connection_text)
            BigControlsPhase.Nothing -> ""
            else -> state.artist
        }
    Column(
        modifier.semantics(mergeDescendants = true) {
            heading()
            liveRegion = LiveRegionMode.Polite
        },
        verticalArrangement = Arrangement.Bottom,
    ) {
        Text(
            text = title,
            style = bigTitleStyle(),
            color = SonoraColors.OnArtwork,
            maxLines = titleLines,
            overflow = TextOverflow.Ellipsis,
        )
        if (below.isNotEmpty()) {
            Text(
                text = below,
                style = bigTextStyle(),
                color = SonoraColors.OnArtworkMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                // Some scripts and accents make a title taller, which would cut this line off below.
                modifier = Modifier.wrapContentHeight(Alignment.Top, unbounded = true),
            )
        }
    }
}

/** A tap with a short vibration, deaf to a second tap that follows at once. */
@Composable
private fun Modifier.bigTap(
    shape: Shape,
    enabled: Boolean = true,
    onTap: () -> Unit,
): Modifier {
    val haptics = LocalHapticFeedback.current
    val source = remember { MutableInteractionSource() }
    var last by remember { mutableStateOf<TimeSource.Monotonic.ValueTimeMark?>(null) }
    return clip(shape).clickable(source, ripple(color = SonoraColors.OnArtwork), enabled = enabled, role = Role.Button) {
        if (last.let { it != null && it.elapsedNow() < SecondTapLimit }) return@clickable
        last = TimeSource.Monotonic.markNow()
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        onTap()
    }
}

@Composable
private fun CloseButton(onClose: () -> Unit) {
    val label = stringResource(Res.string.close)
    Box(
        Modifier
            .size(CloseSize)
            .bigTap(CircleShape, onTap = onClose)
            .background(SonoraColors.BigPanel)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(SonoraIcons.Close, contentDescription = null, tint = SonoraColors.OnArtwork, modifier = Modifier.size(28.dp))
    }
}

@Composable
private fun PlayPanel(
    state: BigControlsState,
    onTap: () -> Unit,
    modifier: Modifier,
) {
    val isPlaying = state.phase == BigControlsPhase.Playing
    val isWaiting = state.phase == BigControlsPhase.Loading || state.phase == BigControlsPhase.NoConnection
    val cover = rememberCoverColor(state.cover)
    val color by animateColorAsState(if (isPlaying) cover else SonoraColors.BigPanelIdle, tween(120), label = "BigPanel")
    val label = stringResource(if (isPlaying || isWaiting) Res.string.pause else Res.string.play)
    val spokenState =
        when (state.phase) {
            BigControlsPhase.Paused -> stringResource(Res.string.now_playing_sign_paused)
            BigControlsPhase.Loading -> stringResource(Res.string.loading)
            BigControlsPhase.NoConnection -> stringResource(Res.string.big_controls_no_connection)
            else -> null
        }
    BoxWithConstraints(
        modifier
            .bigTap(SonoraShapes.BigPanel, onTap = onTap)
            .background(color)
            .semantics {
                contentDescription = label
                if (spokenState != null) stateDescription = spokenState
            },
        contentAlignment = Alignment.Center,
    ) {
        val room = min(maxWidth, maxHeight)
        if (isWaiting) {
            SonoraSpinner(size = min(room * 0.45f, 160.dp), strokeWidth = 8.dp, color = SonoraColors.OnArtwork)
        } else {
            Icon(
                imageVector = if (isPlaying) SonoraIcons.PauseFilled else SonoraIcons.PlayArrowFilled,
                contentDescription = null,
                tint = SonoraColors.OnArtwork,
                modifier = Modifier.size(min(room * 0.5f, 180.dp)),
            )
        }
    }
}

@Composable
private fun PreviousPanel(
    state: BigControlsState,
    onTap: () -> Unit,
    modifier: Modifier,
) = SkipPanel(SonoraIcons.SkipPreviousFilled, stringResource(Res.string.skip_previous), state.hasPrevious, onTap, modifier)

@Composable
private fun NextPanel(
    state: BigControlsState,
    onTap: () -> Unit,
    modifier: Modifier,
) = SkipPanel(SonoraIcons.SkipNextFilled, stringResource(Res.string.skip_next), state.hasNext, onTap, modifier)

@Composable
private fun SkipPanel(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onTap: () -> Unit,
    modifier: Modifier,
) {
    BoxWithConstraints(
        modifier
            .bigTap(SonoraShapes.BigPanel, enabled = enabled, onTap = onTap)
            .background(SonoraColors.BigPanel)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = SonoraColors.OnArtwork.copy(alpha = if (enabled) 1f else 0.35f),
            modifier = Modifier.size(min(min(maxWidth, maxHeight) * 0.42f, 96.dp)),
        )
    }
}

@Composable
private fun StartPanels(
    choices: BigControlsChoices?,
    viewModel: BigControlsViewModel,
    panel: () -> Modifier,
) {
    if (choices == null) return
    if (choices.resume.isNotEmpty()) {
        StartPanel(
            icon = SonoraIcons.PlayArrowFilled,
            text = stringResource(Res.string.big_controls_resume),
            color = rememberCoverColor(choices.resume.first().thumbnails),
            onTap = viewModel::resume,
            modifier = panel(),
        )
    }
    if (choices.favourites.isNotEmpty()) {
        StartPanel(SonoraIcons.Favorite, stringResource(Res.string.favorite), SonoraColors.BigPanel, viewModel::playFavourites, panel())
    }
    if (choices.downloaded.isNotEmpty()) {
        StartPanel(SonoraIcons.Download, stringResource(Res.string.downloaded), SonoraColors.BigPanel, viewModel::playDownloaded, panel())
    }
}

@Composable
private fun StartPanel(
    icon: ImageVector,
    text: String,
    color: Color,
    onTap: () -> Unit,
    modifier: Modifier,
) {
    Row(
        modifier
            .bigTap(SonoraShapes.BigPanel, onTap = onTap)
            .background(color)
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = SonoraColors.OnArtwork, modifier = Modifier.size(40.dp))
        Spacer(Modifier.width(20.dp))
        Text(
            text = text,
            style = typo().titleLarge,
            color = SonoraColors.OnArtwork,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** The panel colour for a cover. The colour before it stays until the new one is known. */
@Composable
private fun rememberCoverColor(url: String?): Color {
    val context = LocalPlatformContext.current
    val palette = rememberPaletteState()
    // A key of its own: other pages keep a different colour for the same cover.
    val key = url?.let { "panel:$it" }
    var cover by remember { mutableStateOf(key?.let { ArtworkColors[it] }) }
    LaunchedEffect(url) {
        val known = key?.let { ArtworkColors[it] }
        cover =
            if (url == null || key == null || known != null) {
                known
            } else {
                val request =
                    ImageRequest
                        .Builder(context)
                        .data(url)
                        .diskCacheKey(url)
                        .size(COVER_PX)
                        .build()
                (SingletonImageLoader.get(context).execute(request) as? SuccessResult)?.let {
                    palette.generate(it.image.toImageBitmap())
                    palette.palette.toClearColor().also { color -> ArtworkColors[key] = color }
                }
            }
    }
    return remember(cover) { cover?.takeIf { it.alpha > 0f }?.let(::bigPanelColor) ?: SonoraColors.BigPanelIdle }
}

private const val COVER_PX = 256
