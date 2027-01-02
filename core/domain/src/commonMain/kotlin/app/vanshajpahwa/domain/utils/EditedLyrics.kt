package app.vanshajpahwa.domain.utils

import app.vanshajpahwa.domain.data.model.metadata.Line
import app.vanshajpahwa.domain.data.model.metadata.Lyrics

private val WORD_TIME = Regex("""<\d{1,2}:\d{2}\.\d{2,3}>""")
private val SPACES = Regex("""\s+""")

/** The words of a line as they are read, without the times word by word lyrics carry. */
fun Line.plainWords(): String = words.replace(WORD_TIME, " ").replace(SPACES, " ").trim()

/** The lyrics as text to edit, one line each. */
fun Lyrics.editableText(): String = lines.orEmpty().joinToString("\n") { it.plainWords() }

/**
 * These lyrics with [text] in place of their words. A line that did not change keeps its time, and
 * word by word lyrics keep that too. A changed line takes the time of the line it stands in for,
 * and added lines share the time up to the next one.
 */
fun Lyrics.withText(text: String): Lyrics {
    val old = lines.orEmpty()
    val new = text.trim().lines().map { it.replace(SPACES, " ").trim() }
    if (old.isEmpty() || syncType !in SYNCED) {
        return copy(lines = new.map { Line(endTimeMs = "0", startTimeMs = "0", words = it) }, syncType = "UNSYNCED")
    }
    val result = mutableListOf<Line>()
    var oldAt = 0
    var newAt = 0

    fun fill(
        oldEnd: Int,
        newEnd: Int,
    ) {
        val replaced = old.subList(oldAt, oldEnd)
        val added = new.subList(newAt, newEnd)
        if (added.isEmpty()) return
        if (added.size == replaced.size) {
            added.forEachIndexed { i, words -> result += replaced[i].copy(words = words, syllables = null) }
            return
        }
        // With nothing replaced, the added lines share the time of the line before them.
        val sharesPrevious = replaced.isEmpty() && result.isNotEmpty()
        val from = (replaced.firstOrNull() ?: result.lastOrNull())?.startTimeMs?.toLongOrNull() ?: 0L
        val lastEnd = (replaced.lastOrNull() ?: result.lastOrNull())?.endTimeMs?.toLongOrNull() ?: 0L
        val until = (old.getOrNull(oldEnd)?.startTimeMs?.toLongOrNull() ?: lastEnd).coerceAtLeast(from)
        val parts = added.size + if (sharesPrevious) 1 else 0
        val step = if (until > from) (until - from) / parts else 0L
        if (sharesPrevious) result[result.lastIndex] = result.last().copy(endTimeMs = (from + step).toString())
        added.forEachIndexed { i, words ->
            val place = i + if (sharesPrevious) 1 else 0
            result +=
                Line(
                    startTimeMs = (from + step * place).toString(),
                    endTimeMs = (from + step * (place + 1)).toString(),
                    words = words,
                )
        }
    }

    sameLines(old.map { it.plainWords() }, new).forEach { (oldKept, newKept) ->
        fill(oldKept, newKept)
        result += old[oldKept]
        oldAt = oldKept + 1
        newAt = newKept + 1
    }
    fill(old.size, new.size)
    return copy(lines = result)
}

private val SYNCED = setOf("LINE_SYNCED", "RICH_SYNCED")

/** The longest run of lines both lists share in the same order, as pairs of their places. */
private fun sameLines(
    a: List<String>,
    b: List<String>,
): List<Pair<Int, Int>> {
    val length = Array(a.size + 1) { IntArray(b.size + 1) }
    for (i in a.indices.reversed()) {
        for (j in b.indices.reversed()) {
            length[i][j] = if (a[i] == b[j]) length[i + 1][j + 1] + 1 else maxOf(length[i + 1][j], length[i][j + 1])
        }
    }
    val pairs = mutableListOf<Pair<Int, Int>>()
    var i = 0
    var j = 0
    while (i < a.size && j < b.size) {
        when {
            a[i] == b[j] -> pairs += i++ to j++
            length[i + 1][j] >= length[i][j + 1] -> i++
            else -> j++
        }
    }
    return pairs
}
