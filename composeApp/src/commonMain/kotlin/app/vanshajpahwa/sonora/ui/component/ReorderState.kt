package app.vanshajpahwa.sonora.ui.component

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitLongPressOrCancellation
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import app.vanshajpahwa.sonora.ui.theme.LocalReduceMotion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Drag to reorder for a lazy list whose rows make room while the drag is going on.
 *
 * The data is not touched until the drop. Until then the list shows its rows in a preview order:
 * the row at [origin] sits at [target], and [reorderedRow] says which row belongs in each place.
 * After the drop the preview stays up until the owner calls [release] with the new data in hand, so
 * the old order never shows in between.
 *
 * Row keys must follow the item and not its position, or the rows cannot be animated.
 */
class ReorderState internal constructor(
    private val list: LazyListState,
    private val scope: CoroutineScope,
    private val edge: Float,
    private val maxSpeed: Float,
    private val reduceMotion: () -> Boolean,
    private val canLift: (row: Int) -> Boolean,
    private val canDrop: (origin: Int, target: Int) -> Boolean,
    private val onDrop: (from: Int, to: Int) -> Unit,
) {
    var origin by mutableIntStateOf(NONE)
        private set
    var target by mutableIntStateOf(NONE)
        private set
    private var isDragging by mutableStateOf(false)
    private var isWaiting by mutableStateOf(false)

    // Where the top of the lifted row is in the viewport, following the finger exactly.
    private var liftedTop by mutableFloatStateOf(0f)
    private var liftedKey: Any? = null
    private var settlingRow by mutableIntStateOf(NONE)
    private var settlingOffset by mutableFloatStateOf(0f)
    private var settleJob: Job? = null
    private var scrollJob: Job? = null
    private var waitJob: Job? = null

    /** True while the preview order is up, during which the owner must keep showing the same rows. */
    val isHolding: Boolean get() = isDragging || isWaiting

    internal val liftedRow: Int get() = if (isDragging) target else settlingRow

    private fun rowInfo(row: Int): LazyListItemInfo? = list.layoutInfo.visibleItemsInfo.firstOrNull { it.index == row }

    /** How far the lifted row is drawn from its place in the list. Read it while drawing. */
    internal fun liftedOffset(): Float =
        if (isDragging) {
            rowInfo(target)?.takeIf { it.key == liftedKey }?.let { liftedTop - it.offset } ?: 0f
        } else {
            settlingOffset
        }

    /** Lifts the row at [y] in the viewport. False when there is none that may be moved. */
    fun start(y: Float): Boolean {
        if (isHolding) return false
        val item =
            list.layoutInfo.visibleItemsInfo.firstOrNull { y >= it.offset && y < it.offset + it.size } ?: return false
        if (!canLift(item.index)) return false
        settleJob?.cancel()
        settlingRow = NONE
        origin = item.index
        target = item.index
        liftedKey = item.key
        liftedTop = item.offset.toFloat()
        isDragging = true
        scrollJob = scope.launch { scrollAtEdges() }
        return true
    }

    fun drag(dy: Float) {
        if (!isDragging) return
        val size = rowInfo(target)?.size ?: 0
        val info = list.layoutInfo
        // Half a row may leave the viewport and no more, so the lifted row is always composed.
        liftedTop =
            (liftedTop + dy).coerceIn(
                info.viewportStartOffset - size / 2f,
                (info.viewportEndOffset - size / 2f).coerceAtLeast(info.viewportStartOffset.toFloat()),
            )
        updateTarget()
    }

    fun drop() {
        if (!isDragging) return
        val from = origin
        val to = target
        settle(to, liftedOffset())
        if (from == to) {
            clearOrder()
            return
        }
        isWaiting = true
        waitJob?.cancel()
        // The new data normally arrives within a frame or two. This covers a move that was refused.
        waitJob =
            scope.launch {
                delay(MAX_WAIT_MILLIS)
                release()
            }
        onDrop(from, to)
    }

    fun cancel() {
        if (!isDragging) return
        endDrag()
        clearOrder()
    }

    /** Takes the preview order down once the list holds the dropped order itself. */
    fun release() {
        if (!isWaiting) return
        waitJob?.cancel()
        clearOrder()
    }

    private fun endDrag() {
        isDragging = false
        scrollJob?.cancel()
    }

    private fun clearOrder() {
        isWaiting = false
        origin = NONE
        target = NONE
    }

    private fun settle(
        row: Int,
        from: Float,
    ) {
        endDrag()
        if (reduceMotion()) return
        settlingRow = row
        settlingOffset = from
        settleJob =
            scope.launch {
                animate(from, 0f, animationSpec = spring(stiffness = Spring.StiffnessMedium)) { value, _ ->
                    settlingOffset = value
                }
                settlingRow = NONE
            }
    }

    private fun updateTarget() {
        val lifted = rowInfo(target) ?: return
        // The list has not been laid out in the last preview order yet, so its offsets are old.
        if (lifted.key != liftedKey) return
        val bottom = liftedTop + lifted.size
        val rows = list.layoutInfo.visibleItemsInfo
        val next =
            rows.lastOrNull { it.index > target && bottom > it.offset + it.size / 2f && canDrop(origin, it.index) }
                ?: rows.firstOrNull { it.index < target && liftedTop < it.offset + it.size / 2f && canDrop(origin, it.index) }
                ?: return
        // The list keeps its first visible row in place by key, so when that row is one of those
        // changing places the whole list would scroll along with it.
        val first = list.firstVisibleItemIndex
        if (first in minOf(target, next.index)..maxOf(target, next.index)) {
            list.requestScrollToItem(first, list.firstVisibleItemScrollOffset)
        }
        target = next.index
    }

    /** Scrolls while the lifted row is held near an edge, faster the closer it gets. */
    private suspend fun scrollAtEdges() {
        var last = 0L
        while (scope.isActive && isDragging) {
            withFrameNanos { now ->
                val seconds = if (last == 0L) 0f else ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                last = now
                val size = rowInfo(target)?.size ?: 0
                val info = list.layoutInfo
                val above = info.viewportStartOffset + edge - liftedTop
                val below = liftedTop + size - (info.viewportEndOffset - edge)
                val speed =
                    when {
                        above > 0f -> -maxSpeed * (above / edge).coerceAtMost(1f)
                        below > 0f -> maxSpeed * (below / edge).coerceAtMost(1f)
                        else -> 0f
                    }
                if (speed != 0f && seconds > 0f) {
                    list.dispatchRawDelta(speed * seconds)
                    updateTarget()
                }
            }
        }
    }

    companion object {
        const val NONE = -1
        private const val MAX_WAIT_MILLIS = 1000L
    }
}

/** The row that belongs at [place] while the row at [origin] is previewed at [target]. */
fun reorderedRow(
    place: Int,
    origin: Int,
    target: Int,
): Int =
    when {
        origin == ReorderState.NONE || origin == target -> place
        place == target -> origin
        place in origin until target -> place + 1
        place in (target + 1)..origin -> place - 1
        else -> place
    }

@Composable
fun rememberReorderState(
    list: LazyListState,
    canLift: (row: Int) -> Boolean,
    canDrop: (origin: Int, target: Int) -> Boolean,
    onDrop: (from: Int, to: Int) -> Unit,
): ReorderState {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val latestCanLift by rememberUpdatedState(canLift)
    val latestCanDrop by rememberUpdatedState(canDrop)
    val latestOnDrop by rememberUpdatedState(onDrop)
    val reduceMotion by rememberUpdatedState(LocalReduceMotion.current)
    return remember(list, density) {
        ReorderState(
            list = list,
            scope = scope,
            edge = with(density) { 72.dp.toPx() },
            maxSpeed = with(density) { 900.dp.toPx() },
            reduceMotion = { reduceMotion },
            canLift = { latestCanLift(it) },
            canDrop = { origin, target -> latestCanDrop(origin, target) },
            onDrop = { from, to -> latestOnDrop(from, to) },
        )
    }
}

/**
 * Moves the lifted row with the finger and drops it on release. Read on the Initial pass, ahead of
 * the list: on the Main pass a quick first move is long enough for the list to scroll instead.
 */
private suspend fun AwaitPointerEventScope.followUntilReleased(
    state: ReorderState,
    pointer: PointerId,
) {
    try {
        while (true) {
            val change =
                awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == pointer } ?: break
            val delta = change.positionChange()
            // The release too, so the row under the finger does not take it as a tap.
            change.consume()
            if (!change.pressed) break
            state.drag(delta.y)
        }
        state.drop()
    } finally {
        // Does nothing after a drop. It is for a gesture that was cut off.
        state.cancel()
    }
}

/**
 * The gestures that lift a row, for the list itself: a long press anywhere on it, or a drag that
 * starts on the handle at its end. Give both this and the rows the same [state].
 */
@Composable
fun Modifier.reorderGestures(
    state: ReorderState,
    enabled: Boolean = true,
): Modifier {
    if (!enabled) return this
    val haptics = LocalHapticFeedback.current
    // True while the handle owns the drag, so the long press on the same touch stands aside.
    val handleDrag = remember(state) { booleanArrayOf(false) }
    return pointerInput(state) {
        val handleZone = 48.dp.toPx()
        awaitEachGesture {
            // The Initial pass claims the gesture before the list can turn it into a scroll.
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            if (down.position.x < size.width - handleZone) return@awaitEachGesture
            if (!state.start(down.position.y)) return@awaitEachGesture
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            down.consume()
            handleDrag[0] = true
            try {
                followUntilReleased(state, down.id)
            } finally {
                handleDrag[0] = false
            }
        }
    }.pointerInput(state) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            val press = awaitLongPressOrCancellation(down.id) ?: return@awaitEachGesture
            if (handleDrag[0] || !state.start(press.position.y)) return@awaitEachGesture
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            followUntilReleased(state, press.id)
        }
    }
}

/** A list row that can be lifted, and that slides aside when another one is dragged past it. */
@Composable
fun LazyItemScope.ReorderableRow(
    state: ReorderState,
    row: Int,
    modifier: Modifier = Modifier,
    content: @Composable (isLifted: Boolean) -> Unit,
) {
    val isLifted = state.liftedRow == row
    val reduceMotion = LocalReduceMotion.current
    Box(
        modifier.then(
            if (isLifted) {
                Modifier
                    .zIndex(1f)
                    .graphicsLayer { translationY = state.liftedOffset() }
            } else if (reduceMotion) {
                Modifier
            } else {
                Modifier.animateItem(
                    fadeInSpec = null,
                    fadeOutSpec = null,
                    placementSpec =
                        spring(
                            stiffness = Spring.StiffnessMediumLow,
                            visibilityThreshold = IntOffset.VisibilityThreshold,
                        ),
                )
            },
        ),
    ) {
        content(isLifted)
    }
}
