package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.Canvas
import kotlinx.coroutines.isActive
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.ui.theme.SonoraColors

/**
 * The Now Playing artwork, in whichever shape the user picked.
 *
 * [useRing] true gives [CircularSeekArtwork]: circular art with the progress arc around it. False
 * gives the plain square. Neither shape seeks; the bar under the title is the only seek control.
 *
 * Both branches take the same square box and the same [content], so the artwork keeps its position
 * and the layout below it does not move when the setting changes. Only the frame differs.
 *
 * [isVideo] overrides both. A video is 16:9, and neither shape can hold one honestly: a circle crops
 * the sides off the picture, and a square frame letterboxes it into a band with dead space above and
 * below. Video therefore always gets a plain rectangle that the content sizes itself, whatever the
 * user picked for songs.
 */
@Composable
fun PlayerArtworkFrame(
    useRing: Boolean,
    progress: Float,
    modifier: Modifier = Modifier,
    activeColor: Color = SonoraColors.OnArtwork,
    isVideo: Boolean = false,
    /** Spin the disc. Ignored for the square shape, which has no record to turn. */
    spinning: Boolean = false,
    /** Set for the artwork that travels to and from the mini player. A video never does. */
    flight: ArtworkFlight? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    if (isVideo) {
        // No aspectRatio here on purpose: the video surface inside already declares 16:9, and forcing
        // a ratio on the frame as well would box it a second time.
        Box(modifier = modifier, content = content)
    } else if (useRing) {
        CircularSeekArtwork(
            progress = progress,
            modifier = modifier,
            activeColor = activeColor,
            spinning = spinning,
            flight = flight,
            content = content,
        )
    } else {
        Box(
            // The picture sits a shadow's width inside the square.
            modifier = modifier.aspectRatio(1f).artworkFlight(flight, artInset = 3.dp),
            content = content,
        )
    }
}

/**
 * How far the artwork sits inside its frame, in both shapes.
 *
 * Shared so the ring's disc and the square can never drift to different sizes again.
 */
internal val ARTWORK_SQUARE_INSET = 18.dp

/** Gap at the bottom of the ring, in degrees, so the arc reads as a dial rather than a full circle. */
private const val GAP_DEGREES = 80f
private const val SWEEP_DEGREES = 360f - GAP_DEGREES
private const val START_DEGREES = 90f + GAP_DEGREES / 2f

/**
 * Circular artwork with the playback position drawn as an arc around it.
 *
 * The arc only reports progress. It takes no touches, so a drag that starts on the ring reaches the
 * pager and the scroll container like a drag anywhere else on the artwork. [content] is the artwork,
 * clipped to a circle and inset inside the ring.
 *
 * A circle inscribed in the same width shows about 21% less artwork than a square, before the ring
 * inset takes more.
 */
@Composable
fun CircularSeekArtwork(
    progress: Float,
    modifier: Modifier = Modifier,
    activeColor: Color = SonoraColors.OnArtwork,
    trackColor: Color = SonoraColors.OnArtwork.copy(alpha = 0.22f),
    ringWidth: Dp = 3.dp,
    ringInset: Dp = ARTWORK_SQUARE_INSET,
    /** Spin the artwork like a record. Only honoured while something is actually playing. */
    spinning: Boolean = false,
    flight: ArtworkFlight? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val shown = progress.coerceIn(0f, 1f)

    Box(
        modifier = modifier.aspectRatio(1f),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = ringWidth.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            val topLeft = Offset(inset, inset)

            drawArc(
                color = trackColor,
                startAngle = START_DEGREES,
                sweepAngle = SWEEP_DEGREES,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawArc(
                color = activeColor,
                startAngle = START_DEGREES,
                sweepAngle = SWEEP_DEGREES * shown,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }

        // Only the artwork turns. The arc measures position from a fixed start, so turning it with
        // the disc would make the progress unreadable.
        //
        // The angle accumulates rather than resetting: pausing cancels the effect and leaves the
        // value where it stopped, and resuming animates on from there, so a pause reads as a record
        // slowing to a halt rather than the art snapping back to upright.
        val angle = remember { Animatable(0f) }
        val lifecycleOwner = LocalLifecycleOwner.current
        LaunchedEffect(spinning, lifecycleOwner) {
            if (!spinning) return@LaunchedEffect
            // RESUMED, not STARTED: with the screen off or the app behind another window this
            // suspends, so a phone in a pocket during a workout is not animating a layer it cannot
            // show. The angle survives, so it picks up where it left off when you look again.
            lifecycleOwner.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                while (isActive) {
                    angle.animateTo(
                        targetValue = angle.value + 360f,
                        animationSpec = tween(ROTATION_PERIOD_MS, easing = LinearEasing),
                    )
                }
            }
        }

        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .padding(ringInset)
                    // Read inside the graphicsLayer lambda so the angle is sampled in the draw
                    // phase. Setting rotationZ from a recomposing value instead would rebuild this
                    // subtree every frame and re-request the artwork; this way one layer is
                    // transformed and nothing above it recomposes at all.
                    .artworkFlight(flight)
                    .graphicsLayer {
                        val turned = angle.value % 360f
                        rotationZ = flight?.rotation(turned) ?: turned
                    }
                    .artworkFlightClip(flight, CircleShape),
            content = content,
        )
    }
}

/** One full turn. Slow enough to read as a record rather than a spinner. */
private const val ROTATION_PERIOD_MS = 24_000
