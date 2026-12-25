package app.vanshajpahwa.domain.utils

import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.data.player.GenericMediaItem

/**
 * What a song is recognised by when its id differs, as the audio and the video of one song do.
 *
 * Two songs are the same when the ids match, or when the bare titles match and they share an
 * artist. A guest named in the title counts as an artist, and two titles that name different
 * guests are different songs.
 */
class SongIdentity private constructor(
    private val id: String,
    private val title: String,
    private val artists: Set<String>,
    private val guests: Set<String>,
) {
    fun isSameSongAs(other: SongIdentity): Boolean {
        if (id == other.id) return true
        if (title.isEmpty() || title != other.title) return false
        if (guests.isNotEmpty() && other.guests.isNotEmpty() && guests.none { it in other.guests }) return false
        return (artists + guests).any { it in other.artists || it in other.guests }
    }

    companion object {
        fun of(
            id: String,
            title: String,
            artists: List<String>,
        ): SongIdentity {
            val named = artists.map(::bareName).filter { it.isNotEmpty() }.toMutableSet()
            val guests = mutableSetOf<String>()
            var text =
                title.lowercase().replace(GUESTS) { match ->
                    match.groupValues[1].split(NAME_BREAK).map(::bareName).filterTo(guests) { it.isNotEmpty() }
                    " "
                }
            text = text.replace(BRACKETED) { if (isUploadLabel(it.value)) " " else it.value }
            text =
                text
                    .split('|')
                    .firstOrNull { it.isNotBlank() && !it.trim().startsWith("#") && !isUploadLabel(it) && bareName(it) !in named }
                    ?: text
            val dash = text.indexOf(" - ")
            if (dash > 0) {
                val before = text.substring(0, dash).split(NAME_BREAK).map(::bareName)
                val after = text.substring(dash + DASH_LENGTH)
                if (before.any { it in named } && after.isNotBlank()) {
                    named += before.filter { it.isNotEmpty() }
                    text = after
                }
            }
            return SongIdentity(id, bare(text).ifEmpty { bare(title.lowercase()) }, named, guests)
        }

        /** True for words that describe the upload, and false once they describe another recording. */
        private fun isUploadLabel(text: String) = UPLOAD_LABEL.containsMatchIn(text) && !OTHER_RECORDING.containsMatchIn(text)

        private fun bareName(name: String) = bare(name.lowercase().removeSuffix(" - topic").removeSuffix("vevo"))

        private fun bare(text: String) = text.filter { it.isLetterOrDigit() }

        private const val DASH_LENGTH = 3
        private val GUESTS = Regex("""[(\[]?\s*\b(?:feat|ft|featuring)\b\.?\s+([^)\]|]+?)(?=\s[(\[]|\s-\s|[)\]|]|$)[)\]]?""")
        private val NAME_BREAK = Regex("""\s*(?:,|&|\bx\b|\band\b)\s*""")
        private val BRACKETED = Regex("""[(\[][^)\]]*[)\]]""")
        private val UPLOAD_LABEL =
            Regex("""\b(?:official|video|audio|lyrics?|lyrical|visuali[sz]er|mv|hd|4k|full song)\b""")
        private val OTHER_RECORDING =
            Regex("""\b(?:live|remix|acoustic|cover|slowed|reverb|instrumental|karaoke|unplugged|sped)\b""")
    }
}

fun Track.identity(): SongIdentity = SongIdentity.of(videoId, title, artists.toListName())

fun GenericMediaItem.identity(): SongIdentity =
    SongIdentity.of(
        mediaId.removePrefix(MERGED_VIDEO_PREFIX),
        metadata.title.orEmpty(),
        metadata.artist.orEmpty().split(", "),
    )

private const val MERGED_VIDEO_PREFIX = "Video"

/** The songs of this list that are neither among [queued] nor earlier in the list itself. */
fun List<Track>.withoutRepeatsOf(queued: List<SongIdentity>): List<Track> {
    val known = queued.toMutableList()
    return filter { track ->
        val identity = track.identity()
        val isNew = known.none { it.isSameSongAs(identity) }
        if (isNew) known += identity
        isNew
    }
}
