package app.vanshajpahwa.sonora.ui.navigation.graph

import androidx.compose.foundation.layout.PaddingValues
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.toRoute
import app.vanshajpahwa.sonora.ui.navigation.destination.home.AnalyticsDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.home.ChartsDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.home.MoodsGenresDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.home.CreditDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.home.LocalFilesDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.home.MoodDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.home.NotificationDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.home.RecentlySongsDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.home.SettingsCategoryDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.home.SettingsDestination
import app.vanshajpahwa.sonora.ui.screen.home.ChartsScreen
import app.vanshajpahwa.sonora.ui.screen.home.LocalFilesScreen
import app.vanshajpahwa.sonora.ui.screen.home.MoodsGenresScreen
import app.vanshajpahwa.sonora.ui.screen.home.MoodScreen
import app.vanshajpahwa.sonora.ui.screen.home.NotificationScreen
import app.vanshajpahwa.sonora.ui.screen.home.RecentlySongsScreen
import app.vanshajpahwa.sonora.ui.screen.home.SettingScreen
import app.vanshajpahwa.sonora.ui.component.rememberAlexaMode
import app.vanshajpahwa.sonora.ui.screen.home.AlexaScreen
import app.vanshajpahwa.sonora.ui.screen.home.SettingsCategory
import app.vanshajpahwa.sonora.ui.screen.home.analytics.AnalyticsScreen
import app.vanshajpahwa.sonora.ui.screen.other.CreditScreen

fun NavGraphBuilder.homeScreenGraph(
    innerPadding: PaddingValues,
    navController: NavController,
) {
    page<CreditDestination> {
        CreditScreen(
            paddingValues = innerPadding,
            navController = navController,
        )
    }
    page<MoodDestination> { entry ->
        val params = entry.toRoute<MoodDestination>().params
        MoodScreen(
            navController = navController,
            params = params,
        )
    }
    page<ChartsDestination> {
        ChartsScreen(innerPadding = innerPadding, navController = navController)
    }
    page<MoodsGenresDestination> {
        MoodsGenresScreen(innerPadding = innerPadding, navController = navController)
    }
    page<NotificationDestination> {
        NotificationScreen(
            navController = navController,
        )
    }
    page<LocalFilesDestination> {
        LocalFilesScreen(
            navController = navController,
            innerPadding = innerPadding,
        )
    }
    page<RecentlySongsDestination> {
        RecentlySongsScreen(
            navController = navController,
            innerPadding = innerPadding,
        )
    }
    page<SettingsDestination> {
        SettingScreen(
            navController = navController,
            innerPadding = innerPadding,
        )
    }
    page<SettingsCategoryDestination> { entry ->
        val category = SettingsCategory.fromId(entry.toRoute<SettingsCategoryDestination>().category)
        val alexaMode = rememberAlexaMode()
        if (category == SettingsCategory.Alexa && alexaMode != null) {
            AlexaScreen(mode = alexaMode, navController = navController, innerPadding = innerPadding)
        } else {
            SettingScreen(navController = navController, innerPadding = innerPadding, category = category)
        }
    }
    page<AnalyticsDestination> {
        AnalyticsScreen(
            navController = navController,
            innerPadding = innerPadding,
        )
    }
}