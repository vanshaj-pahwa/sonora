package app.vanshajpahwa.domain.utils

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LyricsLanguageTest {
    @Test
    fun hindiLettersAreHindi() {
        assertEquals(LyricsLanguage.HINDI, lyricsLanguageOf(listOf("आज सूरज निकला है", "मेरे साथ चलो")))
    }

    @Test
    fun punjabiLettersArePunjabi() {
        assertEquals(LyricsLanguage.PUNJABI, lyricsLanguageOf(listOf("ਅੱਜ ਸੂਰਜ ਨਿਕਲਿਆ ਹੈ")))
    }

    @Test
    fun englishIsEnglish() {
        assertEquals(LyricsLanguage.ENGLISH, lyricsLanguageOf(listOf("The sun is up and you are here", "I want to walk with you")))
    }

    @Test
    fun hindiInEnglishLettersIsHinglish() {
        assertEquals(LyricsLanguage.HINGLISH, lyricsLanguageOf(listOf("Aaj suraj nikla hai", "Mujhe tum yaad aaye toh kya")))
    }

    @Test
    fun aFewEnglishWordsDoNotChangeAHindiSong() {
        assertEquals(LyricsLanguage.HINDI, lyricsLanguageOf(listOf("आज सूरज निकला है मेरे साथ", "Oh baby", "चलो घर चलते हैं")))
    }

    @Test
    fun punjabiInEnglishLettersIsLeftOpen() {
        assertNull(lyricsLanguageOf(listOf("Mainu ghar jaana naal tere", "Tenu vekh ke dil khush hoya")))
    }

    @Test
    fun wordTimesAreNotRead() {
        assertEquals(LyricsLanguage.HINDI, lyricsLanguageOf(listOf("<00:01.20> आज <00:01.90> सूरज")))
    }

    @Test
    fun otherLanguagesAndEmptyLyricsAreUnknown() {
        assertNull(lyricsLanguageOf(listOf("Hoy sale el sol", "Ven a caminar conmigo")))
        assertNull(lyricsLanguageOf(listOf("今日は太陽が出ている")))
        assertNull(lyricsLanguageOf(listOf("♫", "")))
        assertNull(lyricsLanguageOf(emptyList()))
    }
}
