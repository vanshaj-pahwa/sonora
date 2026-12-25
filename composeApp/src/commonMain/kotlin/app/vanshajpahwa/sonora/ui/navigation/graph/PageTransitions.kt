package app.vanshajpahwa.sonora.ui.navigation.graph

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import app.vanshajpahwa.sonora.ui.navigation.destination.home.HomeDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.library.LibraryDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.search.SearchDestination

private const val TAB_FADE_MILLIS = 90
private const val PAGE_OPEN_MILLIS = 220
private const val PAGE_CLOSE_MILLIS = 180

/**
 * How one page replaces another. Tabs swap in place: the old one is gone on the first frame, so
 * only one page is drawn and only one feeds the glass. Any other page moves in from [shiftPx] to
 * the right and leaves the way it came. With [animate] off every change is immediate.
 */
internal class PageTransitions(
    private val animate: Boolean,
    private val shiftPx: Int,
) {
    fun enter(scope: AnimatedContentTransitionScope<NavBackStackEntry>): EnterTransition =
        when {
            !animate -> EnterTransition.None
            scope.isTabSwitch() -> fadeIn(tween(TAB_FADE_MILLIS))
            else ->
                fadeIn(tween(PAGE_OPEN_MILLIS)) +
                    slideInHorizontally(tween(PAGE_OPEN_MILLIS, easing = LinearOutSlowInEasing)) { shiftPx }
        }

    fun exit(scope: AnimatedContentTransitionScope<NavBackStackEntry>): ExitTransition =
        when {
            !animate -> ExitTransition.None
            scope.isTabSwitch() -> fadeOut(snap())
            else -> fadeOut(tween(PAGE_OPEN_MILLIS))
        }

    fun popEnter(scope: AnimatedContentTransitionScope<NavBackStackEntry>): EnterTransition =
        when {
            !animate -> EnterTransition.None
            scope.isTabSwitch() -> fadeIn(tween(TAB_FADE_MILLIS))
            else -> fadeIn(tween(PAGE_CLOSE_MILLIS))
        }

    fun popExit(scope: AnimatedContentTransitionScope<NavBackStackEntry>): ExitTransition =
        when {
            !animate -> ExitTransition.None
            scope.isTabSwitch() -> fadeOut(snap())
            else ->
                fadeOut(tween(PAGE_CLOSE_MILLIS)) +
                    slideOutHorizontally(tween(PAGE_CLOSE_MILLIS, easing = FastOutLinearInEasing)) { shiftPx }
        }
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.isTabSwitch(): Boolean = initialState.isTab() && targetState.isTab()

private fun NavBackStackEntry.isTab(): Boolean =
    destination.hasRoute(HomeDestination::class) ||
        destination.hasRoute(SearchDestination::class) ||
        destination.hasRoute(LibraryDestination::class)
