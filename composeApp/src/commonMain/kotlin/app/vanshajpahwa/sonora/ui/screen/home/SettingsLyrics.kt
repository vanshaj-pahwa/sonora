package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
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
import app.vanshajpahwa.sonora.resources.lyrics
import app.vanshajpahwa.sonora.resources.main_lyrics_provider
import app.vanshajpahwa.sonora.resources.set
import app.vanshajpahwa.sonora.resources.sonora_lyrics
import app.vanshajpahwa.sonora.resources.translation_language
import app.vanshajpahwa.sonora.resources.translation_language_message
import app.vanshajpahwa.sonora.resources.unknown
import app.vanshajpahwa.sonora.resources.youtube_subtitle_language
import app.vanshajpahwa.sonora.resources.youtube_subtitle_language_message
import app.vanshajpahwa.sonora.resources.youtube_transcript
import app.vanshajpahwa.sonora.ui.component.SettingItem
import app.vanshajpahwa.sonora.viewModel.SettingAlertState
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun SettingsLyricsSection(
    viewModel: SettingsViewModel,
    sectionBackdrop: PlatformBackdrop?,
) {
    val mainLyricsProvider by viewModel.mainLyricsProvider.collectAsStateWithLifecycle()
    val youtubeSubtitleLanguage by viewModel.youtubeSubtitleLanguage.collectAsStateWithLifecycle()
    val translationLanguage by viewModel.translationLanguage.collectAsStateWithLifecycle()
    val helpBuildLyricsDatabase by viewModel.helpBuildLyricsDatabase.collectAsStateWithLifecycle()
    val contributor by viewModel.contributor.collectAsStateWithLifecycle()

    Column(SettingsSectionModifier(sectionBackdrop)) {
        SettingSectionHeader(stringResource(Res.string.lyrics))
        SettingItem(
            title = stringResource(Res.string.main_lyrics_provider),
            subtitle =
                when (mainLyricsProvider) {
                    DataStoreManager.SONORA -> stringResource(Res.string.sonora_lyrics)
                    DataStoreManager.YOUTUBE -> stringResource(Res.string.youtube_transcript)
                    DataStoreManager.LRCLIB -> stringResource(Res.string.lrclib)
                    DataStoreManager.BETTER_LYRICS -> stringResource(Res.string.better_lyrics)
                    else -> stringResource(Res.string.unknown)
                },
            onClick = {
                viewModel.setAlertData(
                    SettingAlertState(
                        title = runBlocking { getString(Res.string.main_lyrics_provider) },
                        selectOne =
                            SettingAlertState.SelectData(
                                listSelect =
                                    listOf(
                                        (mainLyricsProvider == DataStoreManager.SONORA) to
                                            runBlocking { getString(Res.string.sonora_lyrics) },
                                        (mainLyricsProvider == DataStoreManager.YOUTUBE) to
                                            runBlocking { getString(Res.string.youtube_transcript) },
                                        (mainLyricsProvider == DataStoreManager.LRCLIB) to runBlocking { getString(Res.string.lrclib) },
                                        (mainLyricsProvider == DataStoreManager.BETTER_LYRICS) to
                                            runBlocking { getString(Res.string.better_lyrics) },
                                    ),
                            ),
                        confirm =
                            runBlocking { getString(Res.string.change) } to { state ->
                                viewModel.setLyricsProvider(
                                    when (state.selectOne?.getSelected()) {
                                        runBlocking { getString(Res.string.sonora_lyrics) } -> DataStoreManager.SONORA
                                        runBlocking { getString(Res.string.youtube_transcript) } -> DataStoreManager.YOUTUBE
                                        runBlocking { getString(Res.string.lrclib) } -> DataStoreManager.LRCLIB
                                        runBlocking { getString(Res.string.better_lyrics) } -> DataStoreManager.BETTER_LYRICS
                                        else -> DataStoreManager.SONORA
                                    },
                                )
                            },
                        dismiss = runBlocking { getString(Res.string.cancel) },
                    ),
                )
            },
        )

        SettingItem(
            title = stringResource(Res.string.translation_language),
            subtitle = translationLanguage?.takeIf { it.isNotEmpty() }?.let { languageDisplayName(it) }.orNotSet(),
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
            isEnable = true,
        )
        SettingItem(
            title = stringResource(Res.string.youtube_subtitle_language),
            subtitle = youtubeSubtitleLanguage.takeIf { it.isNotEmpty() }?.let { languageDisplayName(it) }.orNotSet(),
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
        SettingItem(
            title = stringResource(Res.string.help_build_lyrics_database),
            subtitle = stringResource(Res.string.help_build_lyrics_database_description),
            switch = (helpBuildLyricsDatabase to { viewModel.setHelpBuildLyricsDatabase(it) }),
        )
        SettingItem(
            title = stringResource(Res.string.contributor_name),
            subtitle = contributor.first.ifEmpty { stringResource(Res.string.anonymous) },
            isEnable = helpBuildLyricsDatabase,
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
        SettingItem(
            title = stringResource(Res.string.contributor_email),
            subtitle = contributor.second.ifEmpty { stringResource(Res.string.anonymous) },
            isEnable = helpBuildLyricsDatabase,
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
