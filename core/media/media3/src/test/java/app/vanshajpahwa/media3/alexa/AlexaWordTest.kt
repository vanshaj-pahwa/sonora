package app.vanshajpahwa.media3.alexa

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AlexaWordTest {
    private val hash = AlexaWord.hashOf("some word")

    @Test
    fun `only the right word shows the mode`() {
        assertTrue(AlexaWord.isRight("some word", hash))
        assertTrue(AlexaWord.isRight(" Some Word ", hash))
        for (wrong in listOf("", "some", "some words", hash)) assertFalse(AlexaWord.isRight(wrong, hash))
    }

    @Test
    fun `a build without a word never shows it`() {
        for (word in listOf("", " ", "some word")) assertFalse(AlexaWord.isRight(word, ""))
    }
}
