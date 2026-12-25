package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.sonora.Platform
import app.vanshajpahwa.sonora.expect.isMotionReduced
import app.vanshajpahwa.sonora.expect.ui.isLiquidGlassSupported
import app.vanshajpahwa.sonora.expect.ui.layerBackdrop
import app.vanshajpahwa.sonora.expect.ui.rememberBackdrop
import app.vanshajpahwa.sonora.expect.ui.toImageBitmap
import app.vanshajpahwa.sonora.extension.getColorFromPalette
import app.vanshajpahwa.sonora.extension.getScreenSizeInfo
import app.vanshajpahwa.sonora.getPlatform
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.app_name
import app.vanshajpahwa.sonora.resources.appearance_preview_caption
import app.vanshajpahwa.sonora.ui.component.CircularSeekArtwork
import app.vanshajpahwa.sonora.ui.component.PinnedBarFade
import app.vanshajpahwa.sonora.ui.component.WaveformTrack
import app.vanshajpahwa.sonora.ui.component.fadeInTop
import app.vanshajpahwa.sonora.ui.component.glassPageCardFill
import app.vanshajpahwa.sonora.ui.component.liquidGlass
import app.vanshajpahwa.sonora.ui.component.rememberHolderPainter
import app.vanshajpahwa.sonora.ui.theme.LocalIsDarkTheme
import app.vanshajpahwa.sonora.ui.theme.LocalReduceMotion
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.kmpalette.rememberPaletteState
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource

/** The space the settings app bar takes above the page content. */
private val AppBarHeight = 64.dp
private val PreviewArtworkSize = 56.dp
private val PreviewGlassShape = RoundedCornerShape(12.dp)
private val PlayerPreviewArtworkSize = 152.dp

/** Where the ring and the seek bar stand when no position is known. */
private const val IDLE_PROGRESS = 0.45f
private const val IDLE_SEED = 20260806L

/**
 * Whether the window is tall enough to keep the preview in place above the list. On a short window,
 * a phone on its side for one, a fixed preview would leave too little room for the rows, so it
 * scrolls with them instead.
 */
@Composable
internal fun appearancePreviewFits(): Boolean = getScreenSizeInfo().hDP >= 480

/** [SettingsAppearancePreview] placed under the app bar, for a parent that keeps it out of the list. */
@Composable
internal fun PinnedAppearancePreview(
    innerPadding: PaddingValues,
    sharedViewModel: SharedViewModel,
    translucentCards: Boolean,
) {
    val direction = LocalLayoutDirection.current
    SettingsAppearancePreview(
        sharedViewModel = sharedViewModel,
        translucentCards = translucentCards,
        modifier =
            Modifier.padding(
                start = innerPadding.calculateStartPadding(direction) + 16.dp,
                top = innerPadding.calculateTopPadding() + AppBarHeight,
                end = innerPadding.calculateEndPadding(direction) + 16.dp,
            ),
    )
}

/** These insets without the top one, for the list that starts under [PinnedAppearancePreview]. */
@Composable
internal fun PaddingValues.belowPinnedPreview(): PaddingValues {
    val direction = LocalLayoutDirection.current
    return PaddingValues(
        start = calculateStartPadding(direction),
        end = calculateEndPadding(direction),
        bottom = calculateBottomPadding(),
    )
}

/**
 * A small picture of the player with the current song, drawn from the appearance settings as they
 * are stored, so each pick on the page shows here at once. Theme, accent and typeface reach it
 * through the app theme. It is only for looking at: it takes no touches and says nothing to a
 * screen reader beyond its caption.
 *
 * The glass panel samples a backdrop that belongs to this card alone, and sits beside the layer it
 * samples, never inside it.
 */
@Composable
internal fun SettingsAppearancePreview(
    sharedViewModel: SharedViewModel,
    translucentCards: Boolean,
    modifier: Modifier = Modifier,
) {
    val screenData by sharedViewModel.nowPlayingScreenData.collectAsStateWithLifecycle()
    val artworkStyle by remember(sharedViewModel) { sharedViewModel.getPlayerArtworkStyle() }
        .collectAsStateWithLifecycle(DataStoreManager.ARTWORK_STYLE_RING)
    val seekBarStyle by remember(sharedViewModel) { sharedViewModel.getSeekBarStyle() }
        .collectAsStateWithLifecycle(DataStoreManager.SEEK_BAR_WAVES)
    val blurredBackdrop by remember(sharedViewModel) { sharedViewModel.getBlurredPlayerBackdrop() }
        .collectAsStateWithLifecycle(false)
    val spinArtwork by remember(sharedViewModel) { sharedViewModel.getSpinArtwork().map { it == DataStoreManager.TRUE } }
        .collectAsStateWithLifecycle(false)
    val liquidGlass by remember(sharedViewModel) { sharedViewModel.getEnableLiquidGlass().map { it == DataStoreManager.TRUE } }
        .collectAsStateWithLifecycle(false)

    val artworkUrl = screenData.thumbnailURL?.takeIf { it.isNotBlank() }
    val title = screenData.nowPlayingTitle.ifBlank { stringResource(Res.string.app_name) }
    val artist = screenData.artistName

    var artwork by remember(artworkUrl) { mutableStateOf<ImageBitmap?>(null) }
    val paletteState = rememberPaletteState()
    LaunchedEffect(artwork) {
        artwork?.let { paletteState.generate(it) }
    }

    val cardColor = if (translucentCards) glassPageCardFill() else MaterialTheme.colorScheme.surfaceContainer
    val picked = if (artwork != null) paletteState.palette?.getColorFromPalette() else null

    val glassSupported = remember { getPlatform() == Platform.Android && isLiquidGlassSupported() }
    val backdrop = rememberBackdrop(MaterialTheme.colorScheme.background)
    val useRing = artworkStyle == DataStoreManager.ARTWORK_STYLE_RING
    // The player also waits for playback before it turns the disc. Here the disc turns whenever the
    // setting is on, so the switch can be judged with the music paused.
    val spinning = spinArtwork && useRing && !LocalReduceMotion.current && !isMotionReduced()

    Column(
        modifier = modifier.fillMaxWidth().padding(bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(SonoraShapes.Container)
                    .clearAndSetSemantics { },
        ) {
            Box(
                modifier =
                    Modifier
                        .matchParentSize()
                        .then(if (liquidGlass && glassSupported) Modifier.layerBackdrop(backdrop) else Modifier)
                        .background(cardColor),
            ) {
                PreviewBackground(artwork = artwork, blurred = blurredBackdrop, picked = picked)
            }
            if (liquidGlass) {
                Box(
                    modifier =
                        Modifier
                            .matchParentSize()
                            .padding(6.dp)
                            .then(
                                if (glassSupported) {
                                    Modifier.liquidGlass(backdrop, PreviewGlassShape, interactive = false)
                                } else {
                                    Modifier.clip(PreviewGlassShape).background(glassPageCardFill())
                                },
                            ),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PreviewArtwork(
                    sharedViewModel = sharedViewModel,
                    url = artworkUrl,
                    useRing = useRing,
                    spinning = spinning,
                    onLoaded = { artwork = it },
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = typo().titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (artist.isNotBlank()) {
                        Text(
                            text = artist,
                            style = typo().bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    PreviewSeekBar(
                        sharedViewModel = sharedViewModel,
                        waves = seekBarStyle != DataStoreManager.SEEK_BAR_LINE,
                    )
                }
            }
        }
        Text(
            text = stringResource(Res.string.appearance_preview_caption),
            style = typo().bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

/** What is behind the preview: the artwork out of focus, or a wash of its colour. */
@Composable
private fun PreviewBackground(
    artwork: ImageBitmap?,
    blurred: Boolean,
    picked: Color?,
) {
    val scrimColor = MaterialTheme.colorScheme.surfaceContainer
    // The wash is laid over the card, strong on the dark theme and light on the light one, so the
    // text keeps the theme's own colours. A pale pick is darkened first on the dark theme.
    val wash by animateColorAsState(
        targetValue =
            if (picked == null) {
                scrimColor.copy(alpha = 0f)
            } else if (LocalIsDarkTheme.current) {
                (if (picked.luminance() > 0.35f) lerp(picked, Color.Black, 0.5f) else picked).copy(alpha = 0.8f)
            } else {
                picked.copy(alpha = 0.3f)
            },
        label = "appearancePreviewWash",
    )
    if (blurred && artwork != null) {
        Image(
            bitmap = artwork,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().blur(24.dp),
        )
        // Keeps the text readable over any artwork, and where blur is not available.
        Box(Modifier.fillMaxSize().background(scrimColor.copy(alpha = 0.6f)))
    } else {
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.linearGradient(listOf(wash, wash.copy(alpha = 0f)))),
        )
    }
}

/**
 * The artwork and the seek bar at a size where the shape, the ring, the spin and the backdrop can be
 * judged, above the rows that choose them. Drawn from the stored settings, and only for looking at.
 */
@Composable
internal fun SettingsPlayerPreview(
    sharedViewModel: SharedViewModel,
    artworkStyle: String,
    spinArtwork: Boolean,
    seekBarStyle: String,
    blurredBackdrop: Boolean,
    modifier: Modifier = Modifier,
) {
    val screenData by sharedViewModel.nowPlayingScreenData.collectAsStateWithLifecycle()
    val artworkUrl = screenData.thumbnailURL?.takeIf { it.isNotBlank() }
    var artwork by remember(artworkUrl) { mutableStateOf<ImageBitmap?>(null) }
    val paletteState = rememberPaletteState()
    LaunchedEffect(artwork) {
        artwork?.let { paletteState.generate(it) }
    }
    val useRing = artworkStyle == DataStoreManager.ARTWORK_STYLE_RING
    Box(modifier = modifier.fillMaxWidth().clearAndSetSemantics { }) {
        Box(Modifier.matchParentSize()) {
            PreviewBackground(
                artwork = artwork,
                blurred = blurredBackdrop,
                picked = if (artwork != null) paletteState.palette?.getColorFromPalette() else null,
            )
        }
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            PreviewArtwork(
                sharedViewModel = sharedViewModel,
                url = artworkUrl,
                useRing = useRing,
                spinning = spinArtwork && useRing && !LocalReduceMotion.current && !isMotionReduced(),
                onLoaded = { artwork = it },
                size = PlayerPreviewArtworkSize,
            )
            Spacer(Modifier.height(16.dp))
            PreviewSeekBar(
                sharedViewModel = sharedViewModel,
                waves = seekBarStyle != DataStoreManager.SEEK_BAR_LINE,
                maxWidth = 240.dp,
                height = 28.dp,
                barCount = 44,
            )
        }
    }
}

/** How far the current song has played, 0 to 1, or a fixed sample position when that is unknown. */
@Composable
private fun previewProgress(sharedViewModel: SharedViewModel): Float {
    val timeline by sharedViewModel.timeline.collectAsStateWithLifecycle()
    return if (timeline.total > 0L && timeline.current >= 0L) {
        (timeline.current.toFloat() / timeline.total.toFloat()).coerceIn(0f, 1f)
    } else {
        IDLE_PROGRESS
    }
}

@Composable
private fun PreviewArtwork(
    sharedViewModel: SharedViewModel,
    url: String?,
    useRing: Boolean,
    spinning: Boolean,
    onLoaded: (ImageBitmap) -> Unit,
    size: Dp = PreviewArtworkSize,
) {
    if (useRing) {
        val accent = MaterialTheme.colorScheme.primary
        CircularSeekArtwork(
            progress = previewProgress(sharedViewModel),
            modifier = Modifier.size(size),
            activeColor = accent,
            trackColor = accent.copy(alpha = 0.26f),
            ringWidth = if (size > PreviewArtworkSize) 4.dp else 2.5.dp,
            ringInset = if (size > PreviewArtworkSize) 10.dp else 5.dp,
            spinning = spinning,
        ) {
            PreviewArtworkImage(url = url, onLoaded = onLoaded, modifier = Modifier.fillMaxSize())
        }
    } else {
        PreviewArtworkImage(
            url = url,
            onLoaded = onLoaded,
            modifier = Modifier.size(size).clip(SonoraShapes.Media),
        )
    }
}

/** The song's artwork, or the holder picture when there is no song. */
@Composable
private fun PreviewArtworkImage(
    url: String?,
    onLoaded: (ImageBitmap) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (url == null) {
        Image(
            painter = rememberHolderPainter(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
        return
    }
    val context = LocalPlatformContext.current
    // The player's own request, so the picture comes from the same cache entry.
    val request =
        remember(url, context) {
            ImageRequest
                .Builder(context)
                .data(url)
                .diskCachePolicy(CachePolicy.ENABLED)
                .diskCacheKey(url + "BIGGER")
                .crossfade(300)
                .build()
        }
    AsyncImage(
        model = request,
        contentDescription = null,
        onSuccess = { onLoaded(it.result.image.toImageBitmap()) },
        contentScale = ContentScale.Crop,
        placeholder = rememberHolderPainter(),
        error = rememberHolderPainter(),
        modifier = modifier,
    )
}

@Composable
private fun PreviewSeekBar(
    sharedViewModel: SharedViewModel,
    waves: Boolean,
    maxWidth: Dp = 140.dp,
    height: Dp = 18.dp,
    barCount: Int = 26,
) {
    val timeline by sharedViewModel.timeline.collectAsStateWithLifecycle()
    val progress = previewProgress(sharedViewModel)
    val accent = MaterialTheme.colorScheme.primary
    if (waves) {
        WaveformTrack(
            progress = progress,
            // The player seeds the bars with the track length, so these are the same bars.
            seed = timeline.total.takeIf { it > 0L } ?: IDLE_SEED,
            modifier = Modifier.widthIn(max = maxWidth).fillMaxWidth().height(height),
            playedColor = accent,
            unplayedColor = accent.copy(alpha = 0.26f),
            barCount = barCount,
            barWidth = 2.dp,
        )
    } else {
        Box(
            modifier = Modifier.widthIn(max = maxWidth).fillMaxWidth().height(height),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(SonoraShapes.Capsule)
                    .background(accent.copy(alpha = 0.26f)),
            )
            Box(
                Modifier
                    .fillMaxWidth(progress)
                    .height(4.dp)
                    .clip(SonoraShapes.Capsule)
                    .background(accent),
            )
        }
    }
}

/**
 * The settings list with the preview held above it when [pinned]. The list starts under the
 * preview and clips there, so no row is ever drawn behind it, and once [listScrolled] its rows
 * fade out toward the preview so they are not cut in a line.
 */
@Composable
internal fun WithPinnedAppearancePreview(
    pinned: Boolean,
    innerPadding: PaddingValues,
    sharedViewModel: SharedViewModel,
    translucentCards: Boolean,
    listScrolled: () -> Boolean,
    list: @Composable () -> Unit,
) {
    Column {
        if (pinned) {
            PinnedAppearancePreview(innerPadding, sharedViewModel, translucentCards)
        }
        val fade by animateDpAsState(
            if (pinned && listScrolled()) PinnedBarFade else 0.dp,
            label = "pinned_preview_fade",
        )
        Box(Modifier.fadeInTop { fade }) { list() }
    }
}
