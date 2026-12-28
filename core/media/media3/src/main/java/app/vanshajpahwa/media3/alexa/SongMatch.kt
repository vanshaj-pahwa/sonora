package app.vanshajpahwa.media3.alexa

import app.vanshajpahwa.domain.data.model.browse.album.Track
import java.text.Normalizer

/**
 * Tells whether a song on the phone is the one that was asked for. Strict on purpose: a miss only
 * costs a search, while a wrong hit plays the wrong song.
 */
internal object SongMatch {
    data class Song(
        val id: String,
        val title: String,
        val artists: List<String>,
        val album: String? = null,
        val track: Track? = null,
    )

    /** The list or album whose name comes closest to the words, or null when none is close. */
    fun <T> closest(
        query: String,
        things: List<T>,
        name: (T) -> String,
    ): T? {
        val heard = words(query).joinToString("")
        if (heard.isEmpty()) return null
        val (thing, slips) = things.map { it to distance(heard, words(name(it)).joinToString("")) }.minByOrNull { it.second } ?: return null
        return thing.takeIf { slips * 4 <= heard.length }
    }

    /** The results that have every asked word in their name or their artists, in the given order. */
    fun named(
        query: String,
        results: List<Song>,
    ): List<Song> {
        val asked = words(query)
        return results.filter { result ->
            val names = words(result.title) + result.artists.flatMap(::words)
            asked.isNotEmpty() && asked.all { word -> names.any { alike(word, it) } }
        }
    }

    fun find(
        query: String,
        songs: List<Song>,
    ): Song? {
        val asked = words(query)
        if (asked.isEmpty()) return null
        return songs.filter { isAsked(asked, it) }.maxByOrNull { song -> exactArtistWords(asked, song) }
    }

    /**
     * The search result to play: [top] if it has this name, else the first one that has, else the
     * first one that has anything to do with the words. A search always finds something, so null
     * means no such song.
     */
    fun choose(
        query: String,
        results: List<Song>,
        top: Song? = null,
    ): Song? {
        if (top != null && find(query, listOf(top)) != null) {
            // The top result can be the video, which may talk or pause. The song itself is better.
            val singers = top.artists.flatMap(::words)
            return results.firstOrNull { song ->
                find(query, listOf(song)) != null && song.artists.flatMap(::words).any { it in singers }
            } ?: top
        }
        val first = results.firstOrNull() ?: return null
        val asked = words(query)
        val long = asked.filter { it.length >= 3 }.ifEmpty { return find(query, results) ?: first }
        val heard = asked.joinToString("")
        // Names in two different scripts cannot be compared.
        if (isLatin(first.title) != isLatin(heard)) return first
        return find(query, results) ?: results.firstOrNull { song ->
            val names = words(song.title) + (song.artists + listOfNotNull(song.album)).flatMap(::words)
            names.any { name -> long.any { alike(it, name) } } ||
                words(song.title).joinToString("").let { distance(heard, it) * 5 <= maxOf(heard.length, it.length) * 2 }
        }
    }

    private fun isLatin(text: String): Boolean = text.any { it.lowercaseChar() in 'a'..'z' }

    private fun isAsked(
        asked: List<String>,
        song: Song,
    ): Boolean {
        val title = words(song.title.substringBefore(" - ").substringBefore(" | "))
        if (title.isEmpty() || !title.all { it in asked }) return false
        val artists = song.artists.flatMap(::words)
        return asked.all { word -> word in title || artists.any { alike(word, it) } }
    }

    private fun exactArtistWords(
        asked: List<String>,
        song: Song,
    ): Int {
        // A band that is called like its song must not win over the singer of a famous one.
        val title = words(song.title)
        return song.artists.flatMap(::words).count { it in asked && it !in title }
    }

    /** Names are often heard with a letter or two wrong. */
    private fun alike(
        a: String,
        b: String,
    ): Boolean = a == b || (minOf(a.length, b.length) >= 4 && distance(a, b) <= if (minOf(a.length, b.length) >= 7) 2 else 1)

    private fun distance(
        a: String,
        b: String,
    ): Int {
        var previous = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            val current = IntArray(b.length + 1)
            current[0] = i
            for (j in 1..b.length) {
                val swap = previous[j - 1] + if (a[i - 1] == b[j - 1]) 0 else 1
                current[j] = minOf(swap, previous[j] + 1, current[j - 1] + 1)
            }
            previous = current
        }
        return previous[b.length]
    }

    private fun words(text: String): List<String> {
        val plain = Normalizer.normalize(text.lowercase(), Normalizer.Form.NFKD).replace(ACCENTS, "").replace(APOSTROPHES, "")
        fun split(from: String) = from.split(SEPARATORS).filter { it.isNotEmpty() }
        val all = split(plain.replace(BRACKETED, " ")).ifEmpty { split(plain) }
        // Hindi in Latin letters is spelled with one vowel or two: "yaar" and "yar".
        return all.filter { it !in FILLER }.ifEmpty { all }.map { it.replace(DOUBLED, "$1") }
    }

    private val ACCENTS = Regex("""\p{InCombiningDiacriticalMarks}+""")
    private val APOSTROPHES = Regex("['\u2019\u2018`]")
    private val BRACKETED = Regex("""\(.*?\)|\[.*?]""")
    private val SEPARATORS = Regex("""[^\p{L}\p{M}\p{N}]+""")
    private val DOUBLED = Regex("""(\p{L})\1+""")
    private val FILLER = setOf("by", "the", "a", "ft", "feat", "song", "official", "video", "audio", "lyrics", "from")
}
