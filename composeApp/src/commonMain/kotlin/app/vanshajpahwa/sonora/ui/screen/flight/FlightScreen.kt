package app.vanshajpahwa.sonora.ui.screen.flight

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import app.vanshajpahwa.domain.mediaservice.handler.FlightStatus
import app.vanshajpahwa.sonora.expect.ui.rememberBackdrop
import app.vanshajpahwa.sonora.ui.component.rememberGlassTheme
import app.vanshajpahwa.sonora.ui.navigation.destination.library.LibraryDynamicPlaylistDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.search.SearchDestination
import app.vanshajpahwa.sonora.viewModel.FlightViewModel
import org.koin.compose.viewmodel.koinViewModel

/** Picks the music for a flight, and shows how far it is once it is being saved. */
@Composable
fun FlightScreen(
    navController: NavController,
    viewModel: FlightViewModel = koinViewModel(),
) {
    val status by viewModel.status.collectAsStateWithLifecycle()
    // What the page showed when it was left, so it does not turn into the pick page on its way out.
    var left by remember { mutableStateOf<FlightStatus?>(null) }
    val glass = rememberGlassTheme()
    val background = MaterialTheme.colorScheme.background
    val backdrop = rememberBackdrop(background)
    val leave: () -> Unit = {
        left = status
        navController.navigateUp()
    }

    LifecycleResumeEffect(Unit) {
        viewModel.refreshFreeSpace()
        onPauseOrDispose {}
    }

    Box(Modifier.fillMaxSize().then(if (glass) Modifier else Modifier.background(background))) {
        val shown = left ?: status
        if (shown == null) {
            FlightPickPage(
                viewModel = viewModel,
                glass = glass,
                backdrop = backdrop,
                onBack = { navController.navigateUp() },
                onOpenDownloaded = {
                    navController.navigate(LibraryDynamicPlaylistDestination("downloaded")) { launchSingleTop = true }
                },
                onSearch = {
                    navController.navigate(SearchDestination) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
            )
        } else {
            FlightStatusPage(
                status = shown,
                glass = glass,
                backdrop = backdrop,
                onBack = { navController.navigateUp() },
                onStop = {
                    leave()
                    viewModel.stop()
                },
                onUseMobileData = viewModel::useMobileData,
                onRetry = viewModel::retryFailed,
                onSkip = viewModel::skipFailed,
                onPlay = viewModel::play,
                onDone = {
                    leave()
                    viewModel.finish()
                },
            )
        }
    }
}
