package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.common.SponsorBlockType
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.manager.DataStoreManager.Values.TRUE
import app.vanshajpahwa.sonora.extension.displayString
import app.vanshajpahwa.sonora.extension.isValidProxyHost
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.advanced_ai_add_key
import app.vanshajpahwa.sonora.resources.advanced_ai_custom_endpoint
import app.vanshajpahwa.sonora.resources.advanced_ai_model_default
import app.vanshajpahwa.sonora.resources.advanced_ai_translation
import app.vanshajpahwa.sonora.resources.advanced_proxy_server
import app.vanshajpahwa.sonora.resources.advanced_proxy_sign_in
import app.vanshajpahwa.sonora.resources.ai_api_key
import app.vanshajpahwa.sonora.resources.ai_provider
import app.vanshajpahwa.sonora.resources.artist_logo_lookup_description
import app.vanshajpahwa.sonora.resources.artist_logo_lookup_title
import app.vanshajpahwa.sonora.resources.cancel
import app.vanshajpahwa.sonora.resources.categories_sponsor_block
import app.vanshajpahwa.sonora.resources.change
import app.vanshajpahwa.sonora.resources.custom_ai_model_id
import app.vanshajpahwa.sonora.resources.custom_model_id_messages
import app.vanshajpahwa.sonora.resources.default_models
import app.vanshajpahwa.sonora.resources.enable_sponsor_block
import app.vanshajpahwa.sonora.resources.gemini
import app.vanshajpahwa.sonora.resources.http
import app.vanshajpahwa.sonora.resources.invalid
import app.vanshajpahwa.sonora.resources.invalid_api_key
import app.vanshajpahwa.sonora.resources.invalid_host
import app.vanshajpahwa.sonora.resources.invalid_port
import app.vanshajpahwa.sonora.resources.openai
import app.vanshajpahwa.sonora.resources.openai_api_compatible
import app.vanshajpahwa.sonora.resources.proxy
import app.vanshajpahwa.sonora.resources.proxy_description
import app.vanshajpahwa.sonora.resources.proxy_host
import app.vanshajpahwa.sonora.resources.proxy_host_message
import app.vanshajpahwa.sonora.resources.proxy_password
import app.vanshajpahwa.sonora.resources.proxy_password_message
import app.vanshajpahwa.sonora.resources.proxy_port
import app.vanshajpahwa.sonora.resources.proxy_port_message
import app.vanshajpahwa.sonora.resources.proxy_type
import app.vanshajpahwa.sonora.resources.proxy_username
import app.vanshajpahwa.sonora.resources.proxy_username_message
import app.vanshajpahwa.sonora.resources.save
import app.vanshajpahwa.sonora.resources.set
import app.vanshajpahwa.sonora.resources.settings_section_network
import app.vanshajpahwa.sonora.resources.settings_value_added
import app.vanshajpahwa.sonora.resources.skip_sponsor_part_of_video
import app.vanshajpahwa.sonora.resources.socks
import app.vanshajpahwa.sonora.resources.song_stats_lookup_description
import app.vanshajpahwa.sonora.resources.song_stats_lookup_title
import app.vanshajpahwa.sonora.resources.sponsorBlock
import app.vanshajpahwa.sonora.resources.sponsor_block_intro
import app.vanshajpahwa.sonora.resources.sponsor_block_segments
import app.vanshajpahwa.sonora.resources.sponsor_block_segments_count
import app.vanshajpahwa.sonora.resources.sponsor_block_segments_none
import app.vanshajpahwa.sonora.resources.unknown
import app.vanshajpahwa.sonora.resources.use_ai_translation
import app.vanshajpahwa.sonora.resources.use_ai_translation_description
import app.vanshajpahwa.sonora.resources.what_segments_will_be_skipped
import app.vanshajpahwa.sonora.ui.component.LocalSettingsSearchQuery
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.SettingAlertState
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SettingsNetworkSection(
    viewModel: SettingsViewModel,
    translucentCards: Boolean,
) {
    val usingProxy by viewModel.usingProxy.collectAsStateWithLifecycle()
    val songStatsLookupEnabled by viewModel.songStatsLookupEnabled.collectAsStateWithLifecycle()
    val artistLogoLookupEnabled by viewModel.artistLogoLookupEnabled.collectAsStateWithLifecycle()

    SettingsGroup(
        title = stringResource(Res.string.settings_section_network),
        translucentCards = translucentCards,
    ) {
        SettingRow(
            title = stringResource(Res.string.proxy),
            info = stringResource(Res.string.proxy_description),
            checked = usingProxy,
            onCheckedChange = { viewModel.setUsingProxy(it) },
        )
        SettingRow(
            title = stringResource(Res.string.song_stats_lookup_title),
            description = stringResource(Res.string.song_stats_lookup_description),
            checked = songStatsLookupEnabled,
            onCheckedChange = { viewModel.setSongStatsLookupEnabled(it) },
        )
        SettingRow(
            title = stringResource(Res.string.artist_logo_lookup_title),
            description = stringResource(Res.string.artist_logo_lookup_description),
            checked = artistLogoLookupEnabled,
            onCheckedChange = { viewModel.setArtistLogoLookupEnabled(it) },
        )
    }
}

/** Where the proxy is and how to sign in to it. Only there while the proxy is in use. */
@Composable
internal fun SettingsProxySection(
    viewModel: SettingsViewModel,
    translucentCards: Boolean,
) {
    val usingProxy by viewModel.usingProxy.collectAsStateWithLifecycle()
    val proxyType by viewModel.proxyType.collectAsStateWithLifecycle()
    val proxyHost by viewModel.proxyHost.collectAsStateWithLifecycle()
    val proxyPort by viewModel.proxyPort.collectAsStateWithLifecycle()
    val proxyUsername by viewModel.proxyUsername.collectAsStateWithLifecycle()
    val proxyPassword by viewModel.proxyPassword.collectAsStateWithLifecycle()

    AnimatedVisibility(visible = usingProxy) {
        Column(Modifier.fillMaxWidth()) {
            SettingsGroup(
                title = stringResource(Res.string.advanced_proxy_server),
                translucentCards = translucentCards,
            ) {
                SettingSegmentedRow(
                    title = stringResource(Res.string.proxy_type),
                    options =
                        listOf(
                            SettingOption(DataStoreManager.ProxyType.PROXY_TYPE_HTTP, stringResource(Res.string.http)),
                            SettingOption(DataStoreManager.ProxyType.PROXY_TYPE_SOCKS, stringResource(Res.string.socks)),
                        ),
                    selected = proxyType,
                    onSelect = { viewModel.setProxy(it, proxyHost, proxyPort) },
                    showTitle = true,
                )
                SettingRow(
                    title = stringResource(Res.string.proxy_host),
                    value = proxyHost.orNotSet(),
                    onClick = {
                        viewModel.setAlertData(
                            SettingAlertState(
                                title = runBlocking { getString(Res.string.proxy_host) },
                                message = runBlocking { getString(Res.string.proxy_host_message) },
                                textField =
                                    SettingAlertState.TextFieldData(
                                        label = runBlocking { getString(Res.string.proxy_host) },
                                        value = proxyHost,
                                        verifyCodeBlock = {
                                            isValidProxyHost(it) to runBlocking { getString(Res.string.invalid_host) }
                                        },
                                    ),
                                confirm =
                                    runBlocking { getString(Res.string.change) } to { state ->
                                        viewModel.setProxy(
                                            proxyType,
                                            state.textField?.value ?: "",
                                            proxyPort,
                                        )
                                    },
                                dismiss = runBlocking { getString(Res.string.cancel) },
                            ),
                        )
                    },
                )
                SettingRow(
                    title = stringResource(Res.string.proxy_port),
                    value = proxyPort.toString(),
                    onClick = {
                        viewModel.setAlertData(
                            SettingAlertState(
                                title = runBlocking { getString(Res.string.proxy_port) },
                                message = runBlocking { getString(Res.string.proxy_port_message) },
                                textField =
                                    SettingAlertState.TextFieldData(
                                        label = runBlocking { getString(Res.string.proxy_port) },
                                        value = proxyPort.toString(),
                                        verifyCodeBlock = {
                                            (it.toIntOrNull() != null) to runBlocking { getString(Res.string.invalid_port) }
                                        },
                                    ),
                                confirm =
                                    runBlocking { getString(Res.string.change) } to { state ->
                                        viewModel.setProxy(
                                            proxyType,
                                            proxyHost,
                                            state.textField?.value?.toIntOrNull() ?: 0,
                                        )
                                    },
                                dismiss = runBlocking { getString(Res.string.cancel) },
                            ),
                        )
                    },
                )
            }
            SettingsGroup(
                title = stringResource(Res.string.advanced_proxy_sign_in),
                translucentCards = translucentCards,
            ) {
                SettingRow(
                    title = stringResource(Res.string.proxy_username),
                    value = proxyUsername.orNotSet(),
                    onClick = {
                        viewModel.setAlertData(
                            SettingAlertState(
                                title = runBlocking { getString(Res.string.proxy_username) },
                                message = runBlocking { getString(Res.string.proxy_username_message) },
                                textField =
                                    SettingAlertState.TextFieldData(
                                        label = runBlocking { getString(Res.string.proxy_username) },
                                        value = proxyUsername,
                                    ),
                                confirm =
                                    runBlocking { getString(Res.string.change) } to { state ->
                                        viewModel.setProxyCredentials(
                                            state.textField?.value ?: "",
                                            proxyPassword,
                                        )
                                    },
                                dismiss = runBlocking { getString(Res.string.cancel) },
                            ),
                        )
                    },
                )
                SettingRow(
                    title = stringResource(Res.string.proxy_password),
                    value = if (proxyPassword.isEmpty()) "".orNotSet() else "\u2022".repeat(proxyPassword.length),
                    onClick = {
                        viewModel.setAlertData(
                            SettingAlertState(
                                title = runBlocking { getString(Res.string.proxy_password) },
                                message = runBlocking { getString(Res.string.proxy_password_message) },
                                textField =
                                    SettingAlertState.TextFieldData(
                                        label = runBlocking { getString(Res.string.proxy_password) },
                                        value = proxyPassword,
                                    ),
                                confirm =
                                    runBlocking { getString(Res.string.change) } to { state ->
                                        viewModel.setProxyCredentials(
                                            proxyUsername,
                                            state.textField?.value ?: "",
                                        )
                                    },
                                dismiss = runBlocking { getString(Res.string.cancel) },
                            ),
                        )
                    },
                )
            }
        }
    }
}

@Composable
internal fun SettingsAiSection(
    viewModel: SettingsViewModel,
    translucentCards: Boolean,
) {
    val aiProvider by viewModel.aiProvider.collectAsStateWithLifecycle()
    val isHasApiKey by viewModel.isHasApiKey.collectAsStateWithLifecycle()
    val useAITranslation by viewModel.useAITranslation.collectAsStateWithLifecycle()
    val customModelId by viewModel.customModelId.collectAsStateWithLifecycle()
    val customOpenAIBaseUrl by viewModel.customOpenAIBaseUrl.collectAsStateWithLifecycle()
    val customOpenAIHeaders by viewModel.customOpenAIHeaders.collectAsStateWithLifecycle()

    val providers =
        listOf(
            SettingOption(DataStoreManager.AI_PROVIDER_OPENAI, stringResource(Res.string.openai)),
            SettingOption(DataStoreManager.AI_PROVIDER_GEMINI, stringResource(Res.string.gemini)),
            SettingOption(DataStoreManager.AI_PROVIDER_CUSTOM_OPENAI, stringResource(Res.string.openai_api_compatible)),
        )

    Column(Modifier.fillMaxWidth()) {
        SettingsGroup(
            title = stringResource(Res.string.advanced_ai_translation),
            translucentCards = translucentCards,
        ) {
            // The switch never waits for a key: the key row only exists while the switch is on, and
            // translation itself runs only when both are there.
            SettingRow(
                title = stringResource(Res.string.use_ai_translation),
                description = if (useAITranslation && !isHasApiKey) stringResource(Res.string.advanced_ai_add_key) else null,
                searchTerms = stringResource(Res.string.use_ai_translation_description),
                checked = useAITranslation,
                onCheckedChange = { viewModel.setAITranslation(it) },
            )
            AnimatedVisibility(visible = useAITranslation) {
                SettingPickerRow(
                    title = stringResource(Res.string.ai_provider),
                    options = providers,
                    selected = aiProvider,
                    value = providers.firstOrNull { it.value == aiProvider }?.label ?: stringResource(Res.string.unknown),
                    onSelect = { viewModel.setAIProvider(it) },
                )
            }
            AnimatedVisibility(visible = useAITranslation) {
                SettingRow(
                    title = stringResource(Res.string.ai_api_key),
                    value = if (isHasApiKey) stringResource(Res.string.settings_value_added) else "".orNotSet(),
                    onClick = {
                        viewModel.setAlertData(
                            SettingAlertState(
                                title = runBlocking { getString(Res.string.ai_api_key) },
                                textField =
                                    SettingAlertState.TextFieldData(
                                        label = runBlocking { getString(Res.string.ai_api_key) },
                                        value = "",
                                        verifyCodeBlock = {
                                            (it.isNotEmpty()) to runBlocking { getString(Res.string.invalid_api_key) }
                                        },
                                    ),
                                message = "",
                                confirm =
                                    runBlocking { getString(Res.string.set) } to { state ->
                                        viewModel.setAIApiKey(state.textField?.value ?: "")
                                    },
                                dismiss = runBlocking { getString(Res.string.cancel) },
                            ),
                        )
                    },
                )
            }
            AnimatedVisibility(visible = useAITranslation) {
                SettingRow(
                    title = stringResource(Res.string.custom_ai_model_id),
                    value = customModelId.ifEmpty { stringResource(Res.string.advanced_ai_model_default) },
                    info = stringResource(Res.string.default_models),
                    onClick = {
                        viewModel.setAlertData(
                            SettingAlertState(
                                title = runBlocking { getString(Res.string.custom_ai_model_id) },
                                textField =
                                    SettingAlertState.TextFieldData(
                                        label = runBlocking { getString(Res.string.custom_ai_model_id) },
                                        value = "",
                                        verifyCodeBlock = {
                                            (it.isNotEmpty() && !it.contains(" ")) to runBlocking { getString(Res.string.invalid) }
                                        },
                                    ),
                                message = runBlocking { getString(Res.string.custom_model_id_messages) },
                                confirm =
                                    runBlocking { getString(Res.string.set) } to { state ->
                                        viewModel.setCustomModelId(state.textField?.value ?: "")
                                    },
                                dismiss = runBlocking { getString(Res.string.cancel) },
                            ),
                        )
                    },
                )
            }
        }
        // Only an OpenAI compatible server of the user's own needs an address and headers.
        AnimatedVisibility(visible = useAITranslation && aiProvider == DataStoreManager.AI_PROVIDER_CUSTOM_OPENAI) {
            SettingsGroup(
                title = stringResource(Res.string.advanced_ai_custom_endpoint),
                translucentCards = translucentCards,
            ) {
                SettingRow(
                    title = "Custom Base URL",
                    value = customOpenAIBaseUrl.ifEmpty { "https://api.openai.com/v1/" },
                    onClick = {
                        viewModel.setAlertData(
                            SettingAlertState(
                                title = "Custom Base URL",
                                textField =
                                    SettingAlertState.TextFieldData(
                                        label = "Base URL",
                                        value = customOpenAIBaseUrl,
                                        verifyCodeBlock = {
                                            (it.isEmpty() || it.startsWith("http")) to "Invalid URL format"
                                        },
                                    ),
                                message = "Enter OpenAI-compatible API base URL (e.g., https://api.openai.com/v1/)",
                                confirm =
                                    runBlocking { getString(Res.string.set) } to { state ->
                                        viewModel.setCustomOpenAIBaseUrl(state.textField?.value ?: "")
                                    },
                                dismiss = runBlocking { getString(Res.string.cancel) },
                            ),
                        )
                    },
                )
                SettingRow(
                    title = "Custom Headers",
                    value =
                        if (customOpenAIHeaders.isNotEmpty()) stringResource(Res.string.settings_value_added) else "".orNotSet(),
                    onClick = {
                        viewModel.setAlertData(
                            SettingAlertState(
                                title = "Custom Headers (JSON)",
                                textField =
                                    SettingAlertState.TextFieldData(
                                        label = "Headers JSON",
                                        value = customOpenAIHeaders,
                                        verifyCodeBlock = { input ->
                                            if (input.isEmpty()) {
                                                true to null
                                            } else {
                                                val trimmed = input.trim()
                                                (trimmed.startsWith("{") && trimmed.endsWith("}")) to "Invalid JSON format"
                                            }
                                        },
                                    ),
                                message = "Enter custom headers in JSON format:\n{\"key1\":\"value1\",\"key2\":\"value2\"}",
                                confirm =
                                    runBlocking { getString(Res.string.set) } to { state ->
                                        viewModel.setCustomOpenAIHeaders(state.textField?.value ?: "")
                                    },
                                dismiss = runBlocking { getString(Res.string.cancel) },
                            ),
                        )
                    },
                )
            }
        }
    }
}

@Composable
internal fun SettingsSponsorBlockSection(
    viewModel: SettingsViewModel,
    translucentCards: Boolean,
) {
    val enableSponsorBlock by remember { viewModel.sponsorBlockEnabled.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val skipSegments by viewModel.sponsorBlockCategories.collectAsStateWithLifecycle()

    val types = SponsorBlockType.toList()
    val listName = types.map { it.displayString() }
    val chosen = listName.filterIndexed { index, _ -> skipSegments?.contains(types[index].value) == true }
    // Two names fit beside the title. More than that is shown as a count.
    val segmentsValue =
        when {
            chosen.isEmpty() -> stringResource(Res.string.sponsor_block_segments_none)
            chosen.size <= 2 -> chosen.joinToString(", ")
            else -> stringResource(Res.string.sponsor_block_segments_count, chosen.size)
        }

    Column(Modifier.fillMaxWidth()) {
        SettingsGroup(
            title = stringResource(Res.string.sponsorBlock),
            translucentCards = translucentCards,
        ) {
            SettingRow(
                title = stringResource(Res.string.enable_sponsor_block),
                description = stringResource(Res.string.skip_sponsor_part_of_video),
                checked = enableSponsorBlock,
                onCheckedChange = { viewModel.setSponsorBlockEnabled(it) },
            )
            AnimatedVisibility(visible = enableSponsorBlock) {
                SettingRow(
                    title = stringResource(Res.string.sponsor_block_segments),
                    value = segmentsValue,
                    searchTerms =
                        stringResource(Res.string.categories_sponsor_block) + " " +
                            stringResource(Res.string.what_segments_will_be_skipped),
                    onClick = {
                        viewModel.setAlertData(
                            SettingAlertState(
                                title = runBlocking { getString(Res.string.sponsor_block_segments) },
                                multipleSelect =
                                    SettingAlertState.SelectData(
                                        listSelect =
                                            listName.mapIndexed { index, item ->
                                                (skipSegments?.contains(types[index].value) == true) to item
                                            },
                                    ),
                                confirm =
                                    runBlocking { getString(Res.string.save) } to { state ->
                                        viewModel.setSponsorBlockCategories(
                                            state.multipleSelect
                                                ?.getListSelected()
                                                ?.mapNotNull { selected -> types.getOrNull(listName.indexOf(selected))?.value }
                                                ?.toCollection(ArrayList()) ?: arrayListOf(),
                                        )
                                    },
                                dismiss = runBlocking { getString(Res.string.cancel) },
                            ),
                        )
                    },
                )
            }
        }
        // Not a setting, so it has nothing to match a search against.
        if (LocalSettingsSearchQuery.current.isBlank()) {
            val beforeUrl = stringResource(Res.string.sponsor_block_intro).substringBefore("https://sponsor.ajay.app/")
            val afterUrl = stringResource(Res.string.sponsor_block_intro).substringAfter("https://sponsor.ajay.app/")
            Text(
                buildAnnotatedString {
                    append(beforeUrl)
                    withLink(
                        LinkAnnotation.Url(
                            "https://sponsor.ajay.app/",
                            TextLinkStyles(style = SpanStyle(color = MaterialTheme.colorScheme.primary)),
                        ),
                    ) {
                        append("https://sponsor.ajay.app/")
                    }
                    append(afterUrl)
                },
                style = typo().bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 16.dp),
            )
        }
    }
}
