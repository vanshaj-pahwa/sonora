package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.sonora.extension.isTwoLetterCode
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.anonymous
import app.vanshajpahwa.sonora.resources.better_lyrics
import app.vanshajpahwa.sonora.resources.cancel
import app.vanshajpahwa.sonora.resources.change
import app.vanshajpahwa.sonora.resources.contributor_email
import app.vanshajpahwa.sonora.resources.contributor_name
import app.vanshajpahwa.sonora.resources.help_build_lyrics_database
import app.vanshajpahwa.sonora.resources.help_build_lyrics_database_description
import app.vanshajpahwa.sonora.resources.invalid
import app.vanshajpahwa.sonora.resources.invalid_language_code
import app.vanshajpahwa.sonora.resources.lrclib
import app.vanshajpahwa.sonora.resources.main_lyrics_provider
import app.vanshajpahwa.sonora.resources.set
import app.vanshajpahwa.sonora.resources.settings_group_lyrics_languages
import app.vanshajpahwa.sonora.resources.settings_group_lyrics_provider
import app.vanshajpahwa.sonora.resources.sonora_lyrics
import app.vanshajpahwa.sonora.resources.translation_language
import app.vanshajpahwa.sonora.resources.translation_language_message
import app.vanshajpahwa.sonora.resources.unknown
import app.vanshajpahwa.sonora.resources.youtube_subtitle_language
import app.vanshajpahwa.sonora.resources.youtube_subtitle_language_message
import app.vanshajpahwa.sonora.resources.youtube_transcript
import app.vanshajpahwa.sonora.viewModel.SettingAlertState
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SettingsLyricsSection(
    viewModel: SettingsViewModel,
    translucentCards: Boolean,
) {
    val mainLyricsProvider by viewModel.mainLyricsProvider.collectAsStateWithLifecycle()
    val youtubeSubtitleLanguage by viewModel.youtubeSubtitleLanguage.collectAsStateWithLifecycle()
    val translationLanguage by viewModel.translationLanguage.collectAsStateWithLifecycle()
    val helpBuildLyricsDatabase by viewModel.helpBuildLyricsDatabase.collectAsStateWithLifecycle()
    val contributor by viewModel.contributor.collectAsStateWithLifecycle()

    val providerOptions =
        listOf(
            SettingOption(DataStoreManager.SONORA, stringResource(Res.string.sonora_lyrics)),
            SettingOption(DataStoreManager.YOUTUBE, stringResource(Res.string.youtube_transcript)),
            SettingOption(DataStoreManager.LRCLIB, stringResource(Res.string.lrclib)),
            SettingOption(DataStoreManager.BETTER_LYRICS, stringResource(Res.string.better_lyrics)),
        )

    Column {
        SettingsGroup(
            title = stringResource(Res.string.settings_group_lyrics_provider),
            translucentCards = translucentCards,
        ) {
            SettingPickerRow(
                title = stringResource(Res.string.main_lyrics_provider),
                options = providerOptions,
                selected = mainLyricsProvider.orEmpty(),
                onSelect = { viewModel.setLyricsProvider(it) },
                value =
                    providerOptions.firstOrNull { it.value == mainLyricsProvider }?.label
                        ?: stringResource(Res.string.unknown),
            )
            SettingRow(
                title = stringResource(Res.string.help_build_lyrics_database),
                description = stringResource(Res.string.help_build_lyrics_database_description),
                checked = helpBuildLyricsDatabase,
                onCheckedChange = { viewModel.setHelpBuildLyricsDatabase(it) },
            )
            AnimatedVisibility(visible = helpBuildLyricsDatabase) {
                SettingRow(
                    title = stringResource(Res.string.contributor_name),
                    value = contributor.first.orNotSet(),
                    searchTerms = stringResource(Res.string.anonymous),
                    onClick = {
                        viewModel.setAlertData(
                            SettingAlertState(
                                title = runBlocking { getString(Res.string.contributor_name) },
                                textField =
                                    SettingAlertState.TextFieldData(
                                        label = runBlocking { getString(Res.string.contributor_name) },
                                        value = "",
                                    ),
                                message = "",
                                confirm =
                                    runBlocking { getString(Res.string.set) } to { state ->
                                        viewModel.setContributorName(state.textField?.value ?: "")
                                    },
                                dismiss = runBlocking { getString(Res.string.cancel) },
                            ),
                        )
                    },
                )
            }
            AnimatedVisibility(visible = helpBuildLyricsDatabase) {
                SettingRow(
                    title = stringResource(Res.string.contributor_email),
                    value = contributor.second.orNotSet(),
                    searchTerms = stringResource(Res.string.anonymous),
                    onClick = {
                        viewModel.setAlertData(
                            SettingAlertState(
                                title = runBlocking { getString(Res.string.contributor_email) },
                                textField =
                                    SettingAlertState.TextFieldData(
                                        label = runBlocking { getString(Res.string.contributor_email) },
                                        value = "",
                                        verifyCodeBlock = {
                                            if (it.isNotEmpty()) {
                                                (it.contains("@")) to runBlocking { getString(Res.string.invalid) }
                                            } else {
                                                true to ""
                                            }
                                        },
                                    ),
                                message = "",
                                confirm =
                                    runBlocking { getString(Res.string.set) } to { state ->
                                        viewModel.setContributorEmail(state.textField?.value ?: "")
                                    },
                                dismiss = runBlocking { getString(Res.string.cancel) },
                            ),
                        )
                    },
                )
            }
        }
        SettingsGroup(
            title = stringResource(Res.string.settings_group_lyrics_languages),
            translucentCards = translucentCards,
        ) {
            SettingRow(
                title = stringResource(Res.string.translation_language),
                value = translationLanguage?.takeIf { it.isNotEmpty() }?.let { languageDisplayName(it) }.orNotSet(),
                onClick = {
                    viewModel.setAlertData(
                        SettingAlertState(
                            title = runBlocking { getString(Res.string.translation_language) },
                            textField =
                                SettingAlertState.TextFieldData(
                                    label = runBlocking { getString(Res.string.translation_language) },
                                    value = translationLanguage ?: "",
                                    verifyCodeBlock = {
                                        (it.length == 2 && it.isTwoLetterCode()) to
                                            runBlocking { getString(Res.string.invalid_language_code) }
                                    },
                                ),
                            message = runBlocking { getString(Res.string.translation_language_message) },
                            confirm =
                                runBlocking { getString(Res.string.change) } to { state ->
                                    viewModel.setTranslationLanguage(state.textField?.value ?: "")
                                },
                            dismiss = runBlocking { getString(Res.string.cancel) },
                        ),
                    )
                },
            )
            SettingRow(
                title = stringResource(Res.string.youtube_subtitle_language),
                value = youtubeSubtitleLanguage.takeIf { it.isNotEmpty() }?.let { languageDisplayName(it) }.orNotSet(),
                onClick = {
                    viewModel.setAlertData(
                        SettingAlertState(
                            title = runBlocking { getString(Res.string.youtube_subtitle_language) },
                            textField =
                                SettingAlertState.TextFieldData(
                                    label = runBlocking { getString(Res.string.youtube_subtitle_language) },
                                    value = youtubeSubtitleLanguage,
                                    verifyCodeBlock = {
                                        (it.length == 2 && it.isTwoLetterCode()) to
                                            runBlocking { getString(Res.string.invalid_language_code) }
                                    },
                                ),
                            message = runBlocking { getString(Res.string.youtube_subtitle_language_message) },
                            confirm =
                                runBlocking { getString(Res.string.change) } to { state ->
                                    viewModel.setYoutubeSubtitleLanguage(state.textField?.value ?: "")
                                },
                            dismiss = runBlocking { getString(Res.string.cancel) },
                        ),
                    )
                },
            )
        }
    }
}
