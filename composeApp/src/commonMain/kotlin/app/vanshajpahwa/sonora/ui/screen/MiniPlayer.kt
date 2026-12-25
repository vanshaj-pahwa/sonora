package app.vanshajpahwa.sonora.ui.screen

import app.vanshajpahwa.common.MERGING_DATA_TYPE
import app.vanshajpahwa.domain.utils.toSongEntity
import androidx.navigation.NavController
import androidx.compose.animation.Animatable
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.MarqueeAnimationMode
import app.vanshajpahwa.sonora.ui.component.titleMarquee
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.kmpalette.rememberPaletteState
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.utils.connectArtists
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.sonora.Platform
import app.vanshajpahwa.sonora.expect.toggleMiniPlayer
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.expect.ui.toImageBitmap
import app.vanshajpahwa.sonora.extension.formatDuration
import app.vanshajpahwa.sonora.extension.getColorFromPalette
import app.vanshajpahwa.sonora.extension.hsvToColor
import app.vanshajpahwa.sonora.extension.toResizedBitmap
import app.vanshajpahwa.sonora.getPlatform
import app.vanshajpahwa.sonora.ui.component.SonoraSpinner
import app.vanshajpahwa.sonora.ui.component.songClickable
import app.vanshajpahwa.sonora.ui.component.ExplicitBadge
import app.vanshajpahwa.sonora.ui.component.ArtworkGlow
import app.vanshajpahwa.sonora.ui.component.ArtworkColors
import app.vanshajpahwa.sonora.ui.component.HeartCheckBox
import app.vanshajpahwa.sonora.ui.component.PlayPauseButton
import app.vanshajpahwa.sonora.ui.component.PlainIconButton
import app.vanshajpahwa.sonora.ui.component.SonoraProgressBar
import app.vanshajpahwa.sonora.ui.component.SonoraSlider
import app.vanshajpahwa.sonora.ui.component.miniPlayerArtworkSource
import app.vanshajpahwa.sonora.ui.component.PlayerControlLayout
import app.vanshajpahwa.sonora.ui.component.QueueBottomSheet
import app.vanshajpahwa.sonora.ui.component.followLuminance
import app.vanshajpahwa.sonora.ui.component.liquidGlass
import app.vanshajpahwa.sonora.ui.component.rememberHolderPainter
import app.vanshajpahwa.sonora.ui.icon.Close
import app.vanshajpahwa.sonora.ui.icon.OpenInNew
import app.vanshajpahwa.sonora.ui.icon.QueueMusic
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.icon.SkipNext
import app.vanshajpahwa.sonora.ui.icon.VolumeOff
import app.vanshajpahwa.sonora.ui.icon.VolumeUp
import app.vanshajpahwa.sonora.ui.theme.LocalIsDarkTheme
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import app.vanshajpahwa.sonora.viewModel.UIEvent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.skip_next
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.time.Duration.Companion.seconds
import app.vanshajpahwa.sonora.ui.theme.SonoraColors

private const val TAG = "MiniPlayer"

/** How many places the played line has: under a pixel each on a phone, and at most a few a second. */
private const val PROGRESS_STEPS = 1000f
private const val PROGRESS_JUMP = 0.02f

/**
 * One width for every control in the mini player row, and one gap between them.
 *
 * The row is a rhythm, not four separate buttons, so the thing that has to be constant is the step
 * from one centre to the next. That is box plus gap, which only stays even if the box does.
 */
private val MINI_CONTROL_BOX = 40.dp
private val MINI_CONTROL_ICON = 20.dp
private val MINI_CONTROL_GAP = 8.dp

/**
 * How much of the artwork colour reaches the bar.
 *
 * Enough to tell one track from another at a glance, not enough to become the brightest surface on
 * the screen or to make white text work for its legibility.
 */
private const val MINI_TINT_STRENGTH = 0.20f

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MiniPlayer(
    modifier: Modifier,
    backdrop: PlatformBackdrop,
    sharedViewModel: SharedViewModel = koinInject(),
    onClose: () -> Unit,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    navController: NavController? = null,
) {
    val isLiquidGlassEnabled by sharedViewModel.getEnableLiquidGlass().collectAsStateWithLifecycle(DataStoreManager.FALSE)
    val isTranslucentMiniPlayer by sharedViewModel
        .getTranslucentMiniPlayer()
        .collectAsStateWithLifecycle(DataStoreManager.FALSE)
    val controllerState by sharedViewModel.controllerState.collectAsStateWithLifecycle()
    val timelineState by sharedViewModel.timeline.collectAsStateWithLifecycle()

    val layer = rememberGraphicsLayer()
    val luminanceAnimation = remember { Animatable(0f) }

    val isDarkTheme = LocalIsDarkTheme.current
    val textColor by animateColorAsState(
        // With liquid glass the surface follows the theme (light = frosted white → black text);
        // without it, the surface is the artwork colour, so follow the backdrop luminance.
        targetValue =
            if (isLiquidGlassEnabled == DataStoreManager.TRUE) {
                if (isDarkTheme) SonoraColors.OnArtwork else SonoraColors.Shade
            } else if (luminanceAnimation.value > 0.6f) {
                SonoraColors.Shade
            } else {
                SonoraColors.OnArtwork
            },
        label = "MiniPlayerTextColor",
        animationSpec = tween(500),
    )

    LaunchedEffect(layer, isLiquidGlassEnabled) {
        val buffer = IntArray(25)
        while (isActive && isLiquidGlassEnabled == DataStoreManager.TRUE) {
            try {
                withContext(Dispatchers.Main) {
                    val imageBitmap = layer.toImageBitmap()
                    val thumbnail = imageBitmap.toResizedBitmap(5, 5)
                    thumbnail.readPixels(buffer)
                }
            } catch (e: Exception) {
                Logger.e(TAG, "Error getting pixels from layer: ${e.message}")
            }
            val averageLuminance =
                (0 until 25).sumOf { index ->
                    val color = buffer.get(index)
                    val r = (color shr 16 and 0xFF) / 255f
                    val g = (color shr 8 and 0xFF) / 255f
                    val b = (color and 0xFF) / 255f
                    0.2126 * r + 0.7152 * g + 0.0722 * b
                } / 25
            luminanceAnimation.followLuminance(averageLuminance.toFloat())
            delay(1.seconds)
        }
    }

    val (songEntity, setSongEntity) =
        remember {
            mutableStateOf<SongEntity?>(null)
        }
    val (liked, setLiked) =
        remember {
            mutableStateOf(false)
        }
    val (isPlaying, setIsPlaying) =
        remember {
            mutableStateOf(false)
        }
    val (progress, setProgress) =
        remember {
            mutableFloatStateOf(0f)
        }
    val (isCrossfading, setIsCrossfading) =
        remember {
            mutableStateOf(false)
        }

    val coroutineScope = rememberCoroutineScope()

    // Only a jump is animated. The position arrives ten times a second, and an animation started for
    // each one never ends, which redraws the glass under the bar on every frame.
    val shownProgress = remember { Animatable(0f) }
    val animatedProgress by shownProgress.asState()
    LaunchedEffect(progress) {
        if (abs(progress - shownProgress.value) > PROGRESS_JUMP) {
            shownProgress.animateTo(progress, ProgressIndicatorDefaults.ProgressAnimationSpec)
        } else {
            shownProgress.snapTo(progress)
        }
    }

    // Palette state
    val paletteState = rememberPaletteState()
    val background =
        remember {
            Animatable(SonoraColors.ArtworkTrack)
        }

    val offsetX = remember { Animatable(initialValue = 0f) }
    val offsetY = remember { Animatable(0f) }

    var loading by rememberSaveable {
        mutableStateOf(true)
    }

    // The cover on show and the url it came from.
    var cover by remember {
        mutableStateOf<Pair<String, ImageBitmap>?>(null)
    }

    LaunchedEffect(cover) {
        val (url, image) = cover ?: return@LaunchedEffect
        val color =
            ArtworkColors[url] ?: run {
                paletteState.generate(image)
                paletteState.palette.getColorFromPalette().also { ArtworkColors[url] = it }
            }
        ArtworkGlow.update(color)
        background.animateTo(color)
    }

    LaunchedEffect(key1 = true) {
        val job1 =
            launch {
                sharedViewModel.nowPlayingState.collect { item ->
                    if (item != null) {
                        // The entity is looked up separately from the media item and can lag behind
                        // it after a skip, so the item actually playing decides which song is shown.
                        val playingId = item.mediaItem.mediaId.removePrefix(MERGING_DATA_TYPE.VIDEO)
                        val entity =
                            item.songEntity?.takeIf { playingId.isEmpty() || it.videoId == playingId }
                                ?: item.track?.takeIf { it.videoId == playingId }?.toSongEntity()
                                ?: item.songEntity
                        setSongEntity(entity)
                    }
                }
            }
        val job2 =
            launch {
                sharedViewModel.controllerState.collectLatest { state ->
                    setLiked(state.isLiked)
                    setIsPlaying(state.isPlaying)
                    setIsCrossfading(state.isCrossfading)
                }
            }
        val job4 =
            launch {
                sharedViewModel.timeline.collect { timeline ->
                    loading = timeline.loading
                    val prog =
                        if (timeline.total > 0L && timeline.current >= 0L) {
                            timeline.current.toFloat() / timeline.total
                        } else {
                            0f
                        }
                    setProgress((prog * PROGRESS_STEPS).toInt() / PROGRESS_STEPS)
                }
            }
        job1.join()
        job2.join()
        job4.join()
    }

    // A tint of the artwork over the app's own surface, not the artwork colour itself.
    //
    // The raw palette colour filled the bar edge to edge at full strength, so a bright cover turned
    // the one component that is always on screen into the loudest thing on it, and white text had to
    // fight the fill it sat on. Mixed down, the bar still takes character from what is playing and
    // stays a surface rather than becoming a banner.
    val tintedSurface =
        lerp(MaterialTheme.colorScheme.surfaceContainer, background.value, MINI_TINT_STRENGTH)

    // Liquid glass owns the surface entirely when it is on, so it wins outright. Otherwise the
    // translucent setting thins it enough to see content through, at the same 0.82 the nav bar uses
    // so the two read as one decision rather than two arbitrary numbers.
    val containerColor =
        when {
            isLiquidGlassEnabled == DataStoreManager.TRUE -> Color.Transparent
            isTranslucentMiniPlayer == DataStoreManager.TRUE -> tintedSurface.copy(alpha = 0.82f)
            else -> tintedSurface
        }

    if (getPlatform() == Platform.Android) {
        val shape = if (isLiquidGlassEnabled == DataStoreManager.TRUE) CircleShape else SonoraShapes.Container
        Box(
            modifier =
                modifier
                    .then(
                        if (isLiquidGlassEnabled == DataStoreManager.TRUE) {
                            // The capsule of the glass nav bar it floats above, and the shape the
                            // bar already clips its content to in this mode.
                            Modifier.liquidGlass(backdrop, layer, luminanceAnimation.value, SonoraShapes.Capsule)
                        } else {
                            Modifier
                        },
                    ).then(
                        Modifier
                            .clipToBounds()
                            .offset { IntOffset(0, offsetY.value.roundToInt()) }
                            .songClickable(
                                onClick = onClick,
                                onLongClick = onLongClick,
                                // The bar is a surface, so a tap on it ripples and nothing shrinks.
                                indication = ripple(),
                            ).pointerInput(Unit) {
                                detectVerticalDragGestures(
                                    onDragStart = {
                                    },
                                    onVerticalDrag = { change: PointerInputChange, dragAmount: Float ->
                                        if (offsetY.value + dragAmount > 0) {
                                            coroutineScope.launch {
                                                change.consume()
                                                offsetY.animateTo(offsetY.value + 2 * dragAmount)
                                                Logger.w("MiniPlayer", "Dragged ${offsetY.value}")
                                            }
                                        }
                                    },
                                    onDragCancel = {
                                        coroutineScope.launch {
                                            offsetY.animateTo(0f)
                                        }
                                    },
                                    onDragEnd = {
                                        Logger.w("MiniPlayer", "Drag Ended")
                                        coroutineScope.launch {
                                            if (offsetY.value > 70) {
                                                onClose()
                                            }
                                            offsetY.animateTo(0f)
                                        }
                                    },
                                )
                            },
                    ).background(containerColor, shape)
                    .clip(shape),
            propagateMinConstraints = true,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Progress is the container itself: the played portion of the mini player is tinted
                // and the rest is not, so the whole bar is the indicator. A separate line competing
                // for space at the bottom edge stops being necessary once the surface can carry the
                // information, and this survives being glanced at, which a 2dp line does not.
                //
                // A white wash rather than a fixed colour, because the base is palette derived from
                // the artwork and changes with every track. A wash lightens whatever is underneath
                // and stays legible on all of them; a fixed accent would clash with half.
                //
                // Skipped under liquid glass, where the container is deliberately transparent and
                // there is no surface to fill.
                if (isLiquidGlassEnabled != DataStoreManager.TRUE) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth(animatedProgress.coerceIn(0f, 1f))
                                .fillMaxHeight()
                                .background(SonoraColors.OnArtwork.copy(alpha = 0.12f)),
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier =
                        Modifier
                            .fillMaxSize(),
                ) {
                    Spacer(modifier = Modifier.size(8.dp))
                    Box(modifier = Modifier.weight(1F)) {
                        Row(
                            modifier =
                                Modifier
                                    .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                                    .pointerInput(Unit) {
                                        detectHorizontalDragGestures(
                                            onDragStart = {
                                            },
                                            onHorizontalDrag = {
                                                change: PointerInputChange,
                                                dragAmount: Float,
                                                ->
                                                coroutineScope.launch {
                                                    change.consume()
                                                    offsetX.animateTo(offsetX.value + dragAmount * 2)
                                                    Logger.w("MiniPlayer", "Dragged ${offsetX.value}")
                                                }
                                            },
                                            onDragCancel = {
                                                Logger.w("MiniPlayer", "Drag Cancelled")
                                                coroutineScope.launch {
                                                    if (offsetX.value > 200) {
                                                        sharedViewModel.onUIEvent(UIEvent.Previous)
                                                    } else if (offsetX.value < -120) {
                                                        sharedViewModel.onUIEvent(UIEvent.Next)
                                                    }
                                                    offsetX.animateTo(0f)
                                                }
                                            },
                                            onDragEnd = {
                                                Logger.w("MiniPlayer", "Drag Ended")
                                                coroutineScope.launch {
                                                    if (offsetX.value > 200) {
                                                        sharedViewModel.onUIEvent(UIEvent.Previous)
                                                    } else if (offsetX.value < -120) {
                                                        sharedViewModel.onUIEvent(UIEvent.Next)
                                                    }
                                                    offsetX.animateTo(0f)
                                                }
                                            },
                                        )
                                    },
                        ) {
                            AsyncImage(
                                model =
                                    ImageRequest
                                        .Builder(LocalPlatformContext.current)
                                        .data(songEntity?.thumbnails)
                                        .crossfade(550)
                                        .build(),
                                placeholder = rememberHolderPainter(),
                                error = rememberHolderPainter(),
                                contentDescription = null,
                                contentScale = ContentScale.FillWidth,
                                onSuccess = {
                                    songEntity?.thumbnails?.let { url -> cover = url to it.result.image.toImageBitmap() }
                                },
                                modifier =
                                    Modifier
                                        .size(40.dp)
                                        .align(Alignment.CenterVertically)
                                        .miniPlayerArtworkSource()
                                        .clip(
                                            SonoraShapes.Container,
                                        ),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            AnimatedContent(
                                targetState = songEntity,
                                modifier = Modifier.weight(1F).fillMaxHeight(),
                                contentAlignment = Alignment.CenterStart,
                                transitionSpec = {
                                    // A cross fade in place. The slide this replaces was drawn
                                    // deliberately out of bounds, so mid change the outgoing title
                                    // and the incoming one were both visible across the bar and read
                                    // as one garbled line rather than as a track change.
                                    fadeIn(tween(200))
                                        .togetherWith(fadeOut(tween(140)))
                                        .using(SizeTransform(clip = true))
                                },
                            ) { target ->
                                if (target != null) {
                                    Column(
                                        Modifier
                                            .wrapContentHeight()
                                            .align(Alignment.CenterVertically),
                                    ) {
                                        Text(
                                            text = (songEntity?.title ?: "").toString(),
                                            style = typo().labelSmall,
                                            color = textColor,
                                            maxLines = 1,
                                            // Ellipsis rather than the marquee used elsewhere. This
                                            // bar is on screen the whole time, and text that never
                                            // stops moving in the corner of every other screen is
                                            // motion nobody asked for.
                                            overflow = TextOverflow.Ellipsis,
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .wrapContentHeight(
                                                        align = Alignment.CenterVertically,
                                                    ),
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            androidx.compose.animation.AnimatedVisibility(visible = songEntity?.isExplicit == true) {
                                                ExplicitBadge(
                                                    modifier =
                                                        Modifier
                                                            .size(20.dp)
                                                            .padding(end = 4.dp)
                                                            .weight(1f),
                                                )
                                            }
                                            Text(
                                                text = (songEntity?.artistName?.connectArtists() ?: ""),
                                                style = typo().bodySmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                color = textColor,
                                                modifier =
                                                    Modifier
                                                        .weight(1f)
                                                        .wrapContentHeight(
                                                            align = Alignment.CenterVertically,
                                                        ),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    // Even 8dp between every control, 12dp to separate the cluster from the title.
                    //
                    // Tight on purpose. Each button already carries its own padding inside a 40dp or
                    // 48dp target, so the gaps between them are visual space on top of space that is
                    // already there. Every dp here comes out of the title column, which is the part
                    // that has to shrink first when the bar is narrow, and narrow is now the normal
                    // case: collapsed, this sits beside the nav button rather than across the screen.
                    // Every control in the same width box, with the same gap either side.
                    //
                    // Equal spacers are not equal gaps: these were 30, 30, 48 and 40dp wide, so the
                    // same 2dp between each produced centre to centre steps that grew along the row
                    // and read as drifting apart. Boxing them all to one width is what actually
                    // evens it out. The three glyphs share MINI_CONTROL_ICON, so none looks heavier
                    // than the others.
                    Spacer(modifier = Modifier.width(MINI_CONTROL_GAP))
                    Box(
                        modifier = Modifier.size(MINI_CONTROL_BOX),
                        contentAlignment = Alignment.Center,
                    ) {
                        // HeartCheckBox pads its glyph by 4dp a side, so the box is 8dp larger.
                        HeartCheckBox(checked = liked, size = MINI_CONTROL_ICON.value.toInt() + 8, tint = textColor) {
                            sharedViewModel.onUIEvent(UIEvent.ToggleLike)
                        }
                    }
                    Spacer(modifier = Modifier.width(MINI_CONTROL_GAP))
                    Crossfade(targetState = loading, label = "") {
                        if (it) {
                            Box(modifier = Modifier.size(MINI_CONTROL_BOX), contentAlignment = Alignment.Center) {
                                SonoraSpinner(
                                    size = 18.dp,
                                    strokeWidth = 3.dp,
                                    color = textColor,
                                )
                            }
                        } else {
                            PlayPauseButton(
                                isPlaying = isPlaying,
                                modifier = Modifier.size(MINI_CONTROL_BOX),
                                tint = textColor,
                                iconSize = MINI_CONTROL_ICON,
                            ) {
                                sharedViewModel.onUIEvent(UIEvent.PlayPause)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(MINI_CONTROL_GAP))
                    // Skip is the other control worth having without opening Now Playing.
                    Box(
                        modifier =
                            Modifier
                                .size(MINI_CONTROL_BOX)
                                .clip(CircleShape)
                                .clickable {
                                    if (controllerState.isNextAvailable) {
                                        sharedViewModel.onUIEvent(UIEvent.Next)
                                    }
                                },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = SonoraIcons.SkipNext,
                            tint = if (controllerState.isNextAvailable) textColor else textColor.copy(alpha = 0.4f),
                            contentDescription = stringResource(Res.string.skip_next),
                            modifier = Modifier.size(MINI_CONTROL_ICON),
                        )
                    }

                    Spacer(modifier = Modifier.width(MINI_CONTROL_GAP))
                }
                // Liquid glass keeps the line, because the container fill has nothing to fill: the
                // surface is transparent by design in that mode, so tinting a fraction of it would
                // tint a fraction of whatever happens to be scrolling underneath. The two modes end
                // up showing progress differently, which is correct rather than inconsistent, since
                // one of them has a surface to use and the other deliberately does not.
                if (isLiquidGlassEnabled == DataStoreManager.TRUE) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp)
                                .align(Alignment.BottomCenter),
                    ) {
                        SonoraProgressBar(
                            progress = { animatedProgress },
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(2.dp),
                            color = textColor,
                            trackColor = textColor.copy(alpha = 0.2f),
                            gapSize = 4.dp,
                        )
                    }
                }
            }
        }
    } else {
        // Desktop bottom bar surface follows the theme (haze over content), so text and controls
        // use the theme foreground token instead of the artwork-luminance colour.
        val textColor = MaterialTheme.colorScheme.onBackground

        // Crossfade: RGB rainbow color cycling while transitioning between tracks, mirroring the
        // Now Playing screen so the desktop bar signals a crossfade the same way.
        val crossfadeTransition = rememberInfiniteTransition(label = "miniPlayerCrossfadeRainbow")
        val rainbowHue by crossfadeTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec =
                infiniteRepeatable(
                    animation = tween(1000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                ),
            label = "miniPlayerRainbowHue",
        )
        val progressColor by animateColorAsState(
            targetValue =
                if (timelineState.isCrossfading) {
                    hsvToColor(rainbowHue, 1f, 1f)
                } else {
                    textColor
                },
            animationSpec = tween(300),
            label = "miniPlayerCrossfadeColor",
        )

        var isSliding by rememberSaveable {
            mutableStateOf(false)
        }
        var sliderValue by rememberSaveable {
            mutableFloatStateOf(0f)
        }
        var showQueueBottomSheet by rememberSaveable {
            mutableStateOf(false)
        }
        LaunchedEffect(key1 = timelineState, key2 = isSliding) {
            if (!isSliding) {
                sliderValue =
                    if (timelineState.total > 0L) {
                        timelineState.current.toFloat() * 100 / timelineState.total.toFloat()
                    } else {
                        0f
                    }
            }
        }
        if (showQueueBottomSheet) {
            QueueBottomSheet(
                onDismiss = {
                    showQueueBottomSheet = false
                },
                navController = navController,
            )
        }
        Box(
            modifier.then(
                Modifier.clickable {
                    onClick()
                },
            ),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Part 1
                Box(modifier = Modifier.weight(1f).padding(vertical = 16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AsyncImage(
                            model =
                                ImageRequest
                                    .Builder(LocalPlatformContext.current)
                                    .data(songEntity?.thumbnails)
                                    .crossfade(550)
                                    .build(),
                            placeholder = rememberHolderPainter(),
                            error = rememberHolderPainter(),
                            contentDescription = null,
                            contentScale = ContentScale.FillWidth,
                            onSuccess = {
                                songEntity?.thumbnails?.let { url -> cover = url to it.result.image.toImageBitmap() }
                            },
                            modifier =
                                Modifier
                                    .fillMaxHeight()
                                    .aspectRatio(1f)
                                    .align(Alignment.CenterVertically)
                                    .clip(
                                        SonoraShapes.Container,
                                    ),
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = (songEntity?.title ?: "").toString(),
                                style = typo().labelSmall,
                                color = textColor,
                                maxLines = 1,
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .wrapContentHeight(
                                            align = Alignment.CenterVertically,
                                        ).titleMarquee(
                                            iterations = Int.MAX_VALUE,
                                            animationMode = MarqueeAnimationMode.Immediately,
                                        ).focusable(),
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                androidx.compose.animation.AnimatedVisibility(visible = songEntity?.isExplicit == true) {
                                    ExplicitBadge(
                                        modifier =
                                            Modifier
                                                .size(20.dp)
                                                .padding(end = 4.dp)
                                                .weight(1f),
                                    )
                                }
                                Text(
                                    text = (songEntity?.artistName?.connectArtists() ?: ""),
                                    style = typo().bodySmall,
                                    maxLines = 1,
                                    modifier =
                                        Modifier
                                            .weight(1f)
                                            .wrapContentHeight(
                                                align = Alignment.CenterVertically,
                                            ).titleMarquee(
                                                iterations = Int.MAX_VALUE,
                                                animationMode = MarqueeAnimationMode.Immediately,
                                            ).focusable(),
                                )
                            }
                        }
                    }
                }
                // Part 2
                Box(modifier = Modifier.weight(1f)) {
                    Column(Modifier.width(600.dp).padding(horizontal = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            contentAlignment = Alignment.Center,
                        ) {
                            PlayerControlLayout(
                                controllerState,
                                isSmallSize = true,
                                contentColor = textColor,
                            ) {
                                sharedViewModel.onUIEvent(it)
                            }
                        }
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .wrapContentHeight(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = formatDuration((timelineState.total * (sliderValue / 100f)).roundToLong()),
                                style = typo().bodyMedium,
                                textAlign = TextAlign.Left,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.width(50.dp),
                            )
                            // Real Slider
                            Box(
                                modifier =
                                    Modifier
                                        .weight(1f)
                                        .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .height(24.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Crossfade(timelineState.loading) {
                                        if (it) {
                                            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                                SonoraProgressBar(
                                                    progress = null,
                                                    modifier =
                                                        Modifier
                                                            .fillMaxWidth()
                                                            .height(4.dp)
                                                            .padding(
                                                                horizontal = 3.dp,
                                                            ).clip(
                                                                SonoraShapes.Container,
                                                            ),
                                                    color = textColor,
                                                    trackColor = textColor.copy(alpha = 0.3f),
                                                )
                                            }
                                        } else {
                                            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                                SonoraProgressBar(
                                                    progress = { timelineState.bufferedPercent.toFloat() / 100 },
                                                    modifier =
                                                        Modifier
                                                            .fillMaxWidth()
                                                            .height(4.dp)
                                                            .padding(
                                                                horizontal = 3.dp,
                                                            ).clip(
                                                                SonoraShapes.Container,
                                                            ),
                                                    // Three levels have to stay apart on one bar: the
                                                    // slider above draws played position solid, so
                                                    // buffered-but-unplayed must be dimmed and the
                                                    // unbuffered remainder dimmer still. At full
                                                    // buffer a solid colour here would blend into the
                                                    // played part and the bar would look uniform.
                                                    color = textColor.copy(alpha = 0.35f),
                                                    trackColor =
                                                        textColor.copy(
                                                            alpha = 0.15f,
                                                        ),
                                                    gapSize = 4.dp,
                                                )
                                            }
                                        }
                                    }
                                }
                                CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                    SonoraSlider(
                                        // Fraction, not 0..100 — see the note in NowPlayingScreen:
                                        // material3 alpha25 drops valueRange on its
                                        // binary-compatibility overload.
                                        value = sliderValue / 100f,
                                        onValueChangeFinished = {
                                            isSliding = false
                                            sharedViewModel.onUIEvent(
                                                UIEvent.UpdateProgress(sliderValue),
                                            )
                                        },
                                        onValueChange = {
                                            isSliding = true
                                            sliderValue = it * 100f
                                        },
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .padding(top = 3.dp)
                                                .align(
                                                    Alignment.TopCenter,
                                                ),
                                        track = { sliderState ->
                                            SliderDefaults.Track(
                                                modifier =
                                                    Modifier
                                                        .height(5.dp),
                                                enabled = true,
                                                sliderState = sliderState,
                                                colors =
                                                    SliderDefaults.colors().copy(
                                                        thumbColor = progressColor,
                                                        activeTrackColor = progressColor,
                                                        inactiveTrackColor = Color.Transparent,
                                                    ),
                                                thumbTrackGapSize = 0.dp,
                                                drawTick = { _, _ -> },
                                                drawStopIndicator = null,
                                            )
                                        },
                                        thumb = {
                                            SliderDefaults.Thumb(
                                                modifier =
                                                    Modifier
                                                        .height(18.dp)
                                                        .width(8.dp)
                                                        .padding(
                                                            vertical = 4.dp,
                                                        ),
                                                thumbSize = DpSize(8.dp, 8.dp),
                                                interactionSource =
                                                    remember {
                                                        MutableInteractionSource()
                                                    },
                                                colors =
                                                    SliderDefaults.colors().copy(
                                                        thumbColor = progressColor,
                                                        activeTrackColor = progressColor,
                                                        inactiveTrackColor = Color.Transparent,
                                                    ),
                                                enabled = true,
                                            )
                                        },
                                    )
                                }
                            }
                            Text(
                                text = formatDuration(timelineState.total),
                                style = typo().bodyMedium,
                                textAlign = TextAlign.Right,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.width(50.dp),
                            )
                        }
                    }
                }
                Box(Modifier.weight(1f)) {
                    Row(Modifier.fillMaxHeight().align(Alignment.CenterEnd), verticalAlignment = Alignment.CenterVertically) {
                        HeartCheckBox(checked = controllerState.isLiked, size = 30) {
                            sharedViewModel.onUIEvent(UIEvent.ToggleLike)
                        }
                        Spacer(Modifier.width(4.dp))
                        // Queue Button
                        PlainIconButton(
                            onClick = {
                                showQueueBottomSheet = true
                            },
                        ) {
                            Icon(
                                imageVector = SonoraIcons.QueueMusic,
                                tint = textColor,
                                contentDescription = "",
                            )
                        }
                        Spacer(Modifier.width(2.dp))
                        // Desktop mini player button (JVM only)
                        if (getPlatform() == Platform.Desktop) {
                            PlainIconButton(onClick = { toggleMiniPlayer() }) {
                                Icon(
                                    imageVector = SonoraIcons.OpenInNew,
                                    contentDescription = "Mini Player",
                                )
                            }
                        }
                        var isVolumeSliding by rememberSaveable {
                            mutableStateOf(false)
                        }
                        var volumeValue by rememberSaveable {
                            mutableFloatStateOf(0f)
                        }
                        LaunchedEffect(key1 = controllerState, key2 = isVolumeSliding) {
                            if (!isVolumeSliding) {
                                volumeValue = controllerState.volume
                            }
                        }
                        // Remembers the level to come back to when unmuting, so the button restores
                        // what the user was listening at instead of jumping to full volume.
                        // Starting muted leaves nothing to restore, so full volume stays the fallback.
                        var previousVolumeValue by rememberSaveable {
                            mutableFloatStateOf(controllerState.volume.takeIf { it > 0f } ?: 1f)
                        }
                        LaunchedEffect(controllerState.volume) {
                            if (controllerState.volume > 0f) {
                                previousVolumeValue = controllerState.volume
                            }
                        }
                        // The slider only claims space while the pointer is over the volume cluster.
                        // `hoverable` sits on the Row wrapping both the icon and the slider so moving
                        // between them never drops the hover, and an in-progress drag keeps it open
                        // even when the pointer slips outside.
                        val volumeInteractionSource = remember { MutableInteractionSource() }
                        val isVolumeHovered by volumeInteractionSource.collectIsHoveredAsState()
                        Row(
                            modifier = Modifier.hoverable(volumeInteractionSource),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            PlainIconButton(
                                onClick = {
                                    // Toggle mute/unmute
                                    if (controllerState.volume > 0f) {
                                        sharedViewModel.onUIEvent(UIEvent.UpdateVolume(0f))
                                    } else {
                                        sharedViewModel.onUIEvent(
                                            UIEvent.UpdateVolume(previousVolumeValue.coerceIn(0.1f, 1f)),
                                        )
                                    }
                                },
                            ) {
                                Icon(
                                    imageVector =
                                        if (controllerState.volume > 0f) {
                                            SonoraIcons.VolumeUp
                                        } else {
                                            SonoraIcons.VolumeOff
                                        },
                                    contentDescription = if (controllerState.volume > 0f) "Mute" else "Unmute",
                                )
                            }
                            AnimatedVisibility(
                                visible = isVolumeHovered || isVolumeSliding,
                                enter = expandHorizontally() + fadeIn(),
                                exit = shrinkHorizontally() + fadeOut(),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Spacer(Modifier.width(2.dp))
                                    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                        SonoraSlider(
                                            value = volumeValue,
                                            onValueChangeFinished = {
                                                isVolumeSliding = false
                                                sharedViewModel.onUIEvent(
                                                    UIEvent.UpdateVolume(volumeValue.coerceIn(0f, 1f)),
                                                )
                                            },
                                            onValueChange = {
                                                isVolumeSliding = true
                                                volumeValue = it
                                            },
                                            valueRange = 0f..1f,
                                            modifier =
                                                Modifier
                                                    .padding(top = 3.dp)
                                                    .width(64.dp),
                                            track = { sliderState ->
                                                SliderDefaults.Track(
                                                    modifier =
                                                        Modifier
                                                            .height(5.dp),
                                                    enabled = true,
                                                    sliderState = sliderState,
                                                    colors =
                                                        SliderDefaults.colors().copy(
                                                            thumbColor = textColor,
                                                            activeTrackColor = textColor,
                                                            inactiveTrackColor = textColor.copy(alpha = 0.3f),
                                                        ),
                                                    thumbTrackGapSize = 0.dp,
                                                    drawTick = { _, _ -> },
                                                    drawStopIndicator = null,
                                                )
                                            },
                                            thumb = {
                                                SliderDefaults.Thumb(
                                                    modifier =
                                                        Modifier
                                                            .height(18.dp)
                                                            .width(8.dp)
                                                            .padding(
                                                                vertical = 4.dp,
                                                            ),
                                                    thumbSize = DpSize(8.dp, 8.dp),
                                                    interactionSource =
                                                        remember {
                                                            MutableInteractionSource()
                                                        },
                                                    colors =
                                                        SliderDefaults.colors().copy(
                                                            thumbColor = textColor,
                                                            activeTrackColor = textColor,
                                                            inactiveTrackColor = textColor.copy(alpha = 0.3f),
                                                        ),
                                                    enabled = true,
                                                )
                                            },
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.width(4.dp))
                        PlainIconButton(onClick = { onClose() }) {
                            Icon(SonoraIcons.Close, "")
                        }
                    }
                }
            }
        }
    }
}

/** Roughly a third of the player width, matching the reference proportion. */
private const val PROGRESS_BAR_WIDTH_FRACTION = 0.34f
