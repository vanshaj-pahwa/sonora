package app.vanshajpahwa.domain.utils

import kotlin.test.Test
import kotlin.test.assertEquals

class EnglishLettersTest {
    private fun check(vararg words: Pair<String, String>) =
        words.forEach { (from, to) -> assertEquals(to, inEnglishLetters(from).lowercase(), from) }

    @Test
    fun everydayHindiWords() =
        check(
            "मेरा" to "mera", "दिल" to "dil", "क्या" to "kya", "है" to "hai", "और" to "aur", "नहीं" to "nahin", "में" to "mein",
            "मैं" to "main", "हूँ" to "hoon", "तुम्हारा" to "tumhara", "प्यार" to "pyaar", "रात" to "raat", "आज" to "aaj", "यादें" to "yaadein",
            "कहाँ" to "kahan", "हाँ" to "haan", "माँ" to "maa", "तू" to "tu", "दूर" to "door", "वो" to "wo", "भाई" to "bhai", "गई" to "gayi",
            "लिए" to "liye", "हुए" to "hue", "जाओ" to "jaao", "कोई" to "koi", "अच्छा" to "accha",
        )

    @Test
    fun theSilentAIsLeftOut() =
        check(
            "करना" to "karna", "धड़कन" to "dhadkan", "समझना" to "samajhna", "लड़का" to "ladka", "सपना" to "sapna", "जिसकी" to "jiski",
            "ज़िंदगी" to "zindagi", "मोहब्बत" to "mohabbat", "नज़र" to "nazar", "दोस्त" to "dost", "महसूस" to "mahsoos",
        )

    @Test
    fun aDotTypedSeparatelyReadsTheSame() {
        assertEquals("zara", inEnglishLetters("\u091C\u093C\u0930\u093E").lowercase())
        assertEquals("zara", inEnglishLetters("\u095B\u0930\u093E").lowercase())
    }

    @Test
    fun everydayPunjabiWords() =
        check(
            "ਮੈਂ" to "main", "ਨਾਲ" to "naal", "ਵਿੱਚ" to "vich", "ਮੁੰਡਾ" to "munda", "ਕੁੜੀ" to "kudi", "ਸੱਚ" to "sach", "ਪੱਕਾ" to "pakka",
            "ਸੋਹਣੀ" to "sohni", "ਕਰਦਾ" to "karda", "ਤੂੰ" to "tu", "ਗੱਲ" to "gal", "ਹਾਂ" to "haan", "ਜ਼ਿੰਦਗੀ" to "zindagi",
        )

    @Test
    fun theRestOfTheLineStays() {
        assertEquals("Baby, tu kahan hai? (x2)", inEnglishLetters("Baby, तू कहाँ है? (x2)"))
        assertEquals("Hello there", inEnglishLetters("Hello there"))
        assertEquals("only english", inEnglishLetters("only english"))
        assertEquals("", inEnglishLetters(""))
    }
}
