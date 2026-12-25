package app.vanshajpahwa.domain.mediaservice.handler

import app.vanshajpahwa.common.MERGING_DATA_TYPE
import app.vanshajpahwa.domain.data.player.GenericMediaItem

private const val RADIO = "radio"
private val QUOTES = Regex("[\"\u201C\u201D\u201E\u201F]")
private val KIND_THEN_NAME = Regex("""^(?:Album|Single|EP|Playlists?|Podcast) "(.+)"$""", RegexOption.IGNORE_CASE)
private val NAME_THEN_KIND = Regex("""^"(.*)" (\S.*)$""")
private val RADIO_AT_END = Regex("""(?:\s+radio)+$""", RegexOption.IGNORE_CASE)

/**
 * The name of a queue as every screen shows it. `Album "Name"` is "Name", `"Name" Radio` is
 * "Name radio" and `"Name" Shuffle` is "Name shuffle". A plain name is left as it is, unless
 * [isRadio] says that the queue is a radio grown from it.
 */
fun queueName(
    name: String,
    isRadio: Boolean = false,
): String {
    val text = name.trim()
    KIND_THEN_NAME.find(text)?.let { return it.groupValues[1].trim() }
    NAME_THEN_KIND.find(text)?.let { match ->
        val (title, kind) = match.destructured
        if (kind.equals(RADIO, ignoreCase = true)) return radioName(title)
        return if (title.isBlank()) "" else "${title.trim()} ${kind.lowercase()}"
    }
    return if (isRadio) radioName(text) else text
}

/** [name] followed by the word radio once, however many times it was there already. */
fun radioName(name: String): String {
    val plain = name.replace(QUOTES, "").trim()
    if (plain.isEmpty() || plain.equals(RADIO, ignoreCase = true)) return plain
    return "${plain.replace(RADIO_AT_END, "")} $RADIO"
}

/**
 * This queue with its name cleaned by [queueName]. A list such as Speed dial also has the radio
 * type, so that it goes on when it ends, but only the id of a YouTube radio starts with RD.
 */
fun QueueData.Data.withPlainName(): QueueData.Data {
    val isRadio = playlistType == PlaylistType.RADIO && playlistId?.startsWith("RD") == true
    return copy(playlistName = playlistName?.let { queueName(it, isRadio) })
}

/**
 * What the queue is called while [playingId] plays: its own name, or that name as a radio once the
 * song is one the endless queue added by itself. Empty when the queue has no name.
 */
fun QueueData.Data.titleFor(playingId: String?): String {
    val name = playlistName.orEmpty()
    if (name.isBlank() || playingId == null || playingId !in autoAddedIds) return name
    return radioName(sourceName?.takeIf { it.isNotBlank() } ?: name)
}

/** The id of the song, without the mark that its video plays along. */
fun GenericMediaItem.playingVideoId(): String = mediaId.removePrefix(MERGING_DATA_TYPE.VIDEO)
