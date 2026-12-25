package app.vanshajpahwa.sonora.ui.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material.ripple.createRippleModifierNode
import androidx.compose.material3.LocalContentColor
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DelegatingNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.TraversableNode
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.findNearestAncestor
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.Dp
import app.vanshajpahwa.sonora.ui.theme.LocalReduceMotion
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.TimeSource

private const val PRESSED_SCALE = 0.96f

// A tap in a scrolling list reports its press and its release inside one frame. The shrink is held
// this long from the press, so a tap that short still shows.
private const val MIN_PRESS_MILLIS = 90L

// A float spring settles within 0.01 by default. That is a quarter of the whole travel here, and
// the scale would visibly jump the last of the way.
private const val SCALE_THRESHOLD = 0.0005f

private val PressSpec: SpringSpec<Float> =
    spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium,
        visibilityThreshold = SCALE_THRESHOLD,
    )

private val ReleaseSpec: SpringSpec<Float> =
    spring(
        dampingRatio = Spring.DampingRatioLowBouncy,
        stiffness = Spring.StiffnessMedium,
        visibilityThreshold = SCALE_THRESHOLD,
    )

// The opacities Material 3 gives its own ripple.
private val PressRippleAlpha =
    RippleAlpha(draggedAlpha = 0.16f, focusedAlpha = 0.1f, hoveredAlpha = 0.08f, pressedAlpha = 0.1f)
private val PressRippleAlphaProvider: () -> RippleAlpha = { PressRippleAlpha }

/**
 * The app's default indication: the Material ripple, and the content shrinking a little while
 * pressed. [app.vanshajpahwa.sonora.ui.theme.AppTheme] provides it as `LocalIndication`, so every
 * `clickable` without an indication of its own gets both.
 *
 * An indication draws what comes after the `clickable` in the modifier chain. A fill or a clip
 * placed before it stays still and only the content inside shrinks. Where the whole element should
 * shrink, put [pressScale] at the head of the chain instead and give the `clickable` a plain
 * `ripple()`, or both would scale the content.
 */
val RippleScaleIndication: IndicationNodeFactory = PressScaleIndication(withRipple = true)

/** The shrink alone, for an element that already shows its pressed state another way. */
val ScaleIndication: IndicationNodeFactory = PressScaleIndication(withRipple = false)

/**
 * Shrinks this element a little while [interactionSource] reports a press and springs it back on
 * release. Give the same source to the element's `clickable` or button.
 *
 * The scale is applied while drawing, so a press never recomposes or remeasures anything, and a
 * press that lands on a child with a source of its own leaves this element alone.
 */
fun Modifier.pressScale(interactionSource: InteractionSource): Modifier = this then PressScaleElement(interactionSource)

/**
 * Marks a surface that already moves when it or anything on it is pressed, such as interactive
 * liquid glass, which swells under the finger. Nothing after this in the chain and nothing inside
 * the element shrinks on a press, so one touch never moves the same thing two ways.
 */
fun Modifier.ownPressResponse(): Modifier = this then OwnPressResponseElement

private object OwnPressResponseKey

private object OwnPressResponseElement : ModifierNodeElement<OwnPressResponseNode>() {
    override fun create(): OwnPressResponseNode = OwnPressResponseNode()

    override fun update(node: OwnPressResponseNode) {}

    override fun InspectorInfo.inspectableProperties() {
        name = "ownPressResponse"
    }

    override fun equals(other: Any?): Boolean = other === this

    override fun hashCode(): Int = 1
}

private class OwnPressResponseNode :
    Modifier.Node(),
    TraversableNode {
    override val traverseKey: Any = OwnPressResponseKey
}

private class PressScaleIndication(
    private val withRipple: Boolean,
) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode = PressScaleNode(interactionSource, withRipple)

    override fun equals(other: Any?): Boolean = other is PressScaleIndication && other.withRipple == withRipple

    override fun hashCode(): Int = withRipple.hashCode()
}

private data class PressScaleElement(
    val interactionSource: InteractionSource,
) : ModifierNodeElement<PressScaleNode>() {
    override fun create(): PressScaleNode = PressScaleNode(interactionSource, withRipple = false)

    override fun update(node: PressScaleNode) {
        node.updateInteractionSource(interactionSource)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "pressScale"
        properties["interactionSource"] = interactionSource
    }
}

private class PressScaleNode(
    private var interactionSource: InteractionSource,
    withRipple: Boolean,
) : DelegatingNode(),
    DrawModifierNode,
    CompositionLocalConsumerModifierNode {
    // The ripple is a delegate so it is attached and measured with this node, but a node that
    // draws is asked to draw alone, without its delegates. Its draw is called from draw() below,
    // inside the scale, and it draws the content itself.
    private val ripple: DrawModifierNode? =
        if (withRipple) {
            delegate(
                createRippleModifierNode(
                    interactionSource = interactionSource,
                    bounded = true,
                    radius = Dp.Unspecified,
                    color = ColorProducer { currentValueOf(LocalContentColor) },
                    rippleAlpha = PressRippleAlphaProvider,
                ),
            ) as? DrawModifierNode
        } else {
            null
        }

    // Created on the first press. An element that is never pressed holds no animation state, and
    // draw() reads no snapshot state for it.
    private var pressAnimation: Animatable<Float, AnimationVector1D>? = null
    private var pressedAt = TimeSource.Monotonic.markNow()
    private var collectJob: Job? = null
    private var animationJob: Job? = null

    override fun onAttach() {
        collectInteractions()
    }

    override fun onDetach() {
        // A node reused by a lazy list must not come back still shrunk.
        pressAnimation = null
    }

    fun updateInteractionSource(source: InteractionSource) {
        if (source == interactionSource) return
        interactionSource = source
        if (!isAttached) return
        collectJob?.cancel()
        animationJob?.cancel()
        if (pressAnimation != null) {
            pressAnimation = null
            invalidateDraw()
        }
        collectInteractions()
    }

    private fun collectInteractions() {
        collectJob =
            coroutineScope.launch {
                interactionSource.interactions.collect { interaction ->
                    when (interaction) {
                        is PressInteraction.Press -> press()
                        is PressInteraction.Release -> release(hold = true)
                        // A press that turned into a scroll or a drag goes straight back.
                        is PressInteraction.Cancel -> release(hold = false)
                    }
                }
            }
    }

    private fun press() {
        if (currentValueOf(LocalReduceMotion)) return
        if (findNearestAncestor(OwnPressResponseKey) != null) return
        val animation =
            pressAnimation ?: Animatable(1f).also {
                pressAnimation = it
                invalidateDraw()
            }
        pressedAt = TimeSource.Monotonic.markNow()
        animationJob?.cancel()
        animationJob = coroutineScope.launch { animation.animateTo(PRESSED_SCALE, PressSpec) }
    }

    private fun release(hold: Boolean) {
        val animation = pressAnimation ?: return
        // The shrink keeps running through the hold. Animating back takes over from it.
        animationJob =
            coroutineScope.launch {
                if (hold) {
                    val remaining = MIN_PRESS_MILLIS - pressedAt.elapsedNow().inWholeMilliseconds
                    if (remaining > 0) delay(remaining)
                }
                animation.animateTo(1f, ReleaseSpec)
            }
    }

    override fun ContentDrawScope.draw() {
        val value = pressAnimation?.value ?: 1f
        if (value == 1f) {
            drawRippleAndContent()
        } else {
            scale(value) { this@draw.drawRippleAndContent() }
        }
    }

    private fun ContentDrawScope.drawRippleAndContent() {
        val ripple = ripple
        if (ripple != null) ripple.drawIn(this) else drawContent()
    }
}

// Outside the node on purpose. Inside it two draw nodes are in scope, the node and its ripple, and
// a bare draw() could resolve to the node itself and never return.
private fun DrawModifierNode.drawIn(scope: ContentDrawScope) {
    with(scope) { draw() }
}
