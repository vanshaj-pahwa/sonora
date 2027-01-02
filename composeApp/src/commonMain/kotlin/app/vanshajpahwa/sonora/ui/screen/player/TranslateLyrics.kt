package app.vanshajpahwa.sonora.ui.screen.player

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.domain.utils.LyricsLanguage
import app.vanshajpahwa.domain.utils.lyricsLanguageOf
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.language_english
import app.vanshajpahwa.sonora.resources.language_english_letters
import app.vanshajpahwa.sonora.resources.language_english_letters_description
import app.vanshajpahwa.sonora.resources.language_hindi
import app.vanshajpahwa.sonora.resources.language_hinglish
import app.vanshajpahwa.sonora.resources.language_hinglish_description
import app.vanshajpahwa.sonora.resources.language_punjabi
import app.vanshajpahwa.sonora.resources.translate_already
import app.vanshajpahwa.sonora.resources.translate_failed
import app.vanshajpahwa.sonora.resources.translate_lyrics
import app.vanshajpahwa.sonora.resources.translate_needs_key
import app.vanshajpahwa.sonora.resources.translate_off
import app.vanshajpahwa.sonora.resources.translate_working
import app.vanshajpahwa.sonora.ui.component.PickerOption
import app.vanshajpahwa.sonora.ui.component.PickerSheet
import app.vanshajpahwa.sonora.ui.component.TextLink
import app.vanshajpahwa.sonora.ui.theme.SonoraColors
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.TranslationStatus
import org.jetbrains.compose.resources.stringResource

/**
 * Picks the language lyrics are translated into. The language the song is already in is left out,
 * unless it is the one chosen: then it stays and says why nothing changed.
 */
@Composable
internal fun TranslateLyricsSheet(
    lines: List<String>,
    selected: String?,
    onSelect: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    val songLanguage = remember(lines) { lyricsLanguageOf(lines) }
    val off = PickerOption<String?>(null, stringResource(Res.string.translate_off))
    val languages =
        LyricsLanguage.entries
            .filter { language ->
                when {
                    language.code == selected -> true
                    language == LyricsLanguage.ENGLISH_LETTERS -> LyricsLanguage.changesLettersOnly(songLanguage, language.code)
                    // For a Hindi song this and English letters are the same thing.
                    language == LyricsLanguage.HINGLISH -> songLanguage != LyricsLanguage.HINDI && songLanguage != language
                    else -> language != songLanguage
                }
            }
            .map { language ->
                PickerOption<String?>(
                    value = language.code,
                    label =
                        stringResource(
                            when (language) {
                                LyricsLanguage.HINDI -> Res.string.language_hindi
                                LyricsLanguage.PUNJABI -> Res.string.language_punjabi
                                LyricsLanguage.ENGLISH -> Res.string.language_english
                                LyricsLanguage.HINGLISH -> Res.string.language_hinglish
                                LyricsLanguage.ENGLISH_LETTERS -> Res.string.language_english_letters
                            },
                        ),
                    description =
                        when {
                            language == songLanguage -> stringResource(Res.string.translate_already)
                            language == LyricsLanguage.ENGLISH_LETTERS -> stringResource(Res.string.language_english_letters_description)
                            language == LyricsLanguage.HINGLISH -> stringResource(Res.string.language_hinglish_description)
                            else -> null
                        },
                )
            }
    PickerSheet(
        title = stringResource(Res.string.translate_lyrics),
        options = listOf(off) + languages,
        selected = selected,
        onSelect = onSelect,
        onDismiss = onDismiss,
    )
}

/** One line under the lyrics title while a translation is on its way, or when it did not come. */
@Composable
internal fun TranslationStatusLine(
    status: TranslationStatus,
    onAddKey: () -> Unit,
) {
    val modifier = Modifier.padding(top = 8.dp).semantics { liveRegion = LiveRegionMode.Polite }
    when (status) {
        TranslationStatus.Idle -> Unit

        TranslationStatus.NeedsKey ->
            TextLink(
                text = stringResource(Res.string.translate_needs_key),
                onClick = onAddKey,
                modifier = modifier,
                color = SonoraColors.OnArtwork,
                contentPadding = PaddingValues(0.dp),
            )

        TranslationStatus.Working, TranslationStatus.Failed ->
            Text(
                text =
                    stringResource(
                        if (status == TranslationStatus.Working) Res.string.translate_working else Res.string.translate_failed,
                    ),
                style = typo().bodySmall,
                color = SonoraColors.OnArtwork,
                modifier = modifier,
            )
    }
}
