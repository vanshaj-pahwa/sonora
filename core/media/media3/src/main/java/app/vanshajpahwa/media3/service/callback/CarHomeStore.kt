package app.vanshajpahwa.media3.service.callback

import android.content.Context
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.data.model.searchResult.songs.Album
import app.vanshajpahwa.domain.data.model.searchResult.songs.Artist
import app.vanshajpahwa.domain.data.model.searchResult.songs.Thumbnail
import app.vanshajpahwa.logger.Logger
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** Songs suggested from one song the listener plays a lot. */
internal data class CarSuggestion(
    val seedId: String,
    val seedTitle: String,
    val tracks: List<Track>,
)

/** One playlist tile from the YouTube home feed. */
internal data class CarHomePlaylist(
    val id: String,
    val title: String,
    val subtitle: String?,
    val art: String?,
    val shelf: String,
)

/** The parts of Home that come from the network, as last fetched. */
internal data class CarHomeOnline(
    val suggestions: List<CarSuggestion> = emptyList(),
    val chartRegion: String? = null,
    val chartTracks: List<Track> = emptyList(),
    val playlists: List<CarHomePlaylist> = emptyList(),
) {
    val isEmpty: Boolean
        get() = suggestions.isEmpty() && chartTracks.isEmpty() && playlists.isEmpty()
}

/**
 * Keeps the last fetched online part of Home in memory and in one small JSON file, so Home can be
 * drawn before the network answers and when it never does.
 */
internal class CarHomeStore(
    context: Context,
) {
    private val file = File(context.filesDir, FILE_NAME)

    @Volatile
    private var cached: CarHomeOnline? = null

    fun read(): CarHomeOnline {
        cached?.let { return it }
        return synchronized(this) {
            cached ?: load().also { cached = it }
        }
    }

    fun write(online: CarHomeOnline) {
        synchronized(this) {
            cached = online
            runCatching { file.writeText(encode(online).toString()) }
                .onFailure { Logger.e(TAG, "saving Home failed: ${it.message}") }
        }
    }

    private fun load(): CarHomeOnline =
        runCatching {
            if (file.exists()) decode(JSONObject(file.readText())) else CarHomeOnline()
        }.getOrElse {
            Logger.e(TAG, "reading saved Home failed: ${it.message}")
            CarHomeOnline()
        }

    private fun encode(online: CarHomeOnline): JSONObject =
        JSONObject().apply {
            put(
                KEY_SUGGESTIONS,
                JSONArray().also { array ->
                    online.suggestions.forEach { suggestion ->
                        array.put(
                            JSONObject()
                                .put(KEY_ID, suggestion.seedId)
                                .put(KEY_TITLE, suggestion.seedTitle)
                                .put(KEY_TRACKS, encodeTracks(suggestion.tracks)),
                        )
                    }
                },
            )
            online.chartRegion?.let { put(KEY_CHART_REGION, it) }
            put(KEY_CHART, encodeTracks(online.chartTracks))
            put(
                KEY_PLAYLISTS,
                JSONArray().also { array ->
                    online.playlists.forEach { playlist ->
                        array.put(
                            JSONObject()
                                .put(KEY_ID, playlist.id)
                                .put(KEY_TITLE, playlist.title)
                                .putOpt(KEY_SUBTITLE, playlist.subtitle)
                                .putOpt(KEY_ART, playlist.art)
                                .put(KEY_SHELF, playlist.shelf),
                        )
                    }
                },
            )
        }

    private fun decode(json: JSONObject): CarHomeOnline =
        CarHomeOnline(
            suggestions =
                json.optJSONArray(KEY_SUGGESTIONS).objects().map {
                    CarSuggestion(
                        seedId = it.getString(KEY_ID),
                        seedTitle = it.getString(KEY_TITLE),
                        tracks = decodeTracks(it.optJSONArray(KEY_TRACKS)),
                    )
                },
            chartRegion = json.optString(KEY_CHART_REGION).takeIf { it.isNotBlank() },
            chartTracks = decodeTracks(json.optJSONArray(KEY_CHART)),
            playlists =
                json.optJSONArray(KEY_PLAYLISTS).objects().map {
                    CarHomePlaylist(
                        id = it.getString(KEY_ID),
                        title = it.getString(KEY_TITLE),
                        subtitle = it.optString(KEY_SUBTITLE).takeIf { text -> text.isNotBlank() },
                        art = it.optString(KEY_ART).takeIf { text -> text.isNotBlank() },
                        shelf = it.optString(KEY_SHELF),
                    )
                },
        )

    private fun encodeTracks(tracks: List<Track>): JSONArray =
        JSONArray().also { array ->
            tracks.forEach { track ->
                array.put(
                    JSONObject()
                        .put(KEY_ID, track.videoId)
                        .put(KEY_TITLE, track.title)
                        .put(KEY_EXPLICIT, track.isExplicit)
                        .putOpt(KEY_SECONDS, track.durationSeconds)
                        .putOpt(KEY_ART, track.thumbnails?.lastOrNull()?.url)
                        .putOpt(KEY_ALBUM_ID, track.album?.id)
                        .putOpt(KEY_ALBUM_NAME, track.album?.name)
                        .put(
                            KEY_ARTISTS,
                            JSONArray().also { artists ->
                                track.artists.orEmpty().forEach { artist ->
                                    artists.put(
                                        JSONObject()
                                            .putOpt(KEY_ID, artist.id)
                                            .put(KEY_TITLE, artist.name),
                                    )
                                }
                            },
                        ),
                )
            }
        }

    private fun decodeTracks(array: JSONArray?): List<Track> =
        array.objects().map { json ->
            val albumId = json.optString(KEY_ALBUM_ID)
            val art = json.optString(KEY_ART)
            Track(
                album = if (albumId.isBlank()) null else Album(albumId, json.optString(KEY_ALBUM_NAME)),
                artists =
                    json.optJSONArray(KEY_ARTISTS).objects().map {
                        Artist(it.optString(KEY_ID).takeIf { id -> id.isNotBlank() }, it.optString(KEY_TITLE))
                    },
                duration = null,
                durationSeconds = if (json.has(KEY_SECONDS)) json.optInt(KEY_SECONDS) else null,
                isAvailable = true,
                isExplicit = json.optBoolean(KEY_EXPLICIT),
                likeStatus = null,
                thumbnails = if (art.isBlank()) null else listOf(Thumbnail(ART_SIZE, art, ART_SIZE)),
                title = json.optString(KEY_TITLE),
                videoId = json.getString(KEY_ID),
                videoType = null,
                category = null,
                feedbackTokens = null,
                resultType = null,
            )
        }

    private fun JSONArray?.objects(): List<JSONObject> {
        if (this == null) return emptyList()
        return (0 until length()).mapNotNull { optJSONObject(it) }
    }

    private companion object {
        const val TAG = "CarHomeStore"
        const val FILE_NAME = "car_home.json"
        const val ART_SIZE = 544
        const val KEY_SUGGESTIONS = "suggestions"
        const val KEY_CHART_REGION = "chartRegion"
        const val KEY_CHART = "chart"
        const val KEY_PLAYLISTS = "playlists"
        const val KEY_TRACKS = "tracks"
        const val KEY_ID = "id"
        const val KEY_TITLE = "title"
        const val KEY_SUBTITLE = "subtitle"
        const val KEY_ART = "art"
        const val KEY_SHELF = "shelf"
        const val KEY_EXPLICIT = "explicit"
        const val KEY_SECONDS = "seconds"
        const val KEY_ALBUM_ID = "albumId"
        const val KEY_ALBUM_NAME = "albumName"
        const val KEY_ARTISTS = "artists"
    }
}
