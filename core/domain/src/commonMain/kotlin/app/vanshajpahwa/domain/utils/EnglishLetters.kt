package app.vanshajpahwa.domain.utils

/**
 * [line] with its Hindi and Punjabi words written in English letters the way people type them in a
 * chat: "मेरा दिल" becomes "Mera dil". Everything else in the line stays as it is.
 *
 * Neither script writes down which consonants have lost their "a", so that is worked out from the
 * shape of the word. It is right for most words and close for the rest.
 */
fun inEnglishLetters(line: String): String {
    val plain = joinDots(fromGurmukhi(line))
    val result = INDIC_WORD.replace(plain) { WHOLE_WORDS[it.value] ?: wordInEnglishLetters(it.value) }
    return if (result == line) line else result.replaceFirstChar { it.uppercase() }
}

/** One spoken step of a word: the consonants it starts with, then its vowel. */
private class Step(
    val consonants: List<Char>,
    var vowel: Char?,
    var nasal: Boolean = false,
)

private const val SHORT_A = 'अ'
private const val LONG_A = 'आ'
private const val JOINER = '\u094D'
private const val DOT = '\u093C'
private const val ADDAK = '\u0A71'
private const val TIPPI = '\u0A70'

private val INDIC_WORD = Regex("[\u0900-\u0963\u0971-\u097F]+")

// Two very common pairs of words the rules spell in a way nobody types.
private val WHOLE_WORDS =
    mapOf("माँ" to "maa", "मां" to "maa", "तूं" to "tu", "नूं" to "nu", "ॐ" to "om")

private val CONSONANTS =
    mapOf(
        'क' to "k", 'ख' to "kh", 'ग' to "g", 'घ' to "gh", 'ङ' to "n",
        'च' to "ch", 'छ' to "chh", 'ज' to "j", 'झ' to "jh", 'ञ' to "n",
        'ट' to "t", 'ठ' to "th", 'ड' to "d", 'ढ' to "dh", 'ण' to "n",
        'त' to "t", 'थ' to "th", 'द' to "d", 'ध' to "dh", 'न' to "n",
        'प' to "p", 'फ' to "ph", 'ब' to "b", 'भ' to "bh", 'म' to "m",
        'य' to "y", 'र' to "r", 'ल' to "l", 'ळ' to "l", 'श' to "sh", 'ष' to "sh", 'स' to "s", 'ह' to "h",
        '\u0958' to "q", '\u0959' to "kh", '\u095A' to "gh", '\u095B' to "z",
        '\u095C' to "d", '\u095D' to "dh", '\u095E' to "f",
        'व' to "v",
    )

private val WITH_DOT =
    mapOf(
        'क' to '\u0958', 'ख' to '\u0959', 'ग' to '\u095A', 'ज' to '\u095B', 'ड' to '\u095C', 'ढ' to '\u095D',
        'फ' to '\u095E', 'स' to 'श',
    )

// The sign a vowel takes after a consonant, to the vowel standing alone.
private val VOWEL_SIGNS =
    mapOf(
        '\u093E' to LONG_A, '\u093F' to 'इ', '\u0940' to 'ई', '\u0941' to 'उ', '\u0942' to 'ऊ', '\u0943' to 'ऋ',
        '\u0945' to 'ए', '\u0947' to 'ए', '\u0948' to 'ऐ', '\u0949' to 'ओ', '\u094B' to 'ओ', '\u094C' to 'औ',
    )
private val VOWELS = VOWEL_SIGNS.values.toSet() + SHORT_A + 'ऑ' + 'ऍ'

private val PLAIN_OF = mapOf('ख' to 'क', 'घ' to 'ग', 'छ' to 'च', 'झ' to 'ज', 'ठ' to 'ट', 'ढ' to 'ड', 'थ' to 'त', 'ध' to 'द', 'फ' to 'प', 'भ' to 'ब')
private val LIP_SOUNDS = setOf('प', 'फ', 'ब', 'भ', 'म')

/** The two scripts are laid out alike, so a Gurmukhi letter has its Devanagari twin a fixed step away. */
private fun fromGurmukhi(text: String): String {
    if (text.none { it in '\u0A00'..'\u0A7F' }) return text
    val out = StringBuilder()
    var doubleNext = false
    text.forEach { char ->
        when {
            char == ADDAK -> doubleNext = true
            char == TIPPI -> out.append('\u0902')
            char in '\u0A01'..'\u0A6F' -> {
                val twin = char - 0x100
                if (doubleNext && twin in CONSONANTS) out.append(PLAIN_OF[twin] ?: twin).append(JOINER)
                doubleNext = false
                out.append(twin)
            }
            else -> out.append(char)
        }
    }
    return out.toString()
}

private fun joinDots(text: String): String {
    val out = StringBuilder()
    text.forEach { char ->
        when {
            char == '\u200C' || char == '\u200D' -> Unit
            char == DOT -> {
                val dotted = out.lastOrNull()?.let { WITH_DOT[it] }
                if (dotted != null) out[out.lastIndex] = dotted
            }
            char in '\u0966'..'\u096F' -> out.append('0' + (char - '\u0966'))
            char == '\u0964' || char == '\u0965' -> out.append('.')
            else -> out.append(char)
        }
    }
    return out.toString()
}

private fun wordInEnglishLetters(word: String): String {
    val steps = stepsOf(word)
    dropSilentA(steps)
    val lastSpoken = steps.indexOfLast { it.vowel != null }
    val firstSpoken = steps.indexOfFirst { it.vowel != null }
    val out = StringBuilder()
    steps.forEachIndexed { i, step ->
        val before = steps.getOrNull(i - 1)?.vowel
        val after = steps.getOrNull(i + 1)?.takeIf { it.consonants.isEmpty() }?.vowel
        step.consonants.forEachIndexed { at, consonant ->
            out.append(consonantIn(step, at, consonant))
        }
        val vowel = step.vowel ?: return@forEachIndexed
        if (step.consonants.isEmpty()) {
            when {
                vowel == 'ए' && before != null && before != 'उ' && before != 'ऊ' -> out.append('y')
                vowel == 'ई' && before == SHORT_A -> out.append('y')
            }
        }
        out.append(
            vowelIn(
                vowel = vowel,
                endsWord = i == steps.lastIndex,
                onlyVowel = firstSpoken == lastSpoken,
                stressed = i == firstSpoken || i == lastSpoken,
                startsWord = i == 0 && step.consonants.isEmpty(),
                nasal = step.nasal,
                after = after,
            ),
        )
        if (step.nasal) {
            out.append(if (steps.getOrNull(i + 1)?.consonants?.firstOrNull() in LIP_SOUNDS) 'm' else 'n')
        }
    }
    return out
        .toString()
        .replace("chchh", "cch")
        .replace("chch", "cch")
        .withoutDoubleEnd()
}

/** "sacch" is typed "sach", and "gall" is typed "gal". */
private fun String.withoutDoubleEnd(): String {
    val end = DOUBLED_ENDS.firstOrNull { endsWith(it) } ?: return this
    return dropLast(end.length) + end.drop(1)
}

private val DOUBLED_ENDS = listOf("cch", "kkh", "tth", "ddh") + "bdgjklnpst".map { "$it$it" }

private fun consonantIn(
    step: Step,
    at: Int,
    consonant: Char,
): String {
    val next = step.consonants.getOrNull(at + 1)
    return when {
        // The pair is one letter of its own, said "gy".
        consonant == 'ज' && next == 'ञ' -> "g"
        consonant == 'ञ' && at > 0 && step.consonants[at - 1] == 'ज' -> "y"
        consonant == 'व' && next == null && step.vowel in setOf(SHORT_A, LONG_A, 'ओ') -> "w"
        else -> CONSONANTS.getValue(consonant)
    }
}

private fun vowelIn(
    vowel: Char,
    endsWord: Boolean,
    onlyVowel: Boolean,
    stressed: Boolean,
    startsWord: Boolean,
    nasal: Boolean,
    after: Char?,
): String =
    when (vowel) {
        SHORT_A -> "a"
        LONG_A, 'ऑ' ->
            when {
                vowel == 'ऑ' -> "o"
                startsWord -> "aa"
                after == 'ई' -> "a"
                endsWord && !nasal -> "a"
                stressed && (onlyVowel || !(endsWord && nasal)) -> "aa"
                else -> "a"
            }
        'इ' -> "i"
        'ई' -> if (endsWord || after != null) "i" else "ee"
        'उ' -> "u"
        'ऊ' -> if ((endsWord && !nasal) || after != null) "u" else "oo"
        'ऋ' -> "ri"
        'ए', 'ऍ' -> if (endsWord && nasal) "ei" else "e"
        'ऐ' -> "ai"
        'ओ' -> "o"
        else -> "au"
    }

private fun stepsOf(word: String): List<Step> {
    val steps = mutableListOf<Step>()
    val waiting = mutableListOf<Char>()
    // True after the joiner, when the next consonant belongs to the same step.
    var joined = false

    fun close(vowel: Char?) {
        if (waiting.isNotEmpty() || vowel != null) steps += Step(waiting.toList(), vowel)
        waiting.clear()
        joined = false
    }
    word.forEach { char ->
        when {
            char in CONSONANTS -> {
                if (waiting.isNotEmpty() && !joined) close(SHORT_A)
                waiting += char
                joined = false
            }
            char == JOINER -> joined = true
            char in VOWEL_SIGNS -> close(VOWEL_SIGNS.getValue(char))
            char in VOWELS -> {
                if (waiting.isNotEmpty()) close(SHORT_A)
                close(char)
            }
            char == '\u0901' || char == '\u0902' -> {
                if (waiting.isNotEmpty()) close(SHORT_A)
                steps.lastOrNull()?.nasal = true
            }
        }
    }
    if (waiting.isNotEmpty()) close(if (joined) null else SHORT_A)
    return steps
}

/** Takes out the "a" that is written but not said: at the end of a word, and between two said vowels. */
private fun dropSilentA(steps: List<Step>) {
    if (steps.size > 1 && steps.last().vowel == SHORT_A && steps.last().consonants.isNotEmpty() && !steps.last().nasal) {
        steps.last().vowel = null
    }
    for (i in steps.lastIndex - 1 downTo 1) {
        val step = steps[i]
        val next = steps[i + 1]
        val between =
            step.vowel == SHORT_A && !step.nasal && step.consonants.size == 1 &&
                steps[i - 1].vowel != null && !steps[i - 1].nasal &&
                next.vowel != null && next.consonants.size == 1
        if (between) step.vowel = null
    }
}
