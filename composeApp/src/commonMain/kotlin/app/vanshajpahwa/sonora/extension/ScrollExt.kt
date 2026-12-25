package app.vanshajpahwa.sonora.extension

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import app.vanshajpahwa.logger.Logger
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlin.math.max

// Lazy list and grid scroll helpers: direction, visibility and centring.
// Split out of the former UIExt.kt, which had grown into an unrelated grab bag.

fun LazyListState.visibilityPercent(info: LazyListItemInfo): Float {
    val cutTop = max(0, layoutInfo.viewportStartOffset - info.offset)
    val cutBottom = max(0, info.offset + info.size - layoutInfo.viewportEndOffset)

    return max(0f, 100f - (cutTop + cutBottom) * 100f / info.size)
}

suspend fun LazyListState.animateScrollAndCentralizeItem(index: Int) {
    if (index < 0) return
    // If target item is not currently visible, jump close to it first so layoutInfo updates next frame.
    val initiallyVisible = this.layoutInfo.visibleItemsInfo.any { it.index == index }
    if (!initiallyVisible) {
        this.scrollToItem(index)
    }
    // Wait for one frame so visibleItemsInfo reflects the latest layout pass.
    withFrameNanos { }
    val itemInfo =
        this.layoutInfo.visibleItemsInfo.firstOrNull { it.index == index } ?: return
    val viewportStart = this.layoutInfo.viewportStartOffset
    val viewportEnd = this.layoutInfo.viewportEndOffset
    val viewportCenter = (viewportStart + viewportEnd) / 2
    val itemCenter = itemInfo.offset + itemInfo.size / 2
    this.animateScrollBy(
        value = (itemCenter - viewportCenter).toFloat(),
        animationSpec = tween(durationMillis = 300, easing = LinearOutSlowInEasing),
    )
}

@Composable
fun LazyListState.isScrollingUp(): State<Boolean> {
    var previousIndex by remember(this) { mutableIntStateOf(firstVisibleItemIndex) }
    var previousScrollOffset by remember(this) { mutableIntStateOf(firstVisibleItemScrollOffset) }

    LaunchedEffect(Unit) {
        snapshotFlow { layoutInfo.totalItemsCount }.collect {
            Logger.w("isScrollingUp", "firstVisibleItemIndex: $firstVisibleItemIndex")
            previousIndex = firstVisibleItemIndex
            previousScrollOffset = firstVisibleItemScrollOffset
        }
    }

    return remember(this) {
        derivedStateOf {
            if (firstVisibleItemIndex > 0) {
                if (previousIndex != firstVisibleItemIndex) {
                    previousIndex > firstVisibleItemIndex
                } else {
                    previousScrollOffset >= firstVisibleItemScrollOffset
                }.also {
                    previousIndex = firstVisibleItemIndex
                    previousScrollOffset = firstVisibleItemScrollOffset
                }
            } else {
                true
            }
        }
    }
}

@Composable
fun LazyGridState.isScrollingUp(): State<Boolean> {
    var previousIndex by remember(this) { mutableIntStateOf(firstVisibleItemIndex) }
    var previousScrollOffset by remember(this) { mutableIntStateOf(firstVisibleItemScrollOffset) }

    LaunchedEffect(Unit) {
        snapshotFlow { layoutInfo.totalItemsCount }.collect {
            Logger.w("isScrollingUp", "firstVisibleItemIndex: $firstVisibleItemIndex")
            previousIndex = firstVisibleItemIndex
            previousScrollOffset = firstVisibleItemScrollOffset
        }
    }

    return remember(this) {
        derivedStateOf {
            if (firstVisibleItemIndex > 0) {
                if (previousIndex != firstVisibleItemIndex) {
                    previousIndex > firstVisibleItemIndex
                } else {
                    previousScrollOffset >= firstVisibleItemScrollOffset
                }.also {
                    previousIndex = firstVisibleItemIndex
                    previousScrollOffset = firstVisibleItemScrollOffset
                }
            } else {
                true
            }
        }
    }
}

/**
 * True while the list is near its top or moving up, false while it moves down. Drives the bottom
 * bar: it returns on the first upward movement and collapses on a downward one.
 *
 * Direction is worked out here from plain values. [isScrollingUp] writes snapshot state while it is
 * read, which throws inside snapshotFlow because that block runs in a read-only snapshot.
 */
fun LazyListState.barExpandedFlow(): Flow<Boolean> =
    barExpandedFlow(snapshotFlow { firstVisibleItemIndex to firstVisibleItemScrollOffset })

fun LazyGridState.barExpandedFlow(): Flow<Boolean> =
    barExpandedFlow(snapshotFlow { firstVisibleItemIndex to firstVisibleItemScrollOffset })

// Movement smaller than this within one item is layout settling, not a scroll gesture.
private const val SCROLL_DIRECTION_SLOP_PX = 6

private fun barExpandedFlow(positions: Flow<Pair<Int, Int>>): Flow<Boolean> =
    flow {
        var lastIndex = -1
        var lastOffset = 0
        var expanded = true
        positions.collect { (index, offset) ->
            when {
                index <= 1 -> expanded = true
                lastIndex < 0 -> Unit
                index != lastIndex -> expanded = index < lastIndex
                offset - lastOffset > SCROLL_DIRECTION_SLOP_PX -> expanded = false
                lastOffset - offset > SCROLL_DIRECTION_SLOP_PX -> expanded = true
                // Inside the slop: keep the reference point so slow drags still add up.
                else -> {
                    emit(expanded)
                    return@collect
                }
            }
            lastIndex = index
            lastOffset = offset
            emit(expanded)
        }
    }.distinctUntilChanged()
