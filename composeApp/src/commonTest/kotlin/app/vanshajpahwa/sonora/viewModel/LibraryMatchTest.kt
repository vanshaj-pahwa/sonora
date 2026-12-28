package app.vanshajpahwa.sonora.viewModel

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LibraryMatchTest {
    private fun match(
        typed: String,
        name: String,
        below: String? = null,
    ) = LibraryQuery(typed).match(FoldedText(name), below?.let(::FoldedText))

    private fun marked(
        typed: String,
        name: String,
    ) = match(typed, name)?.marks?.map { name.substring(it) }

    @Test
    fun capitalsAndAccentsMakeNoDifference() {
        assertEquals(listOf("Beyoncé"), marked("beyonce", "Beyoncé"))
        assertEquals(listOf("Señorita"), marked("SENORITA", "Señorita"))
        assertEquals(listOf("Cafe\u0301"), marked("café", "Cafe\u0301"))
        assertNotNull(match("motley", "Mötley Crüe"))
        assertNotNull(match("dont", "Don't Start Now"))
    }

    @Test
    fun hindiIsFoundWithItsVowelSigns() {
        assertEquals(listOf("तुम"), marked("तुम", "तुम ही हो"))
        assertNull(match("तम", "तुम ही हो"))
        assertNotNull(match("जिंदगी", "ज़िंदगी"))
    }

    @Test
    fun punjabiIsFound() {
        assertEquals(listOf("ਪੰਜਾਬ"), marked("ਪੰਜਾਬ", "ਮੇਰਾ ਪੰਜਾਬ"))
        assertNotNull(match("ਪੰਜ", "ਪੰਜਾਬੀ"))
    }

    @Test
    fun aMarkNeverCutsAWrittenLetter() {
        assertEquals(listOf("तु"), marked("त", "तुम"))
        assertEquals(listOf("ਜਾ"), marked("ਜ", "ਜਾਨ"))
    }

    @Test
    fun theStartOfAWordComesBeforeItsMiddle() {
        assertEquals(listOf(4..6), match("pun", "Gym Punjabi")?.marks)
        val ranks = listOf("Punjabi hits", "Gym Punjabi", "Spun", "Vibe").map { match("pun", it, "Punjabi MC")?.rank }
        assertEquals(listOf<Int?>(0, 1, 2, 3), ranks)
    }

    @Test
    fun everyWordHasToBeFound() {
        assertNotNull(match("rito dil", "Dilruba Dilnasheen", "Rito Riba"))
        assertNull(match("rito xyz", "Dilruba Dilnasheen", "Rito Riba"))
    }

    @Test
    fun signsAloneFindNothing() {
        assertTrue(LibraryQuery(" .. ").isEmpty)
        assertNull(match("!", "Song!"))
    }
}
