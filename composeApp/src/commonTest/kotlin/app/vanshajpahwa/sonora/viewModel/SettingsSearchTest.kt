package app.vanshajpahwa.sonora.viewModel

import app.vanshajpahwa.sonora.ui.component.settingMatchesQuery
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SettingsSearchTest {
    private fun matches(
        query: String,
        title: String,
        subtitle: String = "",
    ) = settingMatchesQuery(query, title, subtitle)

    @Test
    fun lettersFromSeveralWordsDoNotCount() {
        assertFalse(matches("alexa", "Scroll long titles", "Move a title that does not fit from left to right and back again"))
        assertFalse(matches("qqzz", "Equalizer", "Use the equalizer of your phone"))
        assertFalse(matches("trek", "Theme", "Follow the system, or keep it dark"))
    }

    @Test
    fun wordsAndPartsOfWordsAreFound() {
        assertTrue(matches("equal", "Equalizer"))
        assertTrue(matches("scroll titles", "Scroll long titles"))
        assertTrue(matches("SCROLL", "Scroll long titles"))
        assertTrue(matches("", "Anything"))
    }

    @Test
    fun missingLettersAndOtherWordsAreFound() {
        assertTrue(matches("eqlzer", "Equalizer"))
        assertTrue(matches("trnslu", "Translucent bars"))
        assertTrue(matches("offline", "Downloaded music only"))
        assertFalse(matches("offline theme", "Downloaded music only"))
    }
}
