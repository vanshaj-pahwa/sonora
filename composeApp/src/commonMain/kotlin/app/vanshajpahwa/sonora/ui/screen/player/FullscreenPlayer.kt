package app.vanshajpahwa.sonora.ui.screen.player

import androidx.compose.animation.Crossfade
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import androidx.compose.foundation.MarqueeAnimationMode
import app.vanshajpahwa.sonora.ui.component.titleMarquee
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import app.vanshajpahwa.sonora.ui.component.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import app.vanshajpahwa.common.Config.MAIN_PLAYER
import app.vanshajpahwa.sonora.expect.ui.MediaPlayerViewWithSubtitle
import app.vanshajpahwa.sonora.extension.artworkScrimBrush
import app.vanshajpahwa.sonora.extension.formatDuration
import app.vanshajpahwa.sonora.extension.rememberIsInPipMode
import app.vanshajpahwa.sonora.extension.smoothScrimBrush
import app.vanshajpahwa.sonora.ui.component.NowPlayingBottomSheet
import app.vanshajpahwa.sonora.ui.component.RippleIconButton
import app.vanshajpahwa.sonora.ui.icon.ArrowBackIosNew
import app.vanshajpahwa.sonora.ui.icon.Forward5
import app.vanshajpahwa.sonora.ui.icon.FullscreenExit
import app.vanshajpahwa.sonora.ui.icon.KeyboardDoubleArrowLeft
import app.vanshajpahwa.sonora.ui.icon.KeyboardDoubleArrowRight
import app.vanshajpahwa.sonora.ui.icon.MoreVert
import app.vanshajpahwa.sonora.ui.icon.ScreenRotation
import app.vanshajpahwa.sonora.ui.icon.Pause
import app.vanshajpahwa.sonora.ui.icon.PlayArrow
import app.vanshajpahwa.sonora.ui.icon.Replay5
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.icon.SkipNext
import app.vanshajpahwa.sonora.ui.icon.SkipPrevious
import app.vanshajpahwa.sonora.ui.icon.Subtitles
import app.vanshajpahwa.sonora.ui.icon.SubtitlesOff
import app.vanshajpahwa.sonora.ui.theme.overlay
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import app.vanshajpahwa.sonora.viewModel.UIEvent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.five_seconds
import app.vanshajpahwa.sonora.resources.pause
import app.vanshajpahwa.sonora.resources.play
import app.vanshajpahwa.sonora.resources.player_exit_full_screen
import app.vanshajpahwa.sonora.resources.player_forward_five_seconds
import app.vanshajpahwa.sonora.resources.player_hide_subtitles
import app.vanshajpahwa.sonora.resources.player_rewind_five_seconds
import app.vanshajpahwa.sonora.resources.player_show_subtitles
import app.vanshajpahwa.sonora.resources.skip_next
import app.vanshajpahwa.sonora.resources.skip_previous
import kotlin.math.roundToLong

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullscreenPlayer(
    navController: NavController,
    sharedViewModel: SharedViewModel = koinInject(),
    hideNavBar: () -> Unit = {},
    showNavBar: () -> Unit = {},
) {
    var isFullScreen by remember { mutableStateOf(true) }
    // A video is not always wider than it is tall, and a phone held upright should be able to
    // stay upright. Landscape remains the default because most music videos are 16:9.
    var landscape by rememberSaveable { mutableStateOf(true) }
    val isInPipMode = rememberIsInPipMode()

    FullScreenRotationImmersive(
        landscape = landscape,
        onLaunch = {
            hideNavBar()
            isFullScreen = true
            sharedViewModel.isFullScreen = true
        },
        onDispose = {
            sharedViewModel.isFullScreen = false
            isFullScreen = false
            showNavBar()
        },
    )

    val nowPlayingState by sharedViewModel.nowPlayingScreenData.collectAsStateWithLifecycle()
    val controllerState by sharedViewModel.controllerState.collectAsStateWithLifecycle()
    val timelineState by sharedViewModel.timeline.collectAsStateWithLifecycle()

    var showBottom by rememberSaveable { mutableStateOf(false) }
    var isSliding by rememberSaveable {
        mutableStateOf(false)
    }
    var sliderValue by rememberSaveable {
        mutableFloatStateOf(0f)
    }
    var showHideFullscreenOverlay by rememberSaveable {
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

    LaunchedEffect(key1 = showHideFullscreenOverlay, key2 = isSliding) {
        if (showHideFullscreenOverlay && !isSliding) {
            delay(3000)
            showHideFullscreenOverlay = false
        }
    }

    // For double tap effect
    val coroutineScope = rememberCoroutineScope()

    var doubleBackwardTapped by remember { mutableStateOf(false) }
    val interactionSourceBackward = remember { MutableInteractionSource() }

    var doubleForwardTapped by remember { mutableStateOf(false) }
    val interactionSourceForward = remember { MutableInteractionSource() }

    var showBackwardText by remember { mutableStateOf(false) }
    var showForwardText by remember { mutableStateOf(false) }

    LaunchedEffect(key1 = showBackwardText) {
        if (showBackwardText) {
            delay(2000)
            showBackwardText = false
        }
    }
    LaunchedEffect(key1 = showForwardText) {
        if (showForwardText) {
            delay(2000)
            showForwardText = false
        }
    }

    var shouldShowSubtitle by rememberSaveable {
        mutableStateOf(true)
    }

    Box {
        MediaPlayerViewWithSubtitle(
            playerName = MAIN_PLAYER,
            modifier =
                Modifier
                    .fillMaxSize(),
            shouldPip = true,
            shouldShowSubtitle = shouldShowSubtitle,
            timelineState = timelineState,
            lyricsData = nowPlayingState.lyricsData?.lyrics,
            translatedLyricsData = nowPlayingState.lyricsData?.translatedLyrics?.first,
            isInPipMode = isInPipMode,
            mainTextStyle = typo().bodyLarge,
            translatedTextStyle = typo().bodyMedium,
        )
        if (!isInPipMode) {
            Row(Modifier.fillMaxSize()) {
                // Left side
                Box(
                    Modifier
                        .fillMaxHeight()
                        .weight(1f)
                        .clip(
                            RoundedCornerShape(
                                topEndPercent = 10,
                                bottomEndPercent = 10,
                            ),
                        ).indication(
                            interactionSource = interactionSourceBackward,
                            indication = ripple(),
                        ).pointerInput(Unit) {
                            detectTapGestures(
                                onTap = {
                                    showHideFullscreenOverlay = !showHideFullscreenOverlay
                                },
                                onDoubleTap = { offset ->
                                    coroutineScope.launch {
                                        doubleBackwardTapped = true
                                        val press = PressInteraction.Press(offset)
                                        interactionSourceBackward.emit(press)
                                        sharedViewModel.onUIEvent(UIEvent.Backward)
                                        showBackwardText = true
                                        interactionSourceBackward.emit(PressInteraction.Release(press))
                                        doubleBackwardTapped = false
                                    }
                                },
                            )
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Crossfade(showBackwardText) {
                        if (it) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    SonoraIcons.KeyboardDoubleArrowLeft,
                                    "",
                                    tint = Color.White,
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    stringResource(Res.string.five_seconds),
                                    color = Color.White,
                                    style = typo().bodyMedium,
                                )
                            }
                        }
                    }
                }
                Box(
                    Modifier
                        .fillMaxHeight()
                        .weight(1f)
                        .clip(
                            RoundedCornerShape(
                                topStartPercent = 10,
                                bottomStartPercent = 10,
                            ),
                        ).indication(
                            interactionSource = interactionSourceForward,
                            indication = ripple(),
                        ).pointerInput(Unit) {
                            detectTapGestures(
                                onTap = {
                                    showHideFullscreenOverlay = !showHideFullscreenOverlay
                                },
                                onDoubleTap = { offset ->
                                    coroutineScope.launch {
                                        doubleForwardTapped = true
                                        val press = PressInteraction.Press(offset)
                                        interactionSourceForward.emit(press)
                                        sharedViewModel.onUIEvent(UIEvent.Forward)
                                        showForwardText = true
                                        interactionSourceForward.emit(PressInteraction.Release(press))
                                        doubleForwardTapped = false
                                    }
                                },
                            )
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Crossfade(showForwardText) {
                        if (it) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    stringResource(Res.string.five_seconds),
                                    color = Color.White,
                                    style = typo().bodyMedium,
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    SonoraIcons.KeyboardDoubleArrowRight,
                                    "",
                                    tint = Color.White,
                                )
                            }
                        }
                    }
                }
            }
            Crossfade(showHideFullscreenOverlay) {
                if (it) {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .background(overlay),
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .align(Alignment.BottomCenter)
                                .background(artworkScrimBrush(Color.Black)),
                        )
                        TopAppBar(
                            modifier =
                                Modifier
                                    .align(Alignment.TopCenter)
                                    .background(
                                        smoothScrimBrush(
                                            from = Color.Black,
                                            to = Color.Black.copy(alpha = 0f),
                                        ),
                                    ).padding(horizontal = 12.dp)
                                    .fillMaxWidth(),
                            windowInsets = WindowInsets(0, 0, 0, 0),
                            colors =
                                TopAppBarDefaults.topAppBarColors().copy(
                                    containerColor = Color.Transparent,
                                ),
                            title = {
                                Text(
                                    text = nowPlayingState.nowPlayingTitle,
                                    style = typo().titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .wrapContentHeight(align = Alignment.CenterVertically)
                                            .titleMarquee(
                                                iterations = Int.MAX_VALUE,
                                                animationMode = MarqueeAnimationMode.Immediately,
                                            ).focusable(),
                                )
                            },
                            navigationIcon = {
                                Box(Modifier.padding(horizontal = 5.dp)) {
                                    RippleIconButton(
                                        SonoraIcons.ArrowBackIosNew,
                                        Modifier
                                            .size(32.dp),
                                        true,
                                    ) {
                                        navController.navigateUp()
                                    }
                                }
                            },
                            actions = {
                                RippleIconButton(
                                    SonoraIcons.ScreenRotation,
                                ) {
                                    landscape = !landscape
                                }
                                RippleIconButton(
                                    SonoraIcons.MoreVert,
                                ) {
                                    showBottom = true
                                }
                            },
                        )
                        Row(
                            Modifier
                                .align(Alignment.Center)
                                .fillMaxWidth(0.3f),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            FilledTonalIconButton(
                                colors =
                                    IconButtonDefaults.iconButtonColors().copy(
                                        containerColor = Color.Transparent,
                                    ),
                                modifier =
                                    Modifier
                                        .size(48.dp)
                                        .aspectRatio(1f)
                                        .clip(
                                            CircleShape,
                                        ),
                                enabled = controllerState.isPreviousAvailable,
                                onClick = {
                                    sharedViewModel.onUIEvent(UIEvent.Previous)
                                },
                            ) {
                                Icon(
                                    imageVector = SonoraIcons.SkipPrevious,
                                    tint = if (controllerState.isPreviousAvailable) Color.White else Color.DarkGray,
                                    contentDescription = stringResource(Res.string.skip_previous),
                                    modifier =
                                        Modifier
                                            .size(36.dp),
                                )
                            }
                            FilledTonalIconButton(
                                colors =
                                    IconButtonDefaults.iconButtonColors().copy(
                                        containerColor = Color.Transparent,
                                    ),
                                modifier =
                                    Modifier
                                        .size(48.dp)
                                        .aspectRatio(1f)
                                        .clip(
                                            CircleShape,
                                        ),
                                onClick = {
                                    sharedViewModel.onUIEvent(UIEvent.Backward)
                                },
                            ) {
                                Icon(
                                    imageVector = SonoraIcons.Replay5,
                                    tint = Color.White,
                                    contentDescription = stringResource(Res.string.player_rewind_five_seconds),
                                    modifier =
                                        Modifier
                                            .size(36.dp),
                                )
                            }
                            FilledTonalIconButton(
                                colors =
                                    IconButtonDefaults.iconButtonColors().copy(
                                        containerColor = Color.Transparent,
                                    ),
                                modifier =
                                    Modifier
                                        .size(64.dp)
                                        .aspectRatio(1f)
                                        .clip(
                                            CircleShape,
                                        ),
                                onClick = {
                                    sharedViewModel.onUIEvent(UIEvent.PlayPause)
                                },
                            ) {
                                Crossfade(controllerState.isPlaying) {
                                    if (it) {
                                        Icon(
                                            imageVector = SonoraIcons.Pause,
                                            tint = Color.White,
                                            contentDescription = stringResource(Res.string.pause),
                                            modifier =
                                                Modifier
                                                    .size(48.dp),
                                        )
                                    } else {
                                        Icon(
                                            imageVector = SonoraIcons.PlayArrow,
                                            tint = Color.White,
                                            contentDescription = stringResource(Res.string.play),
                                            modifier =
                                                Modifier
                                                    .size(48.dp),
                                        )
                                    }
                                }
                            }
                            FilledTonalIconButton(
                                colors =
                                    IconButtonDefaults.iconButtonColors().copy(
                                        containerColor = Color.Transparent,
                                    ),
                                modifier =
                                    Modifier
                                        .size(48.dp)
                                        .aspectRatio(1f)
                                        .clip(
                                            CircleShape,
                                        ),
                                onClick = {
                                    sharedViewModel.onUIEvent(UIEvent.Forward)
                                },
                            ) {
                                Icon(
                                    imageVector = SonoraIcons.Forward5,
                                    tint = Color.White,
                                    contentDescription = stringResource(Res.string.player_forward_five_seconds),
                                    modifier =
                                        Modifier
                                            .size(36.dp),
                                )
                            }
                            FilledTonalIconButton(
                                colors =
                                    IconButtonDefaults.iconButtonColors().copy(
                                        containerColor = Color.Transparent,
                                    ),
                                modifier =
                                    Modifier
                                        .size(48.dp)
                                        .aspectRatio(1f)
                                        .clip(
                                            CircleShape,
                                        ),
                                enabled = controllerState.isNextAvailable,
                                onClick = {
                                    sharedViewModel.onUIEvent(UIEvent.Next)
                                },
                            ) {
                                Icon(
                                    imageVector = SonoraIcons.SkipNext,
                                    tint = if (controllerState.isNextAvailable) Color.White else Color.DarkGray,
                                    contentDescription = stringResource(Res.string.skip_next),
                                    modifier =
                                        Modifier
                                            .size(36.dp),
                                )
                            }
                        }
                        Column(
                            modifier =
                                Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .fillMaxHeight(0.3f)
                                    .padding(horizontal = 40.dp),
                            verticalArrangement = Arrangement.Bottom,
                        ) {
                            Box(
                                Modifier
                                    .padding(
                                        vertical = 5.dp,
                                    ),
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
                                                LinearProgressIndicator(
                                                    modifier =
                                                        Modifier
                                                            .fillMaxWidth()
                                                            .height(4.dp)
                                                            .padding(
                                                                horizontal = 3.dp,
                                                            ).clip(
                                                                SonoraShapes.Container,
                                                            ),
                                                    color = Color.Gray,
                                                    trackColor = Color.DarkGray,
                                                    strokeCap = StrokeCap.Round,
                                                )
                                            }
                                        } else {
                                            CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                                LinearProgressIndicator(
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
                                                    color = Color.Gray,
                                                    trackColor = Color.DarkGray,
                                                    strokeCap = StrokeCap.Round,
                                                    drawStopIndicator = {},
                                                )
                                            }
                                        }
                                    }
                                }
                                CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                                    Slider(
                                        // Fraction, not 0..100 — see the note in NowPlayingScreen:
                                        // material3 alpha25 drops valueRange on its
                                        // binary-compatibility overload.
                                        value = sliderValue / 100f,
                                        onValueChange = { value ->
                                            isSliding = true
                                            sliderValue = value * 100f
                                        },
                                        onValueChangeFinished = {
                                            isSliding = false
                                            sharedViewModel.onUIEvent(
                                                UIEvent.UpdateProgress(sliderValue),
                                            )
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
                                                        thumbColor = Color.White,
                                                        activeTrackColor = Color.White,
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
                                                        thumbColor = Color.White,
                                                        activeTrackColor = Color.White,
                                                        inactiveTrackColor = Color.Transparent,
                                                    ),
                                                enabled = true,
                                            )
                                        },
                                    )
                                }
                            }
                            // /
                            Box(
                                modifier =
                                    Modifier
                                        .height(48.dp)
                                        .fillMaxWidth(),
                            ) {
                                Row(
                                    modifier =
                                        Modifier
                                            .wrapContentSize()
                                            .align(Alignment.TopStart),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = formatDuration((timelineState.total * (sliderValue / 100f)).roundToLong()),
                                        style = typo().labelSmall,
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        text = " / ${formatDuration(timelineState.total)}",
                                        style = typo().bodySmall,
                                    )
                                }
                                Row(
                                    Modifier
                                        .fillMaxHeight()
                                        .wrapContentWidth()
                                        .align(Alignment.CenterEnd),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    FilledTonalIconButton(
                                        colors =
                                            IconButtonDefaults.iconButtonColors().copy(
                                                containerColor = Color.Transparent,
                                            ),
                                        modifier =
                                            Modifier
                                                .size(32.dp)
                                                .aspectRatio(1f)
                                                .clip(
                                                    CircleShape,
                                                ),
                                        onClick = {
                                            shouldShowSubtitle = !shouldShowSubtitle
                                        },
                                    ) {
                                        Crossfade(shouldShowSubtitle) {
                                            if (it) {
                                                Icon(
                                                    imageVector = SonoraIcons.SubtitlesOff,
                                                    tint = Color.White,
                                                    contentDescription = stringResource(Res.string.player_hide_subtitles),
                                                    modifier =
                                                        Modifier
                                                            .size(24.dp),
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = SonoraIcons.Subtitles,
                                                    tint = Color.White,
                                                    contentDescription = stringResource(Res.string.player_show_subtitles),
                                                    modifier =
                                                        Modifier
                                                            .size(24.dp),
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    FilledTonalIconButton(
                                        colors =
                                            IconButtonDefaults.iconButtonColors().copy(
                                                containerColor = Color.Transparent,
                                            ),
                                        modifier =
                                            Modifier
                                                .size(32.dp)
                                                .aspectRatio(1f)
                                                .clip(
                                                    CircleShape,
                                                ),
                                        onClick = {
                                            navController.navigateUp()
                                        },
                                    ) {
                                        Icon(
                                            imageVector = SonoraIcons.FullscreenExit,
                                            tint = Color.White,
                                            contentDescription = stringResource(Res.string.player_exit_full_screen),
                                            modifier =
                                                Modifier
                                                    .size(24.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (showBottom) {
                NowPlayingBottomSheet(
                    onDismiss = { showBottom = false },
                    navController = navController,
                    setSleepTimerEnable = true,
                    changeMainLyricsProviderEnable = true,
                    song = null,
                )
            }
        }
    }
}

@Composable
expect fun FullScreenRotationImmersive(
    landscape: Boolean = true,
    onLaunch: () -> Unit = {},
    onDispose: () -> Unit = {},
)