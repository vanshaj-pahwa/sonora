package app.vanshajpahwa.sonora.ui.navigation.graph

import app.vanshajpahwa.sonora.ui.navigation.destination.library.SpotifyImportDestination
import app.vanshajpahwa.sonora.ui.screen.spotify.SpotifyImportScreen
import app.vanshajpahwa.sonora.ui.screen.flight.FlightScreen
import app.vanshajpahwa.sonora.ui.navigation.destination.library.FlightDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.library.LibrarySearchDestination
import app.vanshajpahwa.sonora.ui.screen.library.LibrarySearchScreen
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.toRoute
import app.vanshajpahwa.sonora.ui.navigation.destination.library.LibraryDynamicPlaylistDestination
import app.vanshajpahwa.sonora.ui.screen.library.LibraryDynamicPlaylistScreen

@ExperimentalMaterial3Api
fun NavGraphBuilder.libraryScreenGraph(
    innerPadding: PaddingValues,
    navController: NavController,
) {
    page<LibraryDynamicPlaylistDestination> { entry ->
        val data = entry.toRoute<LibraryDynamicPlaylistDestination>()
        LibraryDynamicPlaylistScreen(
            innerPadding = innerPadding,
            navController = navController,
            type = data.type,
        )
    }
    page<LibrarySearchDestination> {
        LibrarySearchScreen(innerPadding = innerPadding, navController = navController)
    }
    page<SpotifyImportDestination> { entry ->
        SpotifyImportScreen(navController = navController, link = entry.toRoute<SpotifyImportDestination>().link)
    }
    page<FlightDestination> {
        FlightScreen(navController = navController)
    }
}