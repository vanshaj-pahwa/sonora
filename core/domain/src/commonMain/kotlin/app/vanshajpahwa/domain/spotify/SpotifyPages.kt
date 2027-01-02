package app.vanshajpahwa.domain.spotify

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull

/** Reads what Spotify answers its own web player for playlists, albums, liked songs and the account. */
object SpotifyPages {
    /** One page of songs, with the name and cover of the list they are from. Liked songs have neither. */
    data class Page(
        val title: String?,
        val cover: String?,
        val by: String?,
        val songs: List<SourceSong>,
        /** How many entries were read, counting those that are no songs. */
        val entries: Int,
        val total: Int,
    )

    /** Null when there is no such playlist. Throws when the answer cannot be read, as do the others. */
    fun playlist(json: String): Page? {
        val list = data(json).need("playlistV2")
        if (list.text("__typename") != "Playlist") return null
        val images = list.node("images").list("items").firstOrNull() as? JsonObject
        return page(list, images, list.need("content"))
    }

    fun album(json: String): Page? {
        val album = data(json).need("albumUnion")
        if (album.text("__typename") != "Album") return null
        return page(album, album.node("coverArt"), album.need("tracksV2"))
    }

    fun likedSongs(json: String): Page = page(null, null, data(json).need("me").need("library").need("tracks"))

    /** The name the listener goes by on Spotify. */
    fun accountName(json: String): String? = data(json).node("me").node("profile").let { it.text("name") ?: it.text("username") }

    /** The address of the Canvas, an empty text when there is one without an address, or null for none. */
    fun canvas(json: String): String? = data(json).need("trackUnion").node("canvas")?.let { it.text("url").orEmpty() }

    private fun page(
        about: JsonObject?,
        images: JsonObject?,
        content: JsonObject,
    ): Page {
        val entries = content.list("items")
        return Page(
            title = about.text("name"),
            cover = images.picture(LIST_COVER_PX),
            by = about.artists().joinToString(", ").ifEmpty { null },
            songs = entries.mapNotNull { song(it as? JsonObject) },
            entries = entries.size,
            total = content.number("totalCount") ?: entries.size,
        )
    }

    /** Podcast episodes and files from the listener's own phone are left out. */
    private fun song(entry: JsonObject?): SourceSong? {
        val outer = entry.node("itemV2") ?: entry.node("track") ?: return null
        val track = outer.node("data") ?: outer
        val type = track.text("__typename")
        if (type != null && type != "Track") return null
        val address = track.text("uri") ?: outer.text("_uri") ?: outer.text("uri") ?: return null
        if (!address.startsWith(TRACK)) return null
        val length = track.node("trackDuration") ?: track.node("duration")
        return SourceSong(
            key = address.removePrefix(TRACK),
            title = track.text("name") ?: return null,
            artists = track.artists(),
            seconds = ((length.number("totalMilliseconds") ?: 0) + 500) / 1000,
            cover = track.node("albumOfTrack").node("coverArt").picture(SONG_COVER_PX),
        )
    }

    private fun data(json: String): JsonObject = (Json.parseToJsonElement(json) as? JsonObject).need("data")

    private fun JsonObject?.need(name: String): JsonObject = requireNotNull(node(name)) { "No $name in the answer" }

    private fun JsonObject?.artists() = node("artists").list("items").mapNotNull { (it as? JsonObject).node("profile").text("name") }

    private fun JsonObject?.node(name: String) = this?.get(name) as? JsonObject

    private fun JsonObject?.list(name: String): List<JsonElement> = this?.get(name) as? JsonArray ?: emptyList()

    private fun JsonObject?.text(name: String) = (this?.get(name) as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }

    private fun JsonObject?.number(name: String) = (this?.get(name) as? JsonPrimitive)?.intOrNull

    /** The smallest picture that is at least [pixels] wide, or else the largest one. */
    private fun JsonObject?.picture(pixels: Int): String? {
        val pictures = list("sources").mapNotNull { it as? JsonObject }.sortedBy { it.number("width") ?: 0 }
        return (pictures.firstOrNull { (it.number("width") ?: 0) >= pixels } ?: pictures.lastOrNull()).text("url")
    }

    private const val LIST_COVER_PX = 640
    private const val SONG_COVER_PX = 200
    private const val TRACK = "spotify:track:"
}
