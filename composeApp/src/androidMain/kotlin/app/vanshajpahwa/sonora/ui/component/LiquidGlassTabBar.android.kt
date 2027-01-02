package app.vanshajpahwa.sonora.ui.component

import android.os.SystemClock
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.MutatorMutex
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.coerceAtLeast
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.colorControls
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.ui.theme.LocalGlassStrength
import app.vanshajpahwa.sonora.ui.theme.LocalIsDarkTheme
import app.vanshajpahwa.sonora.ui.theme.typo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign
import app.vanshajpahwa.sonora.ui.theme.SonoraColors

private val CapsuleShape = SonoraShapes.Capsule
private val BarHeight = 64.dp
private val BlobHeight = 56.dp
private val SideTabHeight = 70.dp
private val BlobInset = 4.dp

/** How far the active pill is lifted above the bar it sits on: a white veil over the bar's own. */
private const val ACTIVE_PILL_LIFT = 0.22f

/**
 * iOS 26 / Kyant-style liquid sliding tab bar.
 *
 * Three stacked layers (bottom → top):
 *  1. a dark, luminance-adaptive glass **capsule** (the same [drawInteractiveGlass] as the MiniPlayer),
 *  2. a **frosted blob** that slides to the selected tab, squashing/stretching with
 *     drag velocity (`DampedDragAnimation`) — the selection indicator, and
 *  3. crisp **icons + labels** on top (so the active label stays sharp, unlike when
 *     the blob is drawn over it).
 *
 * Adapted from Kyant's `LiquidBottomTabs`/`DampedDragAnimation` to Sonora's
 * [BottomNavScreen]s and the bottom bar's luminance sampling. The bar fills the width it is
 * given and shares it equally between the tabs.
 *
 * @param layer shared graphics layer the capsule records into for luminance sampling.
 * @param luminance current sampled luminance (0..1) driving the glass brightness.
 * @param vertical stacks the tabs for the side of a wide window. Everything then moves up and down.
 * @param onTabSelected fired when the user taps a tab or drag-snaps the blob.
 */
@Composable
fun LiquidGlassTabBar(
    tabs: List<BottomNavScreen>,
    selectedTab: Int,
    backdrop: PlatformBackdrop,
    layer: GraphicsLayer,
    luminance: Float,
    modifier: Modifier = Modifier,
    vertical: Boolean = false,
    onTabSelected: (Int) -> Unit,
) {
    val tabsCount = tabs.size
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val animationScope = rememberCoroutineScope()
    val barInteraction = rememberGlassInteraction()
    val isDark = LocalIsDarkTheme.current
    val strength = LocalGlassStrength.current
    val pillEdge = remember(strength) { softGlassHighlight(strength) }

    BoxWithConstraints(
        modifier =
            modifier
                .then(
                    if (vertical) {
                        Modifier.width(SideBarWidth).height(SideTabHeight * tabsCount)
                    } else {
                        Modifier.height(BarHeight).fillMaxWidth()
                    },
                )
                // Press detection for the whole capsule lives on the outer Box — it's the common
                // ancestor of the glass, blob and tab Row, so it sees the touch on the Initial pass
                // before the children. The capsule glass sits underneath the Row and would never get
                // the event on its own; it only reads barInteraction to draw the scale + glow.
                .pointerInput(barInteraction) { barInteraction.detectPress(this) },
        contentAlignment = if (vertical) Alignment.TopStart else Alignment.CenterStart,
    ) {
        // The space one tab has along the bar.
        val tabLength = (if (vertical) maxHeight else maxWidth) / tabsCount
        val tabLengthPx = (if (vertical) constraints.maxHeight else constraints.maxWidth).toFloat() / tabsCount
        // The drag handler is remembered across size changes, so it reads the length through this.
        val latestTabLengthPx by rememberUpdatedState(tabLengthPx)

        var currentIndex by remember { mutableIntStateOf(selectedTab.coerceAtLeast(0)) }
        // [0] = a real drag happened (vs a pure tap) — keeps the blob from snapping back
        // and stealing a tab tap.
        val draggedFlag = remember { booleanArrayOf(false) }

        val dampedDrag =
            remember(animationScope, tabsCount) {
                DampedDragAnimation(
                    animationScope = animationScope,
                    initialValue = selectedTab.coerceAtLeast(0).toFloat(),
                    valueRange = 0f..(tabsCount - 1).toFloat(),
                    visibilityThreshold = 0.001f,
                    initialScale = 1f,
                    // On press the blob inflates from 56dp up to ~76dp — past the 64dp bar height — so it
                    // visibly bulges out of the capsule row (Apple Music style), then springs back on release.
                    pressedScale = 76f / 56f,
                    onDragStarted = { draggedFlag[0] = false },
                    onDragStopped = {
                        if (draggedFlag[0]) {
                            val target = targetValue.roundToInt().coerceIn(0, tabsCount - 1)
                            currentIndex = target
                            // Always snap the blob to a tab — even if the rounded target is unchanged —
                            // otherwise `value` settles mid-slide and the blob sticks after release.
                            animateToValue(target.toFloat())
                        }
                    },
                    onDrag = { _, dragAmount ->
                        val moved = if (vertical) dragAmount.y else dragAmount.x
                        if (moved != 0f) draggedFlag[0] = true
                        val lengthPx = latestTabLengthPx
                        if (lengthPx > 0f) {
                            updateValue(
                                (targetValue + moved / lengthPx * if (vertical || isLtr) 1f else -1f)
                                    .coerceIn(0f, (tabsCount - 1).toFloat()),
                            )
                        }
                    },
                )
            }

        // Keep the blob in sync when selection changes from outside (e.g. back stack).
        LaunchedEffect(selectedTab) {
            if (selectedTab >= 0 && currentIndex != selectedTab) currentIndex = selectedTab
        }
        // Drive navigation + blob animation from the internal current index.
        LaunchedEffect(dampedDrag) {
            snapshotFlow { currentIndex }
                .drop(1)
                .collectLatest { index ->
                    dampedDrag.animateToValue(index.toFloat())
                    // Taps already navigate directly from onClick; only drag-snap navigates here
                    // (prevents a double onTabSelected and avoids the dropped-tap race).
                    if (draggedFlag[0]) onTabSelected(index)
                }
        }

        // 1) Dark frosted glass capsule — the exact same glass the MiniPlayer uses, so the bottom
        // bar and the mini player read as one material (drawInteractiveGlass, no white veil).
        // barInteraction makes the whole capsule respond to a press (scale + touch glow) like iOS;
        // it's observe-only, so tab taps and the blob drag keep working.
        Box(
            Modifier
                .matchParentSize()
                .drawInteractiveGlass(
                    isDark = isDark,
                    backdrop = backdrop,
                    layer = layer,
                    luminanceAnimation = luminance,
                    shape = CapsuleShape,
                    interaction = barInteraction,
                    strength = strength,
                    carriesText = true,
                ),
        )

        // 2) Frosted blob selection indicator — slides behind the icons.
        Box(
            Modifier
                .graphicsLayer {
                    // Per-tab slot start + a symmetric inset, so the pill keeps equal padding on
                    // both the first and last tab.
                    if (vertical) {
                        translationX = BlobInset.toPx() * if (isLtr) 1f else -1f
                        translationY = dampedDrag.value * tabLengthPx + BlobInset.toPx()
                    } else {
                        translationX =
                            (if (isLtr) dampedDrag.value else (tabsCount - 1) - dampedDrag.value) * tabLengthPx +
                            BlobInset.toPx()
                    }
                }.drawBackdrop(
                    backdrop = backdrop,
                    shape = { CapsuleShape },
                    effects = {
                        val l = (luminance * 2f - 1f).let { sign(it) * it * it }
                        val progress = dampedDrag.pressProgress
                        vibrancy()
                        colorControls(
                            brightness = 0.05f,
                            contrast = 1f,
                            saturation = 1.5f,
                        )
                        // A little wider than the bar's blur, so the pill reads as its own frosted
                        // surface and not as a lighter patch of the bar. A factor, not a fixed
                        // amount, so the pill stays clear at the Clear strength.
                        blur(strength.blurRadius.toPx() * (1.33f + 0.25f * l))
                        lens(10f.dp.toPx() * progress, 14f.dp.toPx() * progress, chromaticAberration = true)
                    },
                    highlight = { pillEdge },
                    shadow = { Shadow(radius = 4f.dp, alpha = 0.4f) },
                    innerShadow = {
                        val progress = dampedDrag.pressProgress
                        InnerShadow(radius = 8f.dp * progress, alpha = progress)
                    },
                    layerBlock = {
                        scaleX = dampedDrag.scaleX
                        scaleY = dampedDrag.scaleY
                        val velocity = dampedDrag.velocity / 10f
                        val stretch = 1f - (velocity * 0.75f).fastCoerceIn(-0.2f, 0.2f)
                        val squash = 1f - (velocity * 0.25f).fastCoerceIn(-0.2f, 0.2f)
                        if (vertical) {
                            scaleY /= stretch
                            scaleX *= squash
                        } else {
                            scaleX /= stretch
                            scaleY *= squash
                        }
                    },
                    onDrawSurface = {
                        if (isDark) {
                            // The bar's own veil first and a white lift over it, so the pill is the
                            // brighter of the two whatever is behind them.
                            drawRect(SonoraColors.GlassShade.copy(alpha = strength.barTintAlphaFor(luminance, true)))
                            drawRect(SonoraColors.GlassLight.copy(alpha = ACTIVE_PILL_LIFT))
                        } else {
                            // The light bar is already near white, so there is nothing brighter to
                            // lift to: a faint grey veil and the shadow separate the pill instead.
                            drawRect(SonoraColors.GlassLight.copy(alpha = strength.barTintAlphaFor(luminance, false)))
                            val lumNorm = ((luminance - 0.3f) / 0.5f).coerceIn(0f, 1f)
                            drawRect(SonoraColors.GlassShade.copy(alpha = lerp(0.06f, 0.14f, lumNorm)))
                        }
                    },
                ).then(
                    if (vertical) {
                        Modifier.width(SideBarWidth - BlobInset * 2).height((tabLength - BlobInset * 2).coerceAtLeast(0.dp))
                    } else {
                        Modifier.width((tabLength - BlobInset * 2).coerceAtLeast(0.dp)).height(BlobHeight)
                    },
                ),
        )

        // 3) Crisp icons + labels on top, carrying the blob drag gesture.
        val tab: @Composable (Int, Modifier) -> Unit = { position, tabModifier ->
                LiquidGlassTab(
                    screen = tabs[position],
                    selected = currentIndex == position,
                    modifier = tabModifier,
                ) {
                    if (position == currentIndex) {
                        // Re-tapping the active tab: snapshotFlow won't fire (state unchanged),
                        // so call onTabSelected directly to keep the reload / scroll-to-top behaviour.
                        onTabSelected(position)
                    } else {
                        // Navigate immediately on tap. Don't route this through snapshotFlow: a
                        // concurrent drag-stop on the same Row can reset currentIndex back before the
                        // flow emits, which silently drops the tap (observed: currentIndex stuck at 0).
                        currentIndex = position
                        onTabSelected(position)
                    }
                }
        }
        // No padding here: the tabs share the full length equally, so each icon's centre lines up
        // with the blob's per-tab slot.
        if (vertical) {
            Column(Modifier.matchParentSize().then(dampedDrag.modifier)) {
                tabs.indices.forEach { tab(it, Modifier.weight(1f).fillMaxWidth()) }
            }
        } else {
            Row(Modifier.matchParentSize().then(dampedDrag.modifier), verticalAlignment = Alignment.CenterVertically) {
                tabs.indices.forEach { tab(it, Modifier.weight(1f)) }
            }
        }
    }
}

internal const val GLASS_BAR_INACTIVE_ALPHA = 0.85f

/**
 * The colour of icons and labels on the glass bar. The bar's veil is black on the dark theme and
 * white on the light one, so the content is the opposite whatever scrolls behind the bar.
 */
@Composable
internal fun glassBarContentColor(): Color =
    if (LocalIsDarkTheme.current) SonoraColors.GlassLight else MaterialTheme.colorScheme.onSurface

@Composable
private fun LiquidGlassTab(
    screen: BottomNavScreen,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    // Full strength on the bright pill, dimmed elsewhere: the accent colour loses its contrast once
    // the surface under the active tab is lifted toward white.
    val onBar = glassBarContentColor()
    val color = if (selected) onBar else onBar.copy(alpha = GLASS_BAR_INACTIVE_ALPHA)
    Column(
        modifier
            .fillMaxHeight()
            .clip(CapsuleShape)
            .clickable(
                interactionSource = null,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            ).semantics { this.selected = selected },
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CompositionLocalProvider(LocalContentColor provides color) {
            screen.icon(selected)
            Text(
                text = stringResource(screen.title),
                style = typo().bodySmall,
                color = color,
                maxLines = 1,
            )
        }
    }
}

/**
 * Spring-damped 1-D drag animation: tracks a continuous [value] across the tab
 * range, the drag [velocity] (for squash/stretch), a [pressProgress] (rest → lifted
 * glass) and decoupled [scaleX]/[scaleY] springs. Project-local port of Kyant's
 * catalog `DampedDragAnimation` (uses [withFrameNanos] for `awaitFrame` and
 * [SystemClock] for velocity timestamps).
 */
class DampedDragAnimation(
    private val animationScope: CoroutineScope,
    val initialValue: Float,
    val valueRange: ClosedRange<Float>,
    val visibilityThreshold: Float,
    val initialScale: Float,
    val pressedScale: Float,
    val onDragStarted: DampedDragAnimation.(position: Offset) -> Unit,
    val onDragStopped: DampedDragAnimation.() -> Unit,
    val onDrag: DampedDragAnimation.(size: IntSize, dragAmount: Offset) -> Unit,
) {
    private val valueAnimationSpec = spring(1f, 1000f, visibilityThreshold)
    private val velocityAnimationSpec = spring(0.5f, 300f, visibilityThreshold * 10f)
    private val pressProgressAnimationSpec = spring(1f, 1000f, 0.001f)
    private val scaleXAnimationSpec = spring(0.6f, 250f, 0.001f)
    private val scaleYAnimationSpec = spring(0.7f, 250f, 0.001f)

    private val valueAnimation = Animatable(initialValue, visibilityThreshold)
    private val velocityAnimation = Animatable(0f, 5f)
    private val pressProgressAnimation = Animatable(0f, 0.001f)
    private val scaleXAnimation = Animatable(initialScale, 0.001f)
    private val scaleYAnimation = Animatable(initialScale, 0.001f)

    private val mutatorMutex = MutatorMutex()
    private val velocityTracker = VelocityTracker()

    val value: Float get() = valueAnimation.value
    val targetValue: Float get() = valueAnimation.targetValue
    val pressProgress: Float get() = pressProgressAnimation.value
    val scaleX: Float get() = scaleXAnimation.value
    val scaleY: Float get() = scaleYAnimation.value
    val velocity: Float get() = velocityAnimation.value

    val modifier: Modifier =
        Modifier.pointerInput(Unit) {
            inspectDragGestures(
                onDragStart = { down ->
                    onDragStarted(down.position)
                    press()
                },
                onDragEnd = {
                    onDragStopped()
                    release()
                },
                onDragCancel = {
                    onDragStopped()
                    release()
                },
            ) { _, dragAmount ->
                onDrag(size, dragAmount)
            }
        }

    fun press() {
        velocityTracker.resetTracking()
        animationScope.launch {
            launch { pressProgressAnimation.animateTo(1f, pressProgressAnimationSpec) }
            launch { scaleXAnimation.animateTo(pressedScale, scaleXAnimationSpec) }
            launch { scaleYAnimation.animateTo(pressedScale, scaleYAnimationSpec) }
        }
    }

    fun release() {
        animationScope.launch {
            withFrameNanos {}
            if (value != targetValue) {
                val threshold = (valueRange.endInclusive - valueRange.start) * 0.025f
                snapshotFlow { valueAnimation.value }
                    .filter { abs(it - valueAnimation.targetValue) < threshold }
                    .first()
            }
            launch { pressProgressAnimation.animateTo(0f, pressProgressAnimationSpec) }
            launch { scaleXAnimation.animateTo(initialScale, scaleXAnimationSpec) }
            launch { scaleYAnimation.animateTo(initialScale, scaleYAnimationSpec) }
        }
    }

    fun updateValue(value: Float) {
        val target = value.coerceIn(valueRange.start, valueRange.endInclusive)
        animationScope.launch {
            valueAnimation.animateTo(target, valueAnimationSpec) { updateVelocity() }
        }
    }

    fun animateToValue(value: Float) {
        animationScope.launch {
            mutatorMutex.mutate {
                press()
                val target = value.coerceIn(valueRange.start, valueRange.endInclusive)
                launch { valueAnimation.animateTo(target, valueAnimationSpec) }
                if (velocity != 0f) {
                    launch { velocityAnimation.animateTo(0f, velocityAnimationSpec) }
                }
                release()
            }
        }
    }

    private fun updateVelocity() {
        velocityTracker.addPosition(SystemClock.uptimeMillis(), Offset(value, 0f))
        val targetVelocity =
            velocityTracker.calculateVelocity().x / (valueRange.endInclusive - valueRange.start)
        animationScope.launch { velocityAnimation.animateTo(targetVelocity, velocityAnimationSpec) }
    }
}