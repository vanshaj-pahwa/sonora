package app.vanshajpahwa.sonora.ui.navigation.graph

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.composable
import app.vanshajpahwa.sonora.expect.ui.TabBackHandler
import app.vanshajpahwa.sonora.ui.navigation.destination.home.HomeDestination
import app.vanshajpahwa.sonora.ui.theme.ForceDarkContent
import app.vanshajpahwa.sonora.ui.theme.LocalReduceMotion
import app.vanshajpahwa.sonora.ui.navigation.destination.library.LibraryDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.player.BigControlsDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.player.FullscreenDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.search.SearchDestination
import app.vanshajpahwa.sonora.ui.navigation.isHomeBelow
import app.vanshajpahwa.sonora.ui.navigation.openTab
import app.vanshajpahwa.sonora.ui.screen.home.HomeScreen
import app.vanshajpahwa.sonora.ui.screen.library.LibraryScreen
import app.vanshajpahwa.sonora.ui.screen.other.SearchScreen
import app.vanshajpahwa.sonora.ui.screen.player.BigControlsScreen
import app.vanshajpahwa.sonora.ui.screen.player.FullscreenPlayer

/**
 * Back from a tab to Home, taken as a switch between tabs. A plain pop would drop the tab being
 * left, and it would open at the top and load again next time.
 */
@Composable
private fun BackToHomeTab(navController: NavHostController) {
    val homeBelow = remember(navController) { navController.isHomeBelow() }
    TabBackHandler(enabled = homeBelow) { navController.openTab(HomeDestination) }
}

/** How far to the right an opened page starts. */
private val PageShift = 30.dp

@Composable
@ExperimentalMaterial3Api
@ExperimentalFoundationApi
fun AppNavigationGraph(
    innerPadding: PaddingValues,
    navController: NavHostController,
    startDestination: Any = HomeDestination,
    hideNavBar: () -> Unit = { },
    showNavBar: (shouldShowNowPlayingSheet: Boolean) -> Unit = { },
    showNowPlayingSheet: () -> Unit = {},
    onScrolling: (onTop: Boolean) -> Unit = {},
    onHomeTitle: (shown: Boolean) -> Unit = {},
) {
    val reduceMotion = LocalReduceMotion.current
    val shiftPx = with(LocalDensity.current) { PageShift.roundToPx() }
    val transitions = remember(reduceMotion, shiftPx) { PageTransitions(animate = !reduceMotion, shiftPx = shiftPx) }
    NavHost(
        navController,
        startDestination = startDestination,
        enterTransition = { transitions.enter(this) },
        exitTransition = { transitions.exit(this) },
        popEnterTransition = { transitions.popEnter(this) },
        popExitTransition = { transitions.popExit(this) },
    ) {
        // Bottom bar destinations
        page<HomeDestination> {
            HomeScreen(
                onScrolling = onScrolling,
                onTitleShown = onHomeTitle,
                navController = navController,
            )
        }
        page<SearchDestination> {
            BackToHomeTab(navController)
            SearchScreen(
                navController = navController,
                onScrolling = onScrolling,
            )
        }
        page<LibraryDestination> {
            BackToHomeTab(navController)
            LibraryScreen(
                innerPadding = innerPadding,
                navController = navController,
                onScrolling = onScrolling,
            )
        }
        composable<FullscreenDestination> {
            ForceDarkContent {
                FullscreenPlayer(
                    navController,
                    hideNavBar = hideNavBar,
                    showNavBar = {
                        showNavBar.invoke(true)
                        showNowPlayingSheet.invoke()
                    },
                )
            }
        }
        composable<BigControlsDestination> {
            ForceDarkContent {
                BigControlsScreen(
                    onClose = {
                        if (navController.currentDestination?.hasRoute(BigControlsDestination::class) == true) {
                            navController.popBackStack()
                        }
                    },
                )
            }
        }
        // Home screen graph
        homeScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
        )
        // Library screen graph
        libraryScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
        )
        // List screen graph
        listScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
        )
        // Login screen graph
        loginScreenGraph(
            innerPadding = innerPadding,
            navController = navController,
            hideBottomBar = hideNavBar,
            showBottomBar = {
                showNavBar(false)
            },
        )
    }
}