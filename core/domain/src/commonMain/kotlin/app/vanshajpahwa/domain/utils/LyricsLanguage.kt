package app.vanshajpahwa.domain.utils

/** The languages lyrics can be translated into from the player. */
enum class LyricsLanguage(
    val code: String,
) {
    HINDI("hi"),
    PUNJABI("pa"),
    ENGLISH("en"),

    /** Hindi written in English letters. */
    HINGLISH("hi-Latn"),

    /** The same words in English letters. Made on the phone, so it needs no key. */
    ENGLISH_LETTERS("Latn"),
    ;

    companion object {
        /** True when [chosen] only changes the letters of a song in [song], and not its words. */
        fun changesLettersOnly(
            song: LyricsLanguage?,
            chosen: String,
        ): Boolean =
            when (song) {
                HINDI -> chosen == ENGLISH_LETTERS.code || chosen == HINGLISH.code
                PUNJABI -> chosen == ENGLISH_LETTERS.code
                else -> false
            }
    }
}

/**
 * The language [lines] are already in, or null when it is none of [LyricsLanguage] or not clear.
 *
 * The letters settle Hindi and Punjabi. English and Hinglish share an alphabet, so common words
 * decide between them. Punjabi in English letters gives null: it is not Hinglish, and its readers
 * may still want the Punjabi script.
 */
fun lyricsLanguageOf(lines: List<String>): LyricsLanguage? {
    var devanagari = 0
    var gurmukhi = 0
    var latin = 0
    var letters = 0
    lines.forEach { line ->
        line.forEach { char ->
            when {
                char in '\u0900'..'\u097F' -> devanagari++
                char in '\u0A00'..'\u0A7F' -> gurmukhi++
                char in 'a'..'z' || char in 'A'..'Z' -> latin++
                char.isLetter() -> letters++
            }
        }
    }
    letters += devanagari + gurmukhi + latin
    return when {
        letters == 0 -> null
        devanagari * 2 > letters -> LyricsLanguage.HINDI
        gurmukhi * 2 > letters -> LyricsLanguage.PUNJABI
        latin * 2 > letters -> latinLanguageOf(lines)
        else -> null
    }
}

private fun latinLanguageOf(lines: List<String>): LyricsLanguage? {
    val words = lines.flatMap { it.lowercase().split(NOT_A_WORD) }.filter { it.isNotEmpty() }
    if (words.isEmpty()) return null
    val english = words.count { it in ENGLISH_WORDS }
    val hindi = words.count { it in HINDI_WORDS }
    val punjabi = words.count { it in PUNJABI_WORDS }
    return when {
        hindi * 20 >= words.size && hindi > english && hindi > punjabi -> LyricsLanguage.HINGLISH
        english * 10 >= words.size && english > hindi + punjabi -> LyricsLanguage.ENGLISH
        else -> null
    }
}

private val NOT_A_WORD = Regex("[^a-z']+")

// Only words that do not mean something in another of the languages. "main", "to", "do", "is" and
// "me" are both English and Hindi, so they are left out.
private val ENGLISH_WORDS =
    setOf(
        "the", "and", "you", "your", "my", "i", "i'm", "it", "it's", "of", "that", "for", "on", "with", "we", "don't",
        "this", "what", "when", "never", "just", "know", "can", "can't", "want", "love", "all", "like", "but", "she", "he",
    )
private val HINDI_WORDS =
    setOf(
        "hai", "hain", "hoon", "nahi", "nahin", "mujhe", "tujhe", "kya", "mein", "yeh", "woh", "toh", "aur", "tum", "raha",
        "rahi", "rahe", "bhi", "pyaar", "pyar", "kyun", "tumhe", "hum", "koi", "jaise",
    )
private val PUNJABI_WORDS =
    setOf(
        "nu", "mainu", "tenu", "tainu", "sanu", "kudi", "munda", "vich", "naal", "ve", "hoya", "kithe", "jatt", "sadi",
        "ohdi", "ohda", "kudiye", "sohniye", "aapan", "assi", "tusi", "menu",
    )
