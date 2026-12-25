package app.vanshajpahwa.media3.carapp

import android.content.Context
import app.vanshajpahwa.domain.mediaservice.handler.QueueData
import app.vanshajpahwa.media3.R

private val KIND_THEN_NAME = Regex("""^\S+ "(.+)"$""")
private val NAME_THEN_KIND = Regex("""^"(.+)"(?: (.+))?$""")
private const val RADIO = "radio"

/**
 * The name of the queue as the car shows it: `Album "Name"` is "Name" and `"Name" Radio` is
 * "Name radio".
 */
internal fun plainQueueName(name: String): String {
    val text = name.trim()
    KIND_THEN_NAME.find(text)?.let { return it.groupValues[1] }
    val match = NAME_THEN_KIND.find(text) ?: return text
    val (title, kind) = match.destructured
    return if (kind.isBlank()) title else "$title ${kind.lowercase()}"
}

/** The plain name, or that name as a radio while the playing song is one the app added by itself. */
internal fun Context.carQueueTitle(
    queue: QueueData.Data?,
    playingId: String?,
): String {
    val name =
        queue
            ?.playlistName
            ?.takeIf { it.isNotBlank() }
            ?.let(::plainQueueName)
            ?: return getString(R.string.car_queue)
    val autoAdded = playingId != null && playingId in queue.autoAddedIds
    return if (autoAdded && !name.endsWith(" $RADIO", ignoreCase = true)) getString(R.string.car_radio_name, name) else name
}
