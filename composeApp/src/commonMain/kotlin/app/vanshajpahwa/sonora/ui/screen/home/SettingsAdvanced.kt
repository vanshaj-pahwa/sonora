package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Column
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
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.extension.displayString
import app.vanshajpahwa.sonora.extension.isValidProxyHost
import app.vanshajpahwa.sonora.resources.Res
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
import app.vanshajpahwa.sonora.resources.settings_section_ai
import app.vanshajpahwa.sonora.resources.settings_section_network
import app.vanshajpahwa.sonora.resources.settings_value_not_set
import app.vanshajpahwa.sonora.resources.skip_sponsor_part_of_video
import app.vanshajpahwa.sonora.resources.socks
import app.vanshajpahwa.sonora.resources.song_stats_lookup_description
import app.vanshajpahwa.sonora.resources.song_stats_lookup_title
import app.vanshajpahwa.sonora.resources.sponsorBlock
import app.vanshajpahwa.sonora.resources.sponsor_block_intro
import app.vanshajpahwa.sonora.resources.unknown
import app.vanshajpahwa.sonora.resources.use_ai_translation
import app.vanshajpahwa.sonora.resources.use_ai_translation_description
import app.vanshajpahwa.sonora.resources.what_segments_will_be_skipped
import app.vanshajpahwa.sonora.ui.component.LocalSettingsSearchQuery
import app.vanshajpahwa.sonora.ui.component.SettingItem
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
    sectionBackdrop: PlatformBackdrop?,
) {
    val usingProxy by viewModel.usingProxy.collectAsStateWithLifecycle()
    val songStatsLookupEnabled by viewModel.songStatsLookupEnabled.collectAsStateWithLifecycle()
    val artistLogoLookupEnabled by viewModel.artistLogoLookupEnabled.collectAsStateWithLifecycle()

    Column(SettingsSectionModifier(sectionBackdrop)) {
        SettingSectionHeader(stringResource(Res.string.settings_section_network))
        SettingItem(
            title = stringResource(Res.string.proxy),
            subtitle = stringResource(Res.string.proxy_description),
            switch = (usingProxy to { viewModel.setUsingProxy(it) }),
        )
        SettingItem(
            title = stringResource(Res.string.song_stats_lookup_title),
            subtitle = stringResource(Res.string.song_stats_lookup_description),
            switch = (songStatsLookupEnabled to { viewModel.setSongStatsLookupEnabled(it) }),
        )
        SettingItem(
            title = stringResource(Res.string.artist_logo_lookup_title),
            subtitle = stringResource(Res.string.artist_logo_lookup_description),
            switch = (artistLogoLookupEnabled to { viewModel.setArtistLogoLookupEnabled(it) }),
        )
    }
}

@Composable
internal fun SettingsProxySection(
    viewModel: SettingsViewModel,
) {
    val usingProxy by viewModel.usingProxy.collectAsStateWithLifecycle()
    val proxyType by viewModel.proxyType.collectAsStateWithLifecycle()
    val proxyHost by viewModel.proxyHost.collectAsStateWithLifecycle()
    val proxyPort by viewModel.proxyPort.collectAsStateWithLifecycle()
    val proxyUsername by viewModel.proxyUsername.collectAsStateWithLifecycle()
    val proxyPassword by viewModel.proxyPassword.collectAsStateWithLifecycle()

    Crossfade(usingProxy) { it ->
        if (it) {
            Column {
                SettingItem(
                    title = stringResource(Res.string.proxy_type),
                    subtitle =
                        when (proxyType) {
                            DataStoreManager.ProxyType.PROXY_TYPE_HTTP -> stringResource(Res.string.http)
                            DataStoreManager.ProxyType.PROXY_TYPE_SOCKS -> stringResource(Res.string.socks)
                        },
                    onClick = {
                        viewModel.setAlertData(
                            SettingAlertState(
                                title = runBlocking { getString(Res.string.proxy_type) },
                                selectOne =
                                    SettingAlertState.SelectData(
                                        listSelect =
                                            listOf(
                                                (proxyType == DataStoreManager.ProxyType.PROXY_TYPE_HTTP) to
                                                    runBlocking {
                                                        getString(
                                                            Res.string.http,
                                                        )
                                                    },
                                                (proxyType == DataStoreManager.ProxyType.PROXY_TYPE_SOCKS) to
                                                    runBlocking { getString(Res.string.socks) },
                                            ),
                                    ),
                                confirm =
                                    runBlocking { getString(Res.string.change) } to { state ->
                                        viewModel.setProxy(
                                            if (state.selectOne?.getSelected() == runBlocking { getString(Res.string.socks) }) {
                                                DataStoreManager.ProxyType.PROXY_TYPE_SOCKS
                                            } else {
                                                DataStoreManager.ProxyType.PROXY_TYPE_HTTP
                                            },
                                            proxyHost,
                                            proxyPort,
                                        )
                                    },
                                dismiss = runBlocking { getString(Res.string.cancel) },
                            ),
                        )
                    },
                )
                SettingItem(
                    title = stringResource(Res.string.proxy_host),
                    subtitle = proxyHost.orNotSet(),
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
                SettingItem(
                    title = stringResource(Res.string.proxy_port),
                    subtitle = proxyPort.toString(),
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
                SettingItem(
                    title = stringResource(Res.string.proxy_username),
                    subtitle = proxyUsername.orNotSet(),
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
                SettingItem(
                    title = stringResource(Res.string.proxy_password),
                    subtitle =
                        if (proxyPassword.isEmpty()) {
                            stringResource(Res.string.settings_value_not_set)
                        } else {
                            "\u2022".repeat(proxyPassword.length)
                        },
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
    sectionBackdrop: PlatformBackdrop?,
) {
    val mainLyricsProvider by viewModel.mainLyricsProvider.collectAsStateWithLifecycle()
    val aiProvider by viewModel.aiProvider.collectAsStateWithLifecycle()
    val isHasApiKey by viewModel.isHasApiKey.collectAsStateWithLifecycle()
    val useAITranslation by viewModel.useAITranslation.collectAsStateWithLifecycle()
    val customModelId by viewModel.customModelId.collectAsStateWithLifecycle()
    val customOpenAIBaseUrl by viewModel.customOpenAIBaseUrl.collectAsStateWithLifecycle()
    val customOpenAIHeaders by viewModel.customOpenAIHeaders.collectAsStateWithLifecycle()

    Column(SettingsSectionModifier(sectionBackdrop)) {
        SettingSectionHeader(stringResource(Res.string.settings_section_ai))
        SettingItem(
            title = stringResource(Res.string.ai_provider),
            subtitle =
                when (aiProvider) {
                    DataStoreManager.AI_PROVIDER_OPENAI -> stringResource(Res.string.openai)
                    DataStoreManager.AI_PROVIDER_GEMINI -> stringResource(Res.string.gemini)
                    DataStoreManager.AI_PROVIDER_CUSTOM_OPENAI -> stringResource(Res.string.openai_api_compatible)
                    else -> stringResource(Res.string.unknown)
                },
            onClick = {
                viewModel.setAlertData(
                    SettingAlertState(
                        title = runBlocking { getString(Res.string.ai_provider) },
                        selectOne =
                            SettingAlertState.SelectData(
                                listSelect =
                                    listOf(
                                        (mainLyricsProvider == DataStoreManager.AI_PROVIDER_OPENAI) to
                                            runBlocking { getString(Res.string.openai) },
                                        (mainLyricsProvider == DataStoreManager.AI_PROVIDER_GEMINI) to
                                            runBlocking { getString(Res.string.gemini) },
                                        (mainLyricsProvider == DataStoreManager.AI_PROVIDER_CUSTOM_OPENAI) to
                                            runBlocking { getString(Res.string.openai_api_compatible) },
                                    ),
                            ),
                        confirm =
                            runBlocking { getString(Res.string.change) } to { state ->
                                viewModel.setAIProvider(
                                    when (state.selectOne?.getSelected()) {
                                        runBlocking { getString(Res.string.openai) } -> DataStoreManager.AI_PROVIDER_OPENAI
                                        runBlocking { getString(Res.string.gemini) } -> DataStoreManager.AI_PROVIDER_GEMINI
                                        runBlocking {
                                            getString(
                                                Res.string.openai_api_compatible,
                                            )
                                        },
                                        -> DataStoreManager.AI_PROVIDER_CUSTOM_OPENAI

                                        else -> DataStoreManager.AI_PROVIDER_OPENAI
                                    },
                                )
                            },
                        dismiss = runBlocking { getString(Res.string.cancel) },
                    ),
                )
            },
        )
        SettingItem(
            title = stringResource(Res.string.ai_api_key),
            subtitle = if (isHasApiKey) "XXXXXXXXXX" else stringResource(Res.string.settings_value_not_set),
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
        SettingItem(
            title = stringResource(Res.string.custom_ai_model_id),
            subtitle = customModelId.ifEmpty { stringResource(Res.string.default_models) },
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
        // Custom OpenAI Base URL - only show when Custom OpenAI is selected
        if (aiProvider == DataStoreManager.AI_PROVIDER_CUSTOM_OPENAI) {
            SettingItem(
                title = "Custom Base URL",
                subtitle = customOpenAIBaseUrl.ifEmpty { "https://api.openai.com/v1/" },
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
            SettingItem(
                title = "Custom Headers",
                subtitle = if (customOpenAIHeaders.isNotEmpty()) "Configured" else stringResource(Res.string.settings_value_not_set),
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
                                            try {
                                                // Simple validation: check if it looks like JSON
                                                val trimmed = input.trim()
                                                (trimmed.startsWith("{") && trimmed.endsWith("}")) to "Invalid JSON format"
                                            } catch (e: Exception) {
                                                false to "Invalid JSON format"
                                            }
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
        SettingItem(
            title = stringResource(Res.string.use_ai_translation),
            subtitle = stringResource(Res.string.use_ai_translation_description),
            switch = (useAITranslation to { viewModel.setAITranslation(it) }),
            isEnable = isHasApiKey,
            onDisable = {
                if (useAITranslation) {
                    viewModel.setAITranslation(false)
                }
            },
        )
    }
}

@Composable
internal fun SettingsSponsorBlockSection(
    viewModel: SettingsViewModel,
    sectionBackdrop: PlatformBackdrop?,
) {
    val enableSponsorBlock by remember { viewModel.sponsorBlockEnabled.map { it == TRUE } }.collectAsStateWithLifecycle(initialValue = false)
    val skipSegments by viewModel.sponsorBlockCategories.collectAsStateWithLifecycle()

    Column(SettingsSectionModifier(sectionBackdrop)) {
        SettingSectionHeader(stringResource(Res.string.sponsorBlock))
        SettingItem(
            title = stringResource(Res.string.enable_sponsor_block),
            subtitle = stringResource(Res.string.skip_sponsor_part_of_video),
            switch = (enableSponsorBlock to { viewModel.setSponsorBlockEnabled(it) }),
        )
        val listName =
            SponsorBlockType.toList().map { it.displayString() }
        SettingItem(
            title = stringResource(Res.string.categories_sponsor_block),
            subtitle = stringResource(Res.string.what_segments_will_be_skipped),
            onClick = {
                viewModel.setAlertData(
                    SettingAlertState(
                        title = runBlocking { getString(Res.string.categories_sponsor_block) },
                        multipleSelect =
                            SettingAlertState.SelectData(
                                listSelect =
                                    listName
                                        .mapIndexed { index, item ->
                                            (
                                                skipSegments?.contains(
                                                    SponsorBlockType.toList().getOrNull(index)?.value,
                                                ) == true
                                            ) to item
                                        }.also {
                                            Logger.w("SettingScreen", "SettingAlertState: $skipSegments")
                                            Logger.w("SettingScreen", "SettingAlertState: $it")
                                        },
                            ),
                        confirm =
                            runBlocking { getString(Res.string.save) } to { state ->
                                viewModel.setSponsorBlockCategories(
                                    state.multipleSelect
                                        ?.getListSelected()
                                        ?.map { selected ->
                                            listName.indexOf(selected)
                                        }?.mapNotNull { s ->
                                            SponsorBlockType.toList().getOrNull(s).let {
                                                it?.value
                                            }
                                        }?.toCollection(ArrayList()) ?: arrayListOf(),
                                )
                            },
                        dismiss = runBlocking { getString(Res.string.cancel) },
                    ),
                )
            },
            isEnable = enableSponsorBlock,
        )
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
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            )
        }
    }
}
