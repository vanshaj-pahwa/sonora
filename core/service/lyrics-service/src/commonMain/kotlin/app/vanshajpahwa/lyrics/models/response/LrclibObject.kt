package app.vanshajpahwa.lyrics.models.response

import kotlinx.serialization.Serializable

@Serializable
data class LrclibObject(
    val id: Int,
    val name: String,
    val trackName: String?,
    val artistName: String?,
    val albumName: String?,
    // Nullable because LRCLIB omits it on some entries, and a non-null type would fail the whole
    // search response on one of them.
    val duration: Float?,
    val instrumental: Boolean,
    val plainLyrics: String?,
    val syncedLyrics: String?,
)

/**
 * The entry whose length is within ten seconds of [durationSeconds], or the first entry when the
 * length is unknown. Entries without a length cannot match one.
 */
internal fun List<LrclibObject>.pickMatch(durationSeconds: Int?): LrclibObject? =
    if (durationSeconds != null) {
        find { entry -> entry.duration?.let { kotlin.math.abs(it.toInt() - durationSeconds) <= 10 } == true }
    } else {
        firstOrNull()
    }
