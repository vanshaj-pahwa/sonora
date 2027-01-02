package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset

internal val SideBarMargin = 12.dp
internal val SideBarWidth = 68.dp

/** The space the floating side bar takes at the start of every page, or zero where there is none. */
val LocalSideBarInset = compositionLocalOf { 0.dp }

/** The start edge of the window that a camera or a navigation bar covers. */
@Composable
internal fun sideBarEdge(): Dp =
    WindowInsets.displayCutout.union(WindowInsets.navigationBars).asPaddingValues().calculateStartPadding(LocalLayoutDirection.current)

@Composable
internal fun sideBarInset(): Dp = sideBarEdge() + SideBarMargin * 2 + SideBarWidth

/** A page that starts beside the side bar. Its background reaches the edge with [underSideBar]. */
@Composable
internal fun BesideSideBar(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().padding(start = LocalSideBarInset.current)) { content() }
}

/** Widens a background to the start edge of the window, behind the side bar. */
@Composable
fun Modifier.underSideBar(): Modifier {
    val inset = LocalSideBarInset.current
    if (inset == 0.dp) return this
    return layout { measurable, constraints ->
        val extra = inset.roundToPx()
        val placeable = measurable.measure(constraints.offset(horizontal = extra))
        layout(constraints.constrainWidth(placeable.width - extra), placeable.height) { placeable.placeRelative(-extra, 0) }
    }
}
