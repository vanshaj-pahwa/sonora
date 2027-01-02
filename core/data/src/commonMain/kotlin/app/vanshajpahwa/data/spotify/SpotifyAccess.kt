package app.vanshajpahwa.data.spotify

import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.spotify.Recording
import app.vanshajpahwa.domain.spotify.SpotifyLogin
import app.vanshajpahwa.domain.spotify.SpotifyPages
import app.vanshajpahwa.domain.spotify.findAllIn
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.spotify.Spotify
import app.vanshajpahwa.spotify.SpotifyRefused
import app.vanshajpahwa.spotify.auth.SpotifyLoginExpired
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class SpotifyTokens(
    val personal: String,
    val client: String,
)

/** Nobody is logged in to Spotify, or the login has expired. */
internal class SpotifyNeedsLogin : Exception("Not logged in to Spotify")

/** The one place that turns the stored Spotify login into tokens, shared by Canvas, lyrics and links. */
@OptIn(ExperimentalTime::class, ExperimentalCoroutinesApi::class)
internal class SpotifyAccess(
    private val spotify: Spotify,
    private val settings: DataStoreManager,
) {
    private val refreshing = Mutex()

    /** The login that was refused. A new login is a new value, so it is tried again by itself. */
    val login: Flow<SpotifyLogin> =
        combine(settings.spdc, settings.getString(EXPIRED_LOGIN)) { login, expired ->
            when {
                login.isEmpty() -> SpotifyLogin.None
                expired == login.hashCode().toString() -> SpotifyLogin.Expired
                else -> SpotifyLogin.Active
            }
        }

    /** The login the name was read for, and the name. Kept in memory only. */
    private var known: Pair<String, String>? = null

    /** The name on the account, or null while it is not known. */
    val account: Flow<String?> =
        login.distinctUntilChanged().transformLatest { state ->
            val key = settings.spdc.first()
            emit(known?.takeIf { state == SpotifyLogin.Active && it.first == key }?.second)
            if (state != SpotifyLogin.Active || known?.first == key) return@transformLatest
            try {
                val name = withTokens { SpotifyPages.accountName(spotify.ask(Question.Account, it)) } ?: return@transformLatest
                known = key to name
                emit(name)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.w(TAG, "Account name was not read: ${e::class.simpleName}")
            }
        }

    /** Runs [block] with working tokens, and once more with new ones if Spotify turns the first down. */
    suspend fun <T> withTokens(block: suspend (SpotifyTokens) -> T): T {
        val tokens = tokens(refused = null)
        return try {
            block(tokens)
        } catch (e: SpotifyRefused) {
            if (e.status != UNAUTHORIZED) throw e
            block(tokens(refused = tokens.personal))
        }
    }

    private suspend fun tokens(refused: String?): SpotifyTokens =
        refreshing.withLock {
            if (login.first() != SpotifyLogin.Active) throw SpotifyNeedsLogin()
            val now = Clock.System.now().toEpochMilliseconds()
            val personal = settings.spotifyPersonalToken.first()
            val client = settings.spotifyClientToken.first()
            val valid =
                personal.isNotEmpty() && personal != refused && client.isNotEmpty() &&
                    settings.spotifyPersonalTokenExpires.first() > now + MARGIN_MS &&
                    settings.spotifyClientTokenExpires.first() > now + MARGIN_MS
            if (valid) SpotifyTokens(personal, client) else refresh(now)
        }

    private suspend fun refresh(now: Long): SpotifyTokens {
        val login = settings.spdc.first()
        val personal =
            spotify.getPersonalTokenWithTotp(login).getOrElse {
                if (it !is SpotifyLoginExpired) throw it
                settings.putString(EXPIRED_LOGIN, login.hashCode().toString())
                throw SpotifyNeedsLogin()
            }
        val client = spotify.getClientToken().getOrThrow().grantedToken
        settings.setSpotifyPersonalToken(personal.accessToken)
        settings.setSpotifyPersonalTokenExpires(personal.accessTokenExpirationTimestampMs)
        settings.setSpotifyClientToken(client.token)
        settings.setSpotifyClientTokenExpires(now + client.expiresAfterSeconds * 1000L)
        return SpotifyTokens(personal.accessToken, client.token)
    }

    /** The id of [wanted] on Spotify, or null when Spotify does not have that very recording. */
    suspend fun find(
        wanted: Recording,
        tokens: SpotifyTokens,
    ): String? = findAll(wanted, tokens).firstOrNull()

    /** The ids of every release of [wanted] that the search gave, the best match first. */
    suspend fun findAll(
        wanted: Recording,
        tokens: SpotifyTokens,
    ): List<String> {
        val query = listOfNotNull(wanted.title, wanted.artists.firstOrNull()).joinToString(" ")
        val answer = spotify.searchSpotifyTrack(query, tokens.personal, tokens.client).getOrThrow()
        val found = checkNotNull(answer.data) { "Spotify search gave no answer" }.searchV2.tracksV2?.items.orEmpty().mapNotNull { it.item?.data }
        val places =
            wanted.findAllIn(
                found.map { track ->
                    Recording(
                        title = track.name.orEmpty(),
                        artists = track.artists?.items.orEmpty().mapNotNull { it.profile?.name },
                        seconds = ((track.duration?.totalMilliseconds ?: 0) + 500) / 1000,
                    )
                },
            )
        return places.mapNotNull { found[it].id }.distinct()
    }

    private companion object {
        /** Holds a hash only, so that no second copy of the login is kept. */
        const val EXPIRED_LOGIN = "spotify_expired_login"
        const val TAG = "SpotifyAccess"
        const val MARGIN_MS = 60_000L
        const val UNAUTHORIZED = 401
    }
}
