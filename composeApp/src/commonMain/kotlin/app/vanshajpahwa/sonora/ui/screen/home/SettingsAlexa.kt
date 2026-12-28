package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.domain.mediaservice.alexa.AlexaLinkState
import app.vanshajpahwa.domain.mediaservice.alexa.AlexaMode
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.alexa_address
import app.vanshajpahwa.sonora.resources.alexa_address_error
import app.vanshajpahwa.sonora.resources.alexa_address_hint
import app.vanshajpahwa.sonora.resources.alexa_battery
import app.vanshajpahwa.sonora.resources.alexa_battery_allow
import app.vanshajpahwa.sonora.resources.alexa_battery_ok
import app.vanshajpahwa.sonora.resources.alexa_connected
import app.vanshajpahwa.sonora.resources.alexa_connecting
import app.vanshajpahwa.sonora.resources.alexa_footer
import app.vanshajpahwa.sonora.resources.alexa_key
import app.vanshajpahwa.sonora.resources.alexa_key_error
import app.vanshajpahwa.sonora.resources.alexa_key_hint
import app.vanshajpahwa.sonora.resources.alexa_key_saved
import app.vanshajpahwa.sonora.resources.alexa_mode
import app.vanshajpahwa.sonora.resources.alexa_no_internet
import app.vanshajpahwa.sonora.resources.alexa_not_set
import app.vanshajpahwa.sonora.resources.alexa_not_set_up
import app.vanshajpahwa.sonora.resources.alexa_off
import app.vanshajpahwa.sonora.resources.alexa_other_phone
import app.vanshajpahwa.sonora.resources.alexa_wrong_address
import app.vanshajpahwa.sonora.resources.alexa_wrong_key
import app.vanshajpahwa.sonora.resources.save
import app.vanshajpahwa.sonora.viewModel.SettingAlertState
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SettingsAlexaSection(
    viewModel: SettingsViewModel,
    translucentCards: Boolean,
    mode: AlexaMode,
) {
    val isOn by mode.isOn.collectAsStateWithLifecycle()
    val state by mode.state.collectAsStateWithLifecycle()
    val address by mode.address.collectAsStateWithLifecycle()
    val hasKey by mode.hasKey.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    // Android changes it on a page of its own, so it is read again on the way back.
    var isUnrestricted by remember { mutableStateOf(mode.isBatteryUnrestricted()) }
    LifecycleResumeEffect(mode) {
        isUnrestricted = mode.isBatteryUnrestricted()
        onPauseOrDispose { }
    }

    fun ask(
        title: StringResource,
        hint: StringResource,
        error: StringResource,
        value: String,
        isRight: (String) -> Boolean,
        save: (String) -> Unit,
    ) {
        scope.launch {
            val errorText = getString(error)
            viewModel.setAlertData(
                SettingAlertState(
                    title = getString(title),
                    message = getString(hint),
                    textField =
                        SettingAlertState.TextFieldData(
                            label = getString(title),
                            value = value,
                            isSecret = title == Res.string.alexa_key,
                            // Nothing typed is not a mistake yet.
                            verifyCodeBlock = { isRight(it) to errorText.takeIf { _ -> it.isNotEmpty() } },
                        ),
                    confirm =
                        getString(Res.string.save) to { typed ->
                            save(typed.textField?.value.orEmpty())
                            viewModel.setAlertData(null)
                        },
                ),
            )
        }
    }

    Column {
        SettingsGroup(title = null, translucentCards = translucentCards, footer = stringResource(Res.string.alexa_footer)) {
            SettingRow(
                title = stringResource(Res.string.alexa_mode),
                description = stringResource(state.text),
                checked = isOn,
                onCheckedChange = { on ->
                    mode.turn(on)
                    if (on && !mode.isBatteryUnrestricted()) mode.askForUnrestrictedBattery()
                },
            )
            SettingRow(
                title = stringResource(Res.string.alexa_address),
                description = address.ifEmpty { stringResource(Res.string.alexa_not_set) },
                showArrow = true,
                onClick = {
                    ask(Res.string.alexa_address, Res.string.alexa_address_hint, Res.string.alexa_address_error, address, mode::isAddress, mode::setAddress)
                },
            )
            SettingRow(
                title = stringResource(Res.string.alexa_key),
                description = stringResource(if (hasKey) Res.string.alexa_key_saved else Res.string.alexa_not_set),
                showArrow = true,
                onClick = { ask(Res.string.alexa_key, Res.string.alexa_key_hint, Res.string.alexa_key_error, "", mode::isKey, mode::setKey) },
            )
            SettingRow(
                title = stringResource(Res.string.alexa_battery),
                description = stringResource(if (isUnrestricted) Res.string.alexa_battery_ok else Res.string.alexa_battery_allow),
                showArrow = !isUnrestricted,
                onClick = if (isUnrestricted) null else mode::askForUnrestrictedBattery,
            )
        }
    }
}

private val AlexaLinkState.text: StringResource
    get() =
        when (this) {
            AlexaLinkState.Off -> Res.string.alexa_off
            AlexaLinkState.NotSetUp -> Res.string.alexa_not_set_up
            AlexaLinkState.Connecting -> Res.string.alexa_connecting
            AlexaLinkState.Connected -> Res.string.alexa_connected
            AlexaLinkState.NoInternet -> Res.string.alexa_no_internet
            AlexaLinkState.WrongAddress -> Res.string.alexa_wrong_address
            AlexaLinkState.WrongKey -> Res.string.alexa_wrong_key
            AlexaLinkState.OtherPhone -> Res.string.alexa_other_phone
        }
