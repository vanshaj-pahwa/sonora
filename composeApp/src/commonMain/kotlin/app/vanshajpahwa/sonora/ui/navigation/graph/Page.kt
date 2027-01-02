package app.vanshajpahwa.sonora.ui.navigation.graph

import androidx.compose.runtime.Composable
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import app.vanshajpahwa.sonora.ui.component.BesideSideBar

/** A destination that leaves room for the side bar. Only full screen pages use composable directly. */
internal inline fun <reified T : Any> NavGraphBuilder.page(noinline content: @Composable (NavBackStackEntry) -> Unit) {
    composable<T> { entry -> BesideSideBar { content(entry) } }
}
