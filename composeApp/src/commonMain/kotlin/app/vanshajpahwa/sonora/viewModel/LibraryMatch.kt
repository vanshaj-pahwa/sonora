package app.vanshajpahwa.sonora.viewModel

import java.text.Normalizer
import java.util.Locale

private const val DEVANAGARI_NUKTA = '\u093C'
private const val GURMUKHI_NUKTA = '\u0A3C'
private const val DEVANAGARI_VIRAMA = '\u094D'
private const val GURMUKHI_VIRAMA = '\u0A4D'

/** Letters that carry their stroke or ring inside, so taking accents off leaves them as they are. */
private val PLAIN_LETTERS = mapOf('ø' to "o", 'ł' to "l", 'đ' to "d", 'ı' to "i", 'ß' to "ss", 'æ' to "ae", 'œ' to "oe")

private fun Char.isMark(): Boolean = category == CharCategory.NON_SPACING_MARK || category == CharCategory.COMBINING_SPACING_MARK

/** Accents on Latin letters go. The vowel signs of Hindi and Punjabi are letters of the word and stay. */
private fun Char.isDropped(): Boolean =
    this in '\u0300'..'\u036F' || this == DEVANAGARI_NUKTA || this == GURMUKHI_NUKTA ||
        this == '\'' || this == '\u2019' || category == CharCategory.FORMAT

/** [original] made ready to compare, with the place in it that each letter came from. */
class FoldedText(
    val original: String,
) {
    val text: String
    private val origin: IntArray

    init {
        val out = StringBuilder(original.length)
        val from = ArrayList<Int>(original.length)
        var index = 0
        while (index < original.length) {
            val pair = original[index].isHighSurrogate() && index + 1 < original.length
            val end = index + if (pair) 2 else 1
            val plain = Normalizer.normalize(original.substring(index, end), Normalizer.Form.NFD).lowercase(Locale.ROOT)
            plain.forEach { char ->
                if (char.isDropped()) return@forEach
                val written =
                    PLAIN_LETTERS[char]
                        ?: if (char.isLetterOrDigit() || char.isMark() || char.isSurrogate()) char.toString() else " "
                written.forEach {
                    out.append(it)
                    from.add(index)
                }
            }
            index = end
        }
        text = out.toString()
        origin = from.toIntArray()
    }

    /** Where [word] is, at the start of a word if it can be, or -1. */
    fun find(word: String): Int {
        val first = text.indexOf(word)
        var at = first
        while (at > 0 && text[at - 1] != ' ') at = text.indexOf(word, at + 1)
        return if (at >= 0) at else first
    }

    /**
     * The part of [original] behind [length] letters from [at]. It grows to whole written letters: a
     * vowel sign cut off from its consonant is drawn wrong.
     */
    fun originalRange(
        at: Int,
        length: Int,
    ): IntRange {
        var start = origin[at]
        while (start > 0 && original[start].isMark()) start--
        var end = origin[at + length - 1] + 1
        while (end < original.length) {
            val joined = original[end - 1] == DEVANAGARI_VIRAMA || original[end - 1] == GURMUKHI_VIRAMA
            if (original[end].isMark() || original[end].isLowSurrogate() || (joined && original[end].isLetter())) end++ else break
        }
        return start until end
    }
}

/** What was typed, as the words that all have to be found. */
class LibraryQuery(
    typed: String,
) {
    val words: List<String> = FoldedText(typed).text.split(' ').filter { it.isNotEmpty() }
    val isEmpty: Boolean get() = words.isEmpty()
}

/** A name that was found. [marks] are the parts of the name to stress, the best [rank] is the lowest. */
data class NameMatch(
    val rank: Int,
    val marks: List<IntRange>,
)

/** Null when a word is neither in [name] nor in [below], the line under it. */
fun LibraryQuery.match(
    name: FoldedText,
    below: FoldedText? = null,
): NameMatch? {
    if (isEmpty) return null
    var rank = 0
    val marks = mutableListOf<IntRange>()
    words.forEach { word ->
        val at = name.find(word)
        rank =
            maxOf(
                rank,
                when {
                    at == 0 -> 0
                    at > 0 && name.text[at - 1] == ' ' -> 1
                    at > 0 -> 2
                    below != null && word in below.text -> 3
                    else -> return null
                },
            )
        if (at >= 0) marks += name.originalRange(at, word.length)
    }
    return NameMatch(rank, marks)
}
