package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.onVisibilityChanged
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.currentStateAsState
import app.vanshajpahwa.sonora.expect.isMotionReduced
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.now_playing_sign_paused
import app.vanshajpahwa.sonora.resources.now_playing_sign_playing
import app.vanshajpahwa.sonora.ui.theme.SonoraColors
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

/** Whether the full player covers this part of the app, so that nothing under it needs to move. */
val LocalCoveredByPlayer = compositionLocalOf { false }

/** The width of the sign where a list row would show the running time. */
val NowPlayingSignWidth = 26.dp

private const val SIGN_STEP_NANOS = 33_000_000L

/**
 * The Sonora logo as five moving bars, which marks the song that is loaded in the player.
 *
 * The caller decides whether to show it, by comparing its song's id with the current one. Whether
 * it moves is decided here, from the player itself: the bars move in blue while music plays, and
 * stand still in grey at the shape of the logo as soon as it does not.
 */
@Composable
fun NowPlayingSign(
    modifier: Modifier = Modifier,
    width: Dp = NowPlayingSignWidth,
) {
    val sharedViewModel: SharedViewModel = koinInject()
    val controllerState by sharedViewModel.controllerState.collectAsStateWithLifecycle()
    val playing = controllerState.isPlaying
    val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    var onScreen by remember { mutableStateOf(false) }
    val seen = onScreen && !LocalCoveredByPlayer.current && lifecycleState.isAtLeast(Lifecycle.State.STARTED)
    val moving = playing && seen && !isMotionReduced()

    var elapsed by remember { mutableLongStateOf(0L) }
    LaunchedEffect(moving) {
        // Zero is the shape of the logo, so that is where the bars rest and where they start from.
        elapsed = 0L
        if (!moving) return@LaunchedEffect
        val start = withFrameNanos { it }
        // Held for a step: every change also draws the glass bars again, up to 120 times a second.
        while (true) withFrameNanos { elapsed = (it - start) / SIGN_STEP_NANOS * SIGN_STEP_NANOS }
    }

    val label = stringResource(if (playing) Res.string.now_playing_sign_playing else Res.string.now_playing_sign_paused)
    val color = if (playing) SonoraColors.Logo else SonoraColors.LogoPaused
    Box(
        modifier =
            modifier
                .width(width)
                .aspectRatio(LogoBars.WIDTH / LogoBars.HEIGHT)
                .onVisibilityChanged(minDurationMs = 0) { onScreen = it }
                .semantics { contentDescription = label }
                .drawBehind {
                    val unit = size.width / LogoBars.WIDTH
                    val stroke = LogoBars.STROKE * unit
                    // Read in the draw phase, and only while moving, so no frame recomposes anything.
                    val millis = if (moving) elapsed / 1_000_000f else 0f
                    LogoBars.lengths.forEachIndexed { index, length ->
                        val half = length * unit * LogoBars.scale(index, millis) / 2
                        val x = stroke / 2 + index * LogoBars.STEP * unit
                        drawLine(
                            color = color,
                            start = Offset(x, center.y - half),
                            end = Offset(x, center.y + half),
                            strokeWidth = stroke,
                            cap = StrokeCap.Round,
                        )
                    }
                },
    )
}

/** The sign on a dark disc in the top right corner of a cover. */
@Composable
fun BoxScope.NowPlayingBadge() {
    Box(
        modifier =
            Modifier
                .align(Alignment.TopEnd)
                .padding(7.dp)
                .size(34.dp)
                .background(SonoraColors.Ink.copy(alpha = 0.72f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        NowPlayingSign(width = 23.dp)
    }
}
