package app.vanshajpahwa.data.spotify

import app.vanshajpahwa.data.db.datasource.LocalDataSource
import app.vanshajpahwa.data.mapping.toCanvasResult
import app.vanshajpahwa.data.mapping.toLyrics
import app.vanshajpahwa.domain.data.model.canvas.CanvasResult
import app.vanshajpahwa.domain.data.model.metadata.Lyrics
import app.vanshajpahwa.domain.spotify.Recording
import app.vanshajpahwa.domain.spotify.SpotifyPages
import app.vanshajpahwa.spotify.Spotify
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import okio.FileSystem
import okio.Path
import kotlin.time.Clock
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.ExperimentalTime

/** Canvas and lyrics for a song, taken only from the very same recording on Spotify. */
@OptIn(ExperimentalTime::class)
internal class SpotifyExtras(
    private val spotify: Spotify,
    private val access: SpotifyAccess,
    private val database: LocalDataSource,
    private val files: FileSystem,
    private val noCanvasFile: Path,
) {
    /** Songs without a Canvas and the day that was found out, so Spotify is not asked on every play. */
    private var noCanvas: Map<String, Long>? = null

    /** Null when the song has none. Throws when Spotify could not be asked. */
    suspend fun canvas(
        videoId: String,
        seconds: Int,
    ): CanvasResult? {
        val song = database.getSong(videoId) ?: return null
        song.canvasUrl?.takeIf { it.isNotEmpty() }?.let {
            return CanvasResult(isVideo = ".mp4" in it, canvasUrl = it, canvasThumbUrl = song.canvasThumbUrl)
        }
        val today = Clock.System.now().toEpochMilliseconds().milliseconds.inWholeDays
        if (today - (known()[videoId] ?: Long.MIN_VALUE / 2) < ASK_AGAIN_AFTER_DAYS) return null
        val canvas =
            access.withTokens { tokens ->
                // A Canvas belongs to one release, so the single can have one and the album none.
                val releases = access.findAll(Recording(song.title, song.artistName.orEmpty(), seconds), tokens)
                releases.take(MOST_RELEASES).firstNotNullOfOrNull { canvasOf(it, tokens) }
            }
        if (canvas == null) remember(videoId, today)
        return canvas
    }

    private suspend fun canvasOf(
        track: String,
        tokens: SpotifyTokens,
    ): CanvasResult? {
        val address = SpotifyPages.canvas(spotify.ask(Question.Canvas, tokens, buildJsonObject { put("trackUri", "spotify:track:$track") }))
        // Some are only named by the web player. The phone app's own list has the address of those.
        if (address == "") return spotify.getSpotifyCanvas(track, tokens.personal, tokens.client).getOrThrow().toCanvasResult()
        return address?.let { CanvasResult(isVideo = ".mp4" in it, canvasUrl = it, canvasThumbUrl = null) }
    }

    suspend fun lyrics(recording: Recording): Lyrics? =
        access.withTokens { tokens ->
            access.find(recording, tokens)?.let { track ->
                spotify.getSpotifyLyrics(track, tokens.personal, tokens.client).getOrThrow().toLyrics()
            }
        }

    private fun known(): Map<String, Long> =
        noCanvas ?: runCatching { Json.decodeFromString<Map<String, Long>>(files.read(noCanvasFile) { readUtf8() }) }
            .getOrDefault(emptyMap())
            .also { noCanvas = it }

    private fun remember(
        videoId: String,
        today: Long,
    ) {
        val all = (known() + (videoId to today)).entries.sortedByDescending { it.value }.take(MOST_REMEMBERED).associate { it.toPair() }
        noCanvas = all
        runCatching { files.write(noCanvasFile) { writeUtf8(Json.encodeToString(all)) } }
    }

    private companion object {
        const val ASK_AGAIN_AFTER_DAYS = 30
        const val MOST_REMEMBERED = 2000
        const val MOST_RELEASES = 4
    }
}
