package app.vanshajpahwa.sonora.ui.component

import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.ui.icon.Home
import app.vanshajpahwa.sonora.ui.icon.HomeFilled
import app.vanshajpahwa.sonora.ui.icon.PlaylistPlay
import app.vanshajpahwa.sonora.ui.icon.PlaylistPlayFilled
import app.vanshajpahwa.sonora.ui.icon.Search
import app.vanshajpahwa.sonora.ui.icon.SearchFilled
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.navigation.destination.home.HomeDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.library.LibraryDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.search.SearchDestination
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import org.jetbrains.compose.resources.StringResource
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.home
import app.vanshajpahwa.sonora.resources.library
import app.vanshajpahwa.sonora.resources.search
import kotlin.reflect.KClass

@Composable
expect fun LiquidGlassAppBottomNavigationBar(
    startDestination: Any = HomeDestination,
    navController: NavController,
    backdrop: PlatformBackdrop,
    viewModel: SharedViewModel,
    isScrolledToTop: Boolean = false,
    onOpenNowPlaying: () -> Unit = {},
    reloadDestinationIfNeeded: (KClass<*>) -> Unit = { _ -> },
)

sealed class BottomNavScreen(
    val ordinal: Int,
    val destination: Any,
    val title: StringResource,
    val icon: @Composable (selected: Boolean) -> Unit,
) {
    data object Home : BottomNavScreen(
        ordinal = 0,
        destination = HomeDestination,
        title = Res.string.home,
        icon = { selected ->
            Icon(
                if (selected) SonoraIcons.HomeFilled else SonoraIcons.Home,
                contentDescription = null,
            )
        },
    )

    data object Search : BottomNavScreen(
        ordinal = 1,
        destination = SearchDestination,
        title = Res.string.search,
        icon = { selected ->
            Icon(
                if (selected) SonoraIcons.SearchFilled else SonoraIcons.Search,
                contentDescription = null,
            )
        },
    )

    data object Library : BottomNavScreen(
        ordinal = 2,
        destination = LibraryDestination,
        title = Res.string.library,
        icon = { selected ->
            Icon(
                imageVector = if (selected) SonoraIcons.PlaylistPlayFilled else SonoraIcons.PlaylistPlay,
                contentDescription = null,
            )
        },
    )
}

/** The tabs in one upright glass capsule, in the material of [LiquidGlassAppBottomNavigationBar]. */
@Composable
internal expect fun LiquidGlassSideTabs(
    tabs: List<BottomNavScreen>,
    selectedTab: Int,
    backdrop: PlatformBackdrop,
    onTabSelected: (Int) -> Unit,
)
