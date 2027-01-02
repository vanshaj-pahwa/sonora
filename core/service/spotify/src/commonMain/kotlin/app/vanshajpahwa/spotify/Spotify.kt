package app.vanshajpahwa.spotify

import app.vanshajpahwa.spotify.auth.SpotifyAuth
import app.vanshajpahwa.spotify.model.response.spotify.CanvasResponse
import app.vanshajpahwa.spotify.model.response.spotify.ClientTokenResponse
import app.vanshajpahwa.spotify.model.response.spotify.SpotifyLyricsResponse
import app.vanshajpahwa.spotify.model.response.spotify.search.SpotifySearchResponse
import io.ktor.client.call.body
import io.ktor.client.engine.ProxyBuilder
import io.ktor.client.engine.http
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import kotlinx.serialization.json.JsonObject

/** Spotify answered, but not with what was asked for. */
class SpotifyRefused(
    val status: Int,
    /** How many seconds it asks to be left alone, when it says so. */
    val retryAfter: Int? = null,
) : Exception("Spotify answered $status")

private fun HttpResponse.orRefuse(): HttpResponse {
    if (!status.isSuccess()) throw SpotifyRefused(status.value, headers[HttpHeaders.RetryAfter]?.toIntOrNull())
    return this
}

class Spotify {
    private val spotifyClient = SpotifyClient()
    private val spotifyAuth = SpotifyAuth(spotifyClient)

    /**
     * Remove proxy for client
     */
    fun removeProxy() {
        spotifyClient.proxy = null
    }

    /**
     * Set the proxy for client
     */
    fun setProxy(
        isHttp: Boolean,
        host: String,
        port: Int,
    ) {
        val verifiedHost =
            if (!host.contains("http")) {
                "http://$host"
            } else {
                host
            }
        runCatching {
            if (isHttp) ProxyBuilder.http("$verifiedHost:$port") else ProxyBuilder.socks(verifiedHost, port)
        }.onSuccess {
            spotifyClient.proxy = it
        }.onFailure {
            it.printStackTrace()
        }
    }

    /** Fails with [SpotifyLoginExpired] when Spotify no longer accepts the login. */
    suspend fun getPersonalTokenWithTotp(spdc: String) = spotifyAuth.refreshToken(spdc)

    suspend fun getClientToken() =
        runCatching {
            spotifyClient
                .getSpotifyClientToken()
                .orRefuse()
                .body<ClientTokenResponse>()
        }

    suspend fun searchSpotifyTrack(
        query: String,
        authToken: String,
        clientToken: String,
    ) = runCatching {
        spotifyClient
            .searchSpotifyTrack(query, authToken, clientToken)
            .orRefuse()
            .body<SpotifySearchResponse>()
    }

    suspend fun getSpotifyLyrics(
        trackId: String,
        token: String,
        clientToken: String,
    ) = runCatching {
        spotifyClient
            .getSpotifyLyrics(
                token = token,
                clientToken = clientToken,
                trackId,
            ).orRefuse()
            .body<SpotifyLyricsResponse>()
    }

    suspend fun getSpotifyCanvas(
        trackId: String,
        token: String,
        clientToken: String,
    ) = runCatching {
        spotifyClient.getSpotifyCanvas(trackId, token, clientToken).orRefuse().body<CanvasResponse>()
    }

    suspend fun askWebPlayer(
        operation: String,
        hash: String,
        variables: JsonObject,
        token: String,
        clientToken: String,
    ) = runCatching { spotifyClient.askWebPlayer(operation, hash, variables, token, clientToken).orRefuse().bodyAsText() }

    /** What a short link points at: its new address, or the page that holds it. */
    suspend fun getShortLinkTarget(address: String) =
        runCatching {
            val response = spotifyClient.getShortLink(address)
            response.headers[HttpHeaders.Location] ?: response.orRefuse().bodyAsText()
        }
}