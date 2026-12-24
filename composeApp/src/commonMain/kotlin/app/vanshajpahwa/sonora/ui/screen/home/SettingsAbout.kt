package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.sonora.Platform
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.expect.ui.rememberNotificationPermissionRequest
import app.vanshajpahwa.sonora.getPlatform
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.about_us
import app.vanshajpahwa.sonora.resources.author
import app.vanshajpahwa.sonora.resources.author_name
import app.vanshajpahwa.sonora.resources.auto_check_for_update
import app.vanshajpahwa.sonora.resources.auto_check_for_update_description
import app.vanshajpahwa.sonora.resources.blog_notification_description
import app.vanshajpahwa.sonora.resources.blog_notification_title
import app.vanshajpahwa.sonora.resources.release_alerts_description
import app.vanshajpahwa.sonora.resources.release_alerts_title
import app.vanshajpahwa.sonora.resources.buy_me_a_coffee
import app.vanshajpahwa.sonora.resources.cancel
import app.vanshajpahwa.sonora.resources.change
import app.vanshajpahwa.sonora.resources.check_for_update
import app.vanshajpahwa.sonora.resources.checking
import app.vanshajpahwa.sonora.resources.description_and_licenses
import app.vanshajpahwa.sonora.resources.developer_blog
import app.vanshajpahwa.sonora.resources.developer_blog_tagline
import app.vanshajpahwa.sonora.resources.donation
import app.vanshajpahwa.sonora.resources.last_checked_at
import app.vanshajpahwa.sonora.resources.third_party_libraries
import app.vanshajpahwa.sonora.resources.update_channel
import app.vanshajpahwa.sonora.resources.version
import app.vanshajpahwa.sonora.resources.version_format
import app.vanshajpahwa.sonora.ui.component.SettingItem
import app.vanshajpahwa.sonora.ui.navigation.destination.home.CreditDestination
import app.vanshajpahwa.sonora.utils.VersionManager
import app.vanshajpahwa.sonora.viewModel.SettingAlertState
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SettingsAboutSection(
    viewModel: SettingsViewModel,
    sharedViewModel: SharedViewModel,
    navController: NavController,
    sectionBackdrop: PlatformBackdrop?,
    onShowThirdPartyLibraries: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current
    val blogNotificationEnabled by viewModel.blogNotificationEnabled.collectAsStateWithLifecycle()
    val lastCheckUpdate by viewModel.lastCheckForUpdate.collectAsStateWithLifecycle()
    val autoCheckUpdate by viewModel.autoCheckUpdate.collectAsStateWithLifecycle()
    val updateChannel by viewModel.updateChannel.collectAsStateWithLifecycle()
    val isCheckingUpdate by sharedViewModel.isCheckingUpdate.collectAsStateWithLifecycle()
    val checkForUpdateSubtitle by remember {
        derivedStateOf {
            if (isCheckingUpdate) {
                return@derivedStateOf runBlocking { getString(Res.string.checking) }
            } else {
                val lastCheckLong = lastCheckUpdate?.toLong() ?: 0L
                return@derivedStateOf runBlocking {
                    getString(
                        Res.string.last_checked_at,
                        DateTimeFormatter
                            .ofPattern("yyyy-MM-dd HH:mm:ss")
                            .withZone(ZoneId.systemDefault())
                            .format(Instant.ofEpochMilli(lastCheckLong)),
                    )
                }
            }
        }
    }

    Column(SettingsSectionModifier(sectionBackdrop)) {
        SettingSectionHeader(stringResource(Res.string.about_us))
        SettingItem(
            title = stringResource(Res.string.version),
            subtitle = stringResource(Res.string.version_format, VersionManager.getVersionName()),
            onClick = {
                navController.navigate(CreditDestination)
            },
        )
        SettingItem(
            title = stringResource(Res.string.auto_check_for_update),
            subtitle = stringResource(Res.string.auto_check_for_update_description),
            switch = (autoCheckUpdate to { viewModel.setAutoCheckUpdate(it) }),
        )
        SettingItem(
            title = stringResource(Res.string.update_channel),
            subtitle =
                if (updateChannel == DataStoreManager.FDROID) {
                    "F-Droid"
                } else {
                    "Sonora GitHub Release"
                },
            onClick = {
                viewModel.setAlertData(
                    SettingAlertState(
                        title = runBlocking { getString(Res.string.update_channel) },
                        selectOne =
                            SettingAlertState.SelectData(
                                listSelect =
                                    listOf(
                                        (updateChannel == DataStoreManager.FDROID) to "F-Droid",
                                        (updateChannel == DataStoreManager.GITHUB) to "Sonora GitHub Release",
                                    ),
                            ),
                        confirm =
                            runBlocking { getString(Res.string.change) } to { state ->
                                viewModel.setUpdateChannel(
                                    when (state.selectOne?.getSelected()) {
                                        "F-Droid" -> DataStoreManager.FDROID
                                        "Sonora GitHub Release" -> DataStoreManager.GITHUB
                                        else -> DataStoreManager.GITHUB
                                    },
                                )
                            },
                        dismiss = runBlocking { getString(Res.string.cancel) },
                    ),
                )
            },
        )
        SettingItem(
            title = stringResource(Res.string.check_for_update),
            subtitle = checkForUpdateSubtitle,
            onClick = {
                sharedViewModel.checkForUpdate()
            },
        )
        SettingItem(
            title = stringResource(Res.string.author),
            subtitle = stringResource(Res.string.author_name),
            onClick = {
                uriHandler.openUri("https://github.com/vanshaj-pahwa/sonora")
            },
        )
        SettingItem(
            title = stringResource(Res.string.developer_blog),
            subtitle = stringResource(Res.string.developer_blog_tagline),
            onClick = {
                uriHandler.openUri("https://github.com/vanshaj-pahwa/sonora")
            },
        )
        if (getPlatform() == Platform.Android) {
            SettingItem(
                title = stringResource(Res.string.blog_notification_title),
                subtitle = stringResource(Res.string.blog_notification_description),
                switch = (blogNotificationEnabled to { viewModel.setBlogNotificationEnabled(it) }),
            )
            val releaseAlertsEnabled by viewModel.releaseAlertsEnabled.collectAsStateWithLifecycle()
            val askNotifications =
                rememberNotificationPermissionRequest { if (it) viewModel.setReleaseAlertsEnabled(true) }
            SettingItem(
                title = stringResource(Res.string.release_alerts_title),
                subtitle = stringResource(Res.string.release_alerts_description),
                switch = (releaseAlertsEnabled to { if (it) askNotifications() else viewModel.setReleaseAlertsEnabled(false) }),
            )
        }
        SettingItem(
            title = stringResource(Res.string.buy_me_a_coffee),
            subtitle = stringResource(Res.string.donation),
            onClick = {
                uriHandler.openUri("https://github.com/sponsors/vanshaj-pahwa")
            },
        )
        SettingItem(
            title = stringResource(Res.string.third_party_libraries),
            subtitle = stringResource(Res.string.description_and_licenses),
            onClick = {
                onShowThirdPartyLibraries()
            },
        )
    }
}
