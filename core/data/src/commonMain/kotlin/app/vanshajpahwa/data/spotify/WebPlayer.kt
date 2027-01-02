package app.vanshajpahwa.data.spotify

import app.vanshajpahwa.spotify.Spotify
import app.vanshajpahwa.spotify.SpotifyRefused
import kotlinx.coroutines.delay
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/** The questions Spotify's own web player asks. Its documented Web API turns this kind of login down. */
internal enum class Question(
    val operation: String,
    val hash: String,
) {
    Playlist("fetchPlaylist", "5c94045b048151be305a86df3e5c339309cbe07082e2f7975dbf14b055b06e6b"),
    Album("getAlbum", "0b6ce3511e1b02e4a40fa95440f992acbe85080eb308af9194322d708fc1914f"),
    LikedSongs("fetchLibraryTracks", "087278b20b743578a6262c2b0b4bcd20d879c503cc359a2285baf083ef944240"),
    Account("profileAttributes", "08ffb4730af3746e04a8301396f20875dbbce10c75243803091a9274eacc8ac0"),
    Canvas("canvas", "575138ab27cd5c1b3e54da54d0a7cc8d85485402de26340c2145f0f6bb5e7a9f"),
}

/** Waits once when Spotify asks for a short pause. */
internal suspend fun Spotify.ask(
    question: Question,
    tokens: SpotifyTokens,
    variables: JsonObject = JsonObject(emptyMap()),
): String {
    suspend fun once() = askWebPlayer(question.operation, question.hash, variables, tokens.personal, tokens.client)
    return once().getOrElse {
        val pause = (it as? SpotifyRefused)?.takeIf { refused -> refused.status == 429 }?.retryAfter
        if (pause == null || pause > LONGEST_PAUSE_SECONDS) throw it
        delay(pause * 1000L)
        once().getOrThrow()
    }
}

internal fun pageOf(
    address: String?,
    offset: Int,
    limit: Int,
) = buildJsonObject {
    address?.let { put("uri", it) }
    put("offset", offset)
    put("limit", limit)
}

private const val LONGEST_PAUSE_SECONDS = 10
