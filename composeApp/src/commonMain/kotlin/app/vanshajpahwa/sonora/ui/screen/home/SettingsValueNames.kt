package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.runtime.Composable
import app.vanshajpahwa.domain.utils.LyricsLanguage
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.settings_value_not_set
import org.jetbrains.compose.resources.stringResource
import java.util.Locale

/**
 * The name of the country a stored region code stands for, in the language the app is shown in.
 * Settings keep the code; this is only for display. A code the platform has no name for is shown
 * as it is.
 */
internal fun countryDisplayName(code: String): String {
    val name = runCatching { Locale.Builder().setRegion(code).build().displayCountry }.getOrNull()
    return name?.takeIf { it.isNotBlank() } ?: code
}

/** The name of the language a stored language code stands for, with the same fallback. */
internal fun languageDisplayName(code: String): String {
    // The platform calls this one plain Hindi.
    if (code == LyricsLanguage.HINGLISH.code) return "Hinglish"
    if (code == LyricsLanguage.ENGLISH_LETTERS.code) return "English letters"
    val name = runCatching { Locale.forLanguageTag(code).displayLanguage }.getOrNull()
    return name?.takeIf { it.isNotBlank() } ?: code
}

/** A value as a settings row shows it: the value itself, or "Not added" when there is none. */
@Composable
internal fun String?.orNotSet(): String = this?.takeIf { it.isNotEmpty() } ?: stringResource(Res.string.settings_value_not_set)
