package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.common.SUPPORTED_LANGUAGE
import app.vanshajpahwa.common.SUPPORTED_LOCATION
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.cancel
import app.vanshajpahwa.sonora.resources.change
import app.vanshajpahwa.sonora.resources.change_language_warning
import app.vanshajpahwa.sonora.resources.content_country
import app.vanshajpahwa.sonora.resources.language
import app.vanshajpahwa.sonora.resources.manage_your_youtube_accounts
import app.vanshajpahwa.sonora.resources.settings_section_account_region
import app.vanshajpahwa.sonora.resources.warning
import app.vanshajpahwa.sonora.resources.youtube_account
import app.vanshajpahwa.sonora.ui.component.SettingItem
import app.vanshajpahwa.sonora.viewModel.SettingAlertState
import app.vanshajpahwa.sonora.viewModel.SettingBasicAlertState
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SettingsAccountSection(
    viewModel: SettingsViewModel,
    sharedViewModel: SharedViewModel,
    sectionBackdrop: PlatformBackdrop?,
    onShowYouTubeAccounts: () -> Unit,
) {
    val language by viewModel.language.collectAsStateWithLifecycle()
    val location by viewModel.location.collectAsStateWithLifecycle()

    Column(SettingsSectionModifier(sectionBackdrop)) {
        SettingSectionHeader(stringResource(Res.string.settings_section_account_region))
        SettingItem(
            title = stringResource(Res.string.youtube_account),
            subtitle = stringResource(Res.string.manage_your_youtube_accounts),
            onClick = {
                viewModel.getAllGoogleAccount()
                onShowYouTubeAccounts()
            },
        )
        SettingItem(
            title = stringResource(Res.string.language),
            subtitle = SUPPORTED_LANGUAGE.getLanguageFromCode(language ?: "en-US"),
            onClick = {
                viewModel.setAlertData(
                    SettingAlertState(
                        title = runBlocking { getString(Res.string.language) },
                        selectOne =
                            SettingAlertState.SelectData(
                                listSelect =
                                    SUPPORTED_LANGUAGE.items.map {
                                        (it.toString() == SUPPORTED_LANGUAGE.getLanguageFromCode(language ?: "en-US")) to it.toString()
                                    },
                            ),
                        confirm =
                            runBlocking { getString(Res.string.change) } to { state ->
                                val code = SUPPORTED_LANGUAGE.getCodeFromLanguage(state.selectOne?.getSelected() ?: "English")
                                viewModel.setBasicAlertData(
                                    SettingBasicAlertState(
                                        title = runBlocking { getString(Res.string.warning) },
                                        message = runBlocking { getString(Res.string.change_language_warning) },
                                        confirm =
                                            runBlocking { getString(Res.string.change) } to {
                                                sharedViewModel.activityRecreate()
                                                viewModel.setBasicAlertData(null)
                                                viewModel.changeLanguage(code)
                                            },
                                        dismiss = runBlocking { getString(Res.string.cancel) },
                                    ),
                                )
                            },
                        dismiss = runBlocking { getString(Res.string.cancel) },
                    ),
                )
            },
        )
        // The picker lists country names, in name order, and maps the chosen name back to its
        // code: the code is what is stored and sent.
        val countries =
            remember {
                SUPPORTED_LOCATION.items
                    .map { it.toString() to countryDisplayName(it.toString()) }
                    .sortedBy { it.second }
            }
        SettingItem(
            title = stringResource(Res.string.content_country),
            subtitle = location?.takeIf { it.isNotEmpty() }?.let { countryDisplayName(it) }.orNotSet(),
            onClick = {
                viewModel.setAlertData(
                    SettingAlertState(
                        title = runBlocking { getString(Res.string.content_country) },
                        selectOne =
                            SettingAlertState.SelectData(
                                listSelect =
                                    countries.map { (code, name) ->
                                        (code == location) to name
                                    },
                            ),
                        confirm =
                            runBlocking { getString(Res.string.change) } to { state ->
                                val selected = state.selectOne?.getSelected()
                                viewModel.changeLocation(
                                    countries.firstOrNull { it.second == selected }?.first ?: "US",
                                )
                            },
                        dismiss = runBlocking { getString(Res.string.cancel) },
                    ),
                )
            },
        )
    }
}
