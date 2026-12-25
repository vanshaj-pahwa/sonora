package app.vanshajpahwa.sonora.ui.navigation

import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import app.vanshajpahwa.sonora.ui.navigation.destination.home.HomeDestination

/** Opens a tab as it was left: its page, its scroll position and what it had loaded. */
fun NavController.openTab(destination: Any) {
    navigate(destination) {
        popUpTo(graph.startDestinationId) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** Closes the pages opened inside a tab, back to the tab itself. Opens the tab if it is not there. */
fun NavController.returnToTab(destination: Any) {
    if (!popBackStack(destination, inclusive = false)) navigate(destination)
}

/** Whether back from this page leads to Home, which is the case for the other tabs. */
fun NavController.isHomeBelow(): Boolean = previousBackStackEntry?.destination?.hasRoute(HomeDestination::class) == true
