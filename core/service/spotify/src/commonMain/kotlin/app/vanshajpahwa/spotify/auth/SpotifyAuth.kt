package app.vanshajpahwa.spotify.auth

import app.vanshajpahwa.spotify.SpotifyClient
import app.vanshajpahwa.spotify.model.response.spotify.PersonalTokenResponse
import io.ktor.client.call.body
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull

/** Spotify gave a guest's token, which it does once a login is no longer valid. */
class SpotifyLoginExpired : Exception("The Spotify login has expired")

/** Turns the stored login into a token that lasts about an hour. */
class SpotifyAuth(
    private val spotifyClient: SpotifyClient,
) {
    private var totpSecret: Pair<Int, List<Int>>? = null

    private suspend fun secret(): Pair<Int, List<Int>> {
        totpSecret?.let { return it }
        val newest =
            try {
                spotifyClient
                    .getSpotifyLastestTotpSecret()
                    .body<Map<String, List<Int>>>()
                    .entries
                    .lastOrNull()
                    ?.let { it.key.toInt() to it.value }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }
        return newest?.also { totpSecret = it } ?: SpotifyTotp.TOTP_SECRET_V22
    }

    suspend fun refreshToken(spDc: String): Result<PersonalTokenResponse> =
        runCatching {
            val secret = secret()
            val answer = Json.parseToJsonElement(spotifyClient.getSpotifyServerTime(spDc).body<String>()).jsonObject
            val serverTime = answer["serverTime"]?.jsonPrimitive?.longOrNull ?: error("No server time")
            val otpValue = SpotifyTotp.at(serverTime * 1000L, secret)
            var guest = false
            for (reason in listOf("transport", "init")) {
                val token =
                    try {
                        spotifyClient
                            .getSpotifyAccessToken(
                                spdc = spDc,
                                otpValue = otpValue,
                                reason = reason,
                                sTime = "$serverTime",
                                cTime = "$serverTime",
                                totpVersion = secret.first,
                            ).body<PersonalTokenResponse>()
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        continue
                    }
                if (token.accessToken.isNotEmpty() && !token.isAnonymous) return@runCatching token
                guest = guest || token.isAnonymous
            }
            throw if (guest) SpotifyLoginExpired() else IllegalStateException("Spotify gave no token")
        }
}
