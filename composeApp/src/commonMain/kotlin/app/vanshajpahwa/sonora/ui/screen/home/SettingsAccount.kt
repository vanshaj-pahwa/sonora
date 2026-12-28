package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.common.SUPPORTED_LANGUAGE
import app.vanshajpahwa.common.SUPPORTED_LOCATION
import app.vanshajpahwa.domain.utils.LocalResource
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.account_sign_out
import app.vanshajpahwa.sonora.resources.account_sign_out_keeps
import app.vanshajpahwa.sonora.resources.account_sign_out_title
import app.vanshajpahwa.sonora.resources.cancel
import app.vanshajpahwa.sonora.resources.change
import app.vanshajpahwa.sonora.resources.change_language_warning
import app.vanshajpahwa.sonora.resources.content_country
import app.vanshajpahwa.sonora.resources.guest
import app.vanshajpahwa.sonora.resources.language
import app.vanshajpahwa.sonora.resources.manage_your_youtube_accounts
import app.vanshajpahwa.sonora.resources.warning
import app.vanshajpahwa.sonora.resources.youtube_account
import app.vanshajpahwa.sonora.ui.component.ConfirmDialog
import app.vanshajpahwa.sonora.viewModel.SettingBasicAlertState
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import org.jetbrains.compose.resources.stringResource
import app.vanshajpahwa.sonora.ui.component.PickerOption

@Composable
internal fun SettingsAccountSection(
    viewModel: SettingsViewModel,
    sharedViewModel: SharedViewModel,
    translucentCards: Boolean,
    onShowYouTubeAccounts: () -> Unit,
) {
    val language by viewModel.language.collectAsStateWithLifecycle()
    val location by viewModel.location.collectAsStateWithLifecycle()
    val googleAccounts by viewModel.googleAccounts.collectAsStateWithLifecycle()

    // Empty until the accounts have loaded, so the row does not claim there is none for a moment
    // on the way to showing a name.
    val accountValue =
        if (googleAccounts is LocalResource.Success) {
            val accounts = googleAccounts.data.orEmpty()
            accounts.firstOrNull { it.isUsed }?.name?.takeIf { it.isNotBlank() }
                ?: if (accounts.isEmpty()) "".orNotSet() else stringResource(Res.string.guest)
        } else {
            null
        }

    val usedAccount = googleAccounts.data?.firstOrNull { it.isUsed }
    var confirmSignOut by rememberSaveable { mutableStateOf(false) }

    val languageOptions =
        remember {
            SUPPORTED_LANGUAGE.codes.mapIndexed { index, code ->
                PickerOption(code, SUPPORTED_LANGUAGE.items.getOrNull(index)?.toString() ?: code)
            }
        }
    // Resolved through the name so that an older code for the same language still selects its entry.
    val languageName = SUPPORTED_LANGUAGE.getLanguageFromCode(language ?: "en-US")
    val languageCode = SUPPORTED_LANGUAGE.getCodeFromLanguage(languageName)

    // The picker lists country names in name order. The code is what is stored and sent.
    val countryOptions =
        remember {
            SUPPORTED_LOCATION.items
                .map { PickerOption(it.toString(), countryDisplayName(it.toString())) }
                .sortedBy { it.label }
        }

    val warningTitle = stringResource(Res.string.warning)
    val warningMessage = stringResource(Res.string.change_language_warning)
    val changeLabel = stringResource(Res.string.change)
    val cancelLabel = stringResource(Res.string.cancel)

    SettingsGroup(title = null, translucentCards = translucentCards) {
        SettingRow(
            title = stringResource(Res.string.youtube_account),
            value = accountValue,
            searchTerms = stringResource(Res.string.manage_your_youtube_accounts),
            onClick = {
                viewModel.getAllGoogleAccount()
                onShowYouTubeAccounts()
            },
        )
        if (usedAccount != null) {
            SettingRow(
                title = stringResource(Res.string.account_sign_out),
                onClick = { confirmSignOut = true },
            )
        }
        SettingPickerRow(
            title = stringResource(Res.string.language),
            options = languageOptions,
            selected = languageCode,
            value = languageName,
            onSelect = { code ->
                if (code != languageCode) {
                    viewModel.setBasicAlertData(
                        SettingBasicAlertState(
                            title = warningTitle,
                            message = warningMessage,
                            confirm =
                                changeLabel to {
                                    sharedViewModel.activityRecreate()
                                    viewModel.setBasicAlertData(null)
                                    viewModel.changeLanguage(code)
                                },
                            dismiss = cancelLabel,
                        ),
                    )
                }
            },
        )
        SettingPickerRow(
            title = stringResource(Res.string.content_country),
            options = countryOptions,
            selected = location.orEmpty(),
            value = location?.takeIf { it.isNotEmpty() }?.let { countryDisplayName(it) }.orNotSet(),
            onSelect = { viewModel.changeLocation(it) },
        )
    }

    if (confirmSignOut && usedAccount != null) {
        ConfirmDialog(
            title = stringResource(Res.string.account_sign_out_title, usedAccount.name),
            text = stringResource(Res.string.account_sign_out_keeps),
            confirmText = stringResource(Res.string.account_sign_out),
            onConfirm = {
                confirmSignOut = false
                viewModel.signOutAccount(usedAccount)
            },
            onDismiss = { confirmSignOut = false },
            danger = true,
        )
    }
}
