package app.vanshajpahwa.domain.spotify

import kotlin.math.abs

/** A song as one music service lists it. [seconds] is 0 when the length is not known. */
data class Recording(
    val title: String,
    val artists: List<String>,
    val seconds: Int = 0,
)

/**
 * The place in [found] of the same recording, or null. It is never simply the first one: no result
 * is better than a wrong song. Equal matches keep the order the search gave them.
 */
fun Recording.findIn(found: List<Recording>): Int? = findAllIn(found).firstOrNull()

/** Every place in [found] of the same recording, the best first. One is often on a single and an album. */
fun Recording.findAllIn(found: List<Recording>): List<Int> =
    found.indices
        .map { it to likeness(this, found[it]) }
        .filter { it.second > 0 }
        .sortedByDescending { it.second }
        .map { it.first }

private const val MAX_SECONDS_APART = 3
private const val CLOSE_SECONDS_APART = 1

private fun likeness(
    wanted: Recording,
    found: Recording,
): Int {
    val lengthsKnown = wanted.seconds > 0 && found.seconds > 0
    val apart = abs(wanted.seconds - found.seconds)
    if (lengthsKnown && apart > MAX_SECONDS_APART) return 0
    val names = (wanted.artists + found.artists).map(::bare)
    val a = TitleParts.of(wanted.title, names)
    val b = TitleParts.of(found.title, names)
    if (a.version != b.version || isCopy(wanted) != isCopy(found) || a.name.isEmpty() || b.name.isEmpty()) return 0
    val byArtist = artistLikeness(wanted, found)
    if (byArtist == 0) return 0
    return when {
        a.name == b.name -> 2 + byArtist
        // One title often carries more words than the other. Then the length has to confirm it.
        lengthsKnown && apart <= CLOSE_SECONDS_APART && oneHoldsTheOther(a.name, b.name) -> 1
        else -> 0
    }
}

/** Karaoke tracks, cover bands and lofi channels, which name the real singer in the title. */
private fun isCopy(song: Recording): Boolean = (song.artists + song.title).any { COPY.containsMatchIn(it) }

private val COPY =
    Regex(
        """\bkaraoke\b|\blo-?fi\b|\bmade (?:popular|famous) by\b|\bin the style of\b|\boriginally (?:performed )?by\b|\btribute to\b|\b(?:cover|tribute) band\b""",
        RegexOption.IGNORE_CASE,
    )

/** 2 when an artist is credited on both, 1 when only the title of [found] names one, else 0. */
private fun artistLikeness(
    wanted: Recording,
    found: Recording,
): Int {
    val ours = wanted.artists.flatMap(::names)
    val theirs = found.artists.flatMap(::names)
    if (ours.isEmpty()) return 2
    if (ours.any { one -> theirs.any { it == one || oneHoldsTheOther(it, one) } }) return 2
    // An upload by a label names the singer in its title.
    val title = bare(found.title)
    return if (ours.any { it.length >= SHORTEST_NAME && it in title }) 1 else 0
}

private const val SHORTEST_NAME = 4

private fun oneHoldsTheOther(
    a: String,
    b: String,
): Boolean = minOf(a.length, b.length) >= SHORTEST_NAME && (a in b || b in a)

private fun names(credit: String): List<String> =
    credit.split(NAME_BREAK).map { bare(it.lowercase().removeSuffix(" - topic").removeSuffix("vevo")) }.filter { it.isNotEmpty() }

private fun bare(text: String): String = text.lowercase().filter { it.isLetterOrDigit() }

/** A title split into its bare name and what makes it a version of its own, such as a remix. */
private class TitleParts(
    val name: String,
    val version: Set<String>,
) {
    companion object {
        fun of(
            title: String,
            artists: List<String>,
        ): TitleParts {
            val extras = mutableListOf<String>()
            // Uploads put notes after a bar: "Song | Film | Violin Version".
            val parts = title.lowercase().replace(GUESTS, " ").replace(GUEST_IN_BRACKETS, " ").split('|')
            extras += parts.drop(1)
            var text = parts.first()
            text =
                text.replace(BRACKETED) {
                    extras += it.value
                    " "
                }
            val pieces = text.split(" - ").map { it.trim() }.filter { it.isNotEmpty() }
            // "Artist - Song" on an upload, "Song - Remastered 2011" on an album.
            val name = pieces.firstOrNull { piece -> pieces.size == 1 || bare(piece) !in artists } ?: text
            extras += pieces.filter { it != name }
            val version = extras.flatMapTo(mutableSetOf()) { extra -> versionOf(extra) }
            return TitleParts(bare(name).ifEmpty { bare(title) }, version)
        }

        private fun versionOf(extra: String): Set<String> {
            val words = VERSION.findAll(extra).map { it.value.filter(Char::isLetter) }.toSet()
            // Two remixes of one song are told apart by who made them.
            return if (REMIX in words) words + bare(extra) else words
        }

        private const val REMIX = "remix"
        private val GUESTS = Regex("""[(\[]?\s*\b(?:feat|ft|featuring)\b\.?\s+[^)\]|]+?(?=\s[(\[]|\s-\s|[)\]|]|$)[)\]]?""")
        private val GUEST_IN_BRACKETS = Regex("""[(\[]with\s[^)\]]*[)\]]""")
        private val BRACKETED = Regex("""[(\[][^)\]]*[)\]]""")
        private val VERSION =
            Regex(
                """\b(?:live|remix|mix|acoustic|cover|slowed|reverb|instrumental|karaoke|unplugged|sped|lo-?fi|reprise|demo|mashup|extended|female|male|sad|violin|piano|guitar|flute|sax|saxophone|orchestral|8d|nightcore|ringtone|teaser|trailer|promo)\b""",
            )
    }
}

private val NAME_BREAK = Regex("""\s*(?:,|&|\bx\b|\band\b|\bfeat\.?|\bft\.?)\s*""", RegexOption.IGNORE_CASE)
