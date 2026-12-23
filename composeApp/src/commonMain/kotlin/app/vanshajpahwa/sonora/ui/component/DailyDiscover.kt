package app.vanshajpahwa.sonora.ui.component

import app.vanshajpahwa.domain.data.model.home.Content

/**
 * The discover shelf can lead with a mix playlist ahead of its songs, so it is recognised by its
 * heading alone rather than by every item being a song.
 */
internal fun isDailyDiscoverShelf(title: String): Boolean = title.contains("daily discover", ignoreCase = true)

/** Where a discover tile opens when it is not a song. */
internal sealed interface DiscoverTarget {
    data class Playlist(
        val playlistId: String,
    ) : DiscoverTarget

    data class Artist(
        val channelId: String,
    ) : DiscoverTarget

    data class Album(
        val browseId: String,
    ) : DiscoverTarget
}

/** Null for a song, which plays instead, and for an item with nothing to open. */
internal fun discoverTarget(content: Content): DiscoverTarget? {
    if (!content.videoId.isNullOrEmpty()) return null
    val playlistId = content.playlistId
    val browseId = content.browseId
    return when {
        !playlistId.isNullOrEmpty() -> DiscoverTarget.Playlist(playlistId)
        browseId.isNullOrEmpty() -> null
        browseId.startsWith("UC") -> DiscoverTarget.Artist(browseId)
        else -> DiscoverTarget.Album(browseId)
    }
}
