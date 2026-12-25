package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.sonora.Platform
import app.vanshajpahwa.sonora.expect.ui.rememberNotificationPermissionRequest
import app.vanshajpahwa.sonora.getPlatform
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.about_group_alerts
import app.vanshajpahwa.sonora.resources.about_group_updates
import app.vanshajpahwa.sonora.resources.app_name
import app.vanshajpahwa.sonora.resources.author
import app.vanshajpahwa.sonora.resources.author_name
import app.vanshajpahwa.sonora.resources.auto_check_for_update
import app.vanshajpahwa.sonora.resources.auto_check_for_update_description
import app.vanshajpahwa.sonora.resources.blog_notification_description
import app.vanshajpahwa.sonora.resources.blog_notification_title
import app.vanshajpahwa.sonora.resources.release_alerts_description
import app.vanshajpahwa.sonora.resources.release_alerts_title
import app.vanshajpahwa.sonora.resources.buy_me_a_coffee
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
import app.vanshajpahwa.sonora.ui.navigation.destination.home.CreditDestination
import app.vanshajpahwa.sonora.utils.VersionManager
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import app.vanshajpahwa.sonora.ui.component.PickerOption

@Composable
internal fun SettingsAboutSection(
    viewModel: SettingsViewModel,
    sharedViewModel: SharedViewModel,
    navController: NavController,
    translucentCards: Boolean,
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

    val channels =
        listOf(
            PickerOption(DataStoreManager.FDROID, "F-Droid"),
            PickerOption(DataStoreManager.GITHUB, "Sonora GitHub Release"),
        )

    Column(Modifier.fillMaxWidth()) {
        SettingsGroup(
            title = stringResource(Res.string.about_group_updates),
            translucentCards = translucentCards,
        ) {
            SettingRow(
                title = stringResource(Res.string.version),
                value = stringResource(Res.string.version_format, VersionManager.getVersionName()),
                onClick = {
                    navController.navigate(CreditDestination)
                },
                showArrow = true,
            )
            SettingRow(
                title = stringResource(Res.string.auto_check_for_update),
                searchTerms = stringResource(Res.string.auto_check_for_update_description),
                checked = autoCheckUpdate,
                onCheckedChange = { viewModel.setAutoCheckUpdate(it) },
            )
            SettingPickerRow(
                title = stringResource(Res.string.update_channel),
                options = channels,
                // Anything other than F-Droid is checked against the GitHub releases.
                selected = if (updateChannel == DataStoreManager.FDROID) DataStoreManager.FDROID else DataStoreManager.GITHUB,
                onSelect = { viewModel.setUpdateChannel(it) },
            )
            SettingRow(
                title = stringResource(Res.string.check_for_update),
                description = checkForUpdateSubtitle,
                onClick = {
                    sharedViewModel.checkForUpdate()
                },
            )
        }
        if (getPlatform() == Platform.Android) {
            val releaseAlertsEnabled by viewModel.releaseAlertsEnabled.collectAsStateWithLifecycle()
            val askNotifications =
                rememberNotificationPermissionRequest { if (it) viewModel.setReleaseAlertsEnabled(true) }
            SettingsGroup(
                title = stringResource(Res.string.about_group_alerts),
                translucentCards = translucentCards,
            ) {
                SettingRow(
                    title = stringResource(Res.string.blog_notification_title),
                    description = stringResource(Res.string.blog_notification_description),
                    checked = blogNotificationEnabled,
                    onCheckedChange = { viewModel.setBlogNotificationEnabled(it) },
                )
                SettingRow(
                    title = stringResource(Res.string.release_alerts_title),
                    info = stringResource(Res.string.release_alerts_description),
                    checked = releaseAlertsEnabled,
                    onCheckedChange = { if (it) askNotifications() else viewModel.setReleaseAlertsEnabled(false) },
                )
            }
        }
        SettingsGroup(
            title = stringResource(Res.string.app_name),
            translucentCards = translucentCards,
        ) {
            SettingRow(
                title = stringResource(Res.string.author),
                value = stringResource(Res.string.author_name),
                onClick = {
                    uriHandler.openUri("https://github.com/vanshaj-pahwa/sonora")
                },
            )
            SettingRow(
                title = stringResource(Res.string.developer_blog),
                description = stringResource(Res.string.developer_blog_tagline),
                onClick = {
                    uriHandler.openUri("https://github.com/vanshaj-pahwa/sonora")
                },
            )
            SettingRow(
                title = stringResource(Res.string.buy_me_a_coffee),
                searchTerms = stringResource(Res.string.donation),
                onClick = {
                    uriHandler.openUri("https://github.com/sponsors/vanshaj-pahwa")
                },
            )
            SettingRow(
                title = stringResource(Res.string.third_party_libraries),
                description = stringResource(Res.string.description_and_licenses),
                onClick = {
                    onShowThirdPartyLibraries()
                },
                showArrow = true,
            )
        }
    }
}
