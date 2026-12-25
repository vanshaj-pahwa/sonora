package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.isUnspecified
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionOnScreen
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.util.lerp
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes

/**
 * Where the mini player's artwork is, so the player can grow its own artwork out of that spot and
 * shrink it back there.
 *
 * The position is on screen and not in a window, because the player is a bottom sheet in a window
 * of its own.
 */
object MiniPlayerArtwork {
    private class Report(
        val owner: Any,
        val bounds: Rect,
    )

    private var reports by mutableStateOf(emptyList<Report>())

    /**
     * Null with no mini player on screen. With two composed it is the one that came first: the bar
     * under the player, not the copy inside the queue sheet.
     */
    val boundsOnScreen: Rect?
        get() = reports.firstOrNull()?.bounds

    fun report(
        owner: Any,
        coordinates: LayoutCoordinates,
    ) {
        val topLeft = coordinates.positionOnScreen()
        if (topLeft.isUnspecified) return
        val bounds = Rect(topLeft, coordinates.size.toSize())
        val current = reports
        val index = current.indexOfFirst { it.owner === owner }
        if (index >= 0 && current[index].bounds == bounds) return
        val report = Report(owner, bounds)
        reports = if (index >= 0) current.toMutableList().also { it[index] = report } else current + report
    }

    fun clear(owner: Any) {
        reports = reports.filterNot { it.owner === owner }
    }
}

/** Put on the mini player's artwork, ahead of its clip. */
@Composable
fun Modifier.miniPlayerArtworkSource(): Modifier {
    val owner = remember { Any() }
    DisposableEffect(owner) {
        onDispose { MiniPlayerArtwork.clear(owner) }
    }
    return onGloballyPositioned { MiniPlayerArtwork.report(owner, it) }
}

/**
 * Moves the player's artwork between the mini player's artwork and its own place as the player
 * sheet opens and closes. It follows the sheet's position, so it also follows a finger dragging
 * the sheet down.
 *
 * The artwork that flies is the player's own, recorded into a layer where it rests and drawn from
 * that layer over the rest of the sheet while it is away. There is no second copy to line up, and
 * with the sheet open it is back in its place untouched. A sheet cannot draw above its own top
 * edge, so while that edge is still below the mini player's artwork the artwork waits exactly over
 * it and the edge uncovers it.
 *
 * Positions are written while laying out and read while drawing. A frame of the move recomposes
 * nothing.
 */
@Stable
class ArtworkFlight {
    /**
     * False while the artwork is not where the player rests it, as when the page under it is
     * scrolled. The sheet then opens and closes with the artwork fixed in it. Read while drawing.
     */
    var canFly: () -> Boolean by mutableStateOf({ true })

    private var sheet: LayoutCoordinates? = null

    // The sheet's top left on screen now, and its top once it is open.
    private var sheetLeft by mutableFloatStateOf(0f)
    private var sheetTop by mutableFloatStateOf(Float.NaN)
    private var openTop by mutableFloatStateOf(0f)

    // The centre of the artwork's slot, from the sheet's top left.
    private var slotCenter by mutableStateOf(Offset.Unspecified)
    private var slotSize by mutableStateOf(Size.Zero)
    private var artWidth by mutableFloatStateOf(0f)

    private var layer: GraphicsLayer? by mutableStateOf(null)

    // The artwork's own draw reads this and not the fraction, so it is redrawn when a flight
    // starts and ends and not on every frame of one.
    internal val isFlying: Boolean by derivedStateOf { fraction() < 1f }

    /** 0 with the artwork on the mini player's, 1 with it at rest in the player. */
    fun fraction(): Float {
        val mini = MiniPlayerArtwork.boundsOnScreen ?: return 1f
        val top = sheetTop
        if (layer == null || top.isNaN() || artWidth <= 0f || slotCenter.isUnspecified || !canFly()) return 1f
        // How far the sheet's top drops from open before it reaches the mini player's artwork.
        // Past that the artwork stays put and the sheet's edge covers it.
        val travel = mini.top - openTop
        if (travel <= 0f) return 1f
        return (1f - (top - openTop) / travel).coerceIn(0f, 1f)
    }

    private fun scaleAt(
        fraction: Float,
        mini: Rect,
    ): Float = lerp(mini.width / artWidth, 1f, fraction)

    /**
     * The radius to clip the artwork with, in its own pixels, so that what is seen goes from the
     * mini player's corner to [rest] as the artwork grows. The artwork is drawn scaled, so the
     * radius it is given is the one wanted on screen divided by that scale.
     */
    fun cornerRadius(
        rest: Float,
        density: Density,
    ): Float {
        val fraction = fraction()
        if (fraction >= 1f) return rest
        val mini = MiniPlayerArtwork.boundsOnScreen ?: return rest
        // The mini player clips its artwork to this shape.
        val miniRadius = SonoraShapes.Container.topStart.toPx(mini.size, density)
        return lerp(miniRadius, rest, fraction) / scaleAt(fraction, mini)
    }

    /**
     * [rest] degrees with the artwork in the player, turning the short way to upright as it nears
     * the mini player, whose artwork never turns.
     */
    fun rotation(rest: Float): Float {
        val fraction = fraction()
        if (fraction >= 1f) return rest
        return (if (rest > 180f) rest - 360f else rest) * fraction
    }

    internal fun attach(layer: GraphicsLayer) {
        this.layer = layer
    }

    internal fun detach(layer: GraphicsLayer) {
        if (this.layer === layer) this.layer = null
    }

    internal fun onSheetPositioned(coordinates: LayoutCoordinates) {
        sheet = coordinates
        val position = coordinates.positionOnScreen()
        if (position.isUnspecified) return
        val window = coordinates.findRootCoordinates()
        val windowTop = window.positionOnScreen().y
        if (windowTop.isNaN()) return
        // An open sheet sits on the bottom of its window. Were it to rest higher than this, the
        // flight would end a little early and the artwork ride the last of the way in its place.
        openTop = windowTop + window.size.height - coordinates.size.height
        sheetLeft = position.x
        sheetTop = position.y
    }

    internal fun onSlotPositioned(
        coordinates: LayoutCoordinates,
        artInset: Float,
    ) {
        val sheet = sheet?.takeIf { it.isAttached } ?: return
        val size = coordinates.size.toSize()
        slotCenter = sheet.localPositionOf(coordinates, Offset(size.width / 2f, size.height / 2f))
        slotSize = size
        artWidth = size.width - 2f * artInset
    }

    /** Draws the artwork where it is on its way. Nothing is drawn with it at rest. */
    internal fun drawFlyingArtwork(scope: DrawScope) {
        val layer = layer ?: return
        val fraction = fraction()
        if (fraction >= 1f) return
        val mini = MiniPlayerArtwork.boundsOnScreen ?: return
        val factor = scaleAt(fraction, mini)
        // A straight line on screen from one spot to the other, wherever the sheet is. The scope
        // starts at the sheet's top left, which is moving, so that is taken off again.
        val centerX = lerp(mini.center.x, sheetLeft + slotCenter.x, fraction) - sheetLeft
        val centerY = lerp(mini.center.y, openTop + slotCenter.y, fraction) - sheetTop
        with(scope) {
            translate(centerX - factor * slotSize.width / 2f, centerY - factor * slotSize.height / 2f) {
                scale(factor, factor, pivot = Offset.Zero) {
                    drawLayer(layer)
                }
            }
        }
    }
}

/**
 * Put on the root of the player sheet's content, which starts at the sheet's top left and ends at
 * its bottom.
 */
fun Modifier.artworkFlightSheet(flight: ArtworkFlight?): Modifier =
    if (flight == null) this else onGloballyPositioned { flight.onSheetPositioned(it) }

/**
 * Put on an element that fills the sheet's content root and comes after the player in it. It draws
 * the artwork over the player while the artwork is away from its place, in a layer of its own so a
 * frame of the flight redraws this and nothing under it.
 */
fun Modifier.artworkFlightOverlay(flight: ArtworkFlight): Modifier =
    graphicsLayer {}.drawBehind { flight.drawFlyingArtwork(this) }

/**
 * Put on the artwork that flies, ahead of its shadow, clip and rotation. The artwork is drawn into
 * a layer, and from that layer in its place whenever it is not on its way.
 *
 * @param artInset how far the picture sits inside this element on every side. The picture, not
 * the element, is what lands on the mini player's artwork.
 */
@Composable
fun Modifier.artworkFlight(
    flight: ArtworkFlight?,
    artInset: Dp = 0.dp,
): Modifier {
    if (flight == null) return this
    val layer = rememberGraphicsLayer()
    DisposableEffect(flight, layer) {
        flight.attach(layer)
        onDispose { flight.detach(layer) }
    }
    val inset = with(LocalDensity.current) { artInset.toPx() }
    return onGloballyPositioned { flight.onSlotPositioned(it, inset) }
        .drawWithContent {
            layer.record { this@drawWithContent.drawContent() }
            if (!flight.isFlying) drawLayer(layer)
        }
}

/**
 * Clips the flying artwork to [restShape] at rest, and on its way to a corner that goes from the
 * mini player's to that shape's. Without a [flight] it is a plain clip.
 */
fun Modifier.artworkFlightClip(
    flight: ArtworkFlight?,
    restShape: CornerBasedShape,
): Modifier =
    if (flight == null) {
        clip(restShape)
    } else {
        graphicsLayer {
            clip = true
            val rest = restShape.topStart.toPx(size, this)
            val radius = flight.cornerRadius(rest, this)
            shape = if (radius == rest) restShape else RoundedCornerShape(radius)
        }
    }
