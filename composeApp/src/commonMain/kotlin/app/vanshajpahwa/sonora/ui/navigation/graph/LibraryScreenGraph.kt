package app.vanshajpahwa.sonora.ui.navigation.graph

import app.vanshajpahwa.sonora.ui.screen.flight.FlightScreen
import app.vanshajpahwa.sonora.ui.navigation.destination.library.FlightDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.library.LibrarySearchDestination
import app.vanshajpahwa.sonora.ui.screen.library.LibrarySearchScreen
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import app.vanshajpahwa.sonora.ui.navigation.destination.library.LibraryDynamicPlaylistDestination
import app.vanshajpahwa.sonora.ui.screen.library.LibraryDynamicPlaylistScreen

@ExperimentalMaterial3Api
fun NavGraphBuilder.libraryScreenGraph(
    innerPadding: PaddingValues,
    navController: NavController,
) {
    composable<LibraryDynamicPlaylistDestination> { entry ->
        val data = entry.toRoute<LibraryDynamicPlaylistDestination>()
        LibraryDynamicPlaylistScreen(
            innerPadding = innerPadding,
            navController = navController,
            type = data.type,
        )
    }
    composable<LibrarySearchDestination> {
        LibrarySearchScreen(innerPadding = innerPadding, navController = navController)
    }
    composable<FlightDestination> {
        FlightScreen(navController = navController)
    }
}