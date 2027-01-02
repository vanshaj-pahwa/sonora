package app.vanshajpahwa.domain.spotify

import kotlinx.coroutines.flow.Flow

enum class SpotifyLogin { None, Active, Expired }

/** What the listener's own Spotify login can open. */
interface SpotifyLibrary {
    val login: Flow<SpotifyLogin>

    /** The name on the account that is logged in, or null while it is not known. */
    val account: Flow<String?>

    /** Liked songs have no name of their own, so they get [likedSongs]. */
    suspend fun read(
        link: SpotifyLink,
        likedSongs: String,
    ): LinkAnswer
}

sealed interface LinkAnswer {
    data class Found(
        val list: SourceList,
    ) : LinkAnswer

    /** Nobody is logged in, or the login has expired. */
    data object NeedsLogin : LinkAnswer

    /** Private, deleted, empty, or no playlist or album at all. */
    data object NotFound : LinkAnswer

    /** Spotify asks for a pause. */
    data object Busy : LinkAnswer

    data object NoAnswer : LinkAnswer
}

/** The stored setting that keeps Canvas videos off mobile data. */
const val SPOTIFY_CANVAS_WIFI_ONLY = "spotify_canvas_wifi_only"
