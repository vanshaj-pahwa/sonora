package app.vanshajpahwa.domain.spotify

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/**
 * Reads the files Spotify sends to somebody who asks for their own data: `Playlist1.json` and so on
 * for playlists, and `YourLibrary.json` for liked songs. They hold names only, without any length.
 */
object SpotifyDataFile {
    /** The lists in one file, or none when it is some other file. */
    fun read(
        json: String,
        likedSongs: String,
    ): List<SourceList> {
        val root = runCatching { Json.parseToJsonElement(json) }.getOrNull() as? JsonObject ?: return emptyList()
        val playlists = root.list("playlists").mapNotNull { playlist(it as? JsonObject) }
        if (playlists.isNotEmpty()) return playlists
        val liked =
            root.list("tracks").mapNotNull {
                (it as? JsonObject)?.let { track -> song(track.text("track"), track.text("artist"), track.text("uri")) }
            }
        return if (liked.isEmpty()) emptyList() else listOf(SourceList(id = SpotifyLink.LIKED.id, title = likedSongs, songs = liked))
    }

    private fun playlist(from: JsonObject?): SourceList? {
        val title = from?.text("name") ?: return null
        val songs =
            from.list("items").mapNotNull { item ->
                val track = (item as? JsonObject)?.get("track") as? JsonObject
                track?.let { song(it.text("trackName"), it.text("artistName"), it.text("trackUri")) }
            }
        return if (songs.isEmpty()) null else SourceList(id = "file:$title", title = title, songs = songs)
    }

    private fun song(
        title: String?,
        artist: String?,
        uri: String?,
    ): SourceSong? {
        if (title == null) return null
        return SourceSong(key = uri?.substringAfterLast(':') ?: "$artist/$title", title = title, artists = listOfNotNull(artist))
    }

    private fun JsonObject.list(name: String): List<JsonElement> = get(name) as? JsonArray ?: emptyList()

    private fun JsonObject.text(name: String): String? = (get(name) as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }
}
