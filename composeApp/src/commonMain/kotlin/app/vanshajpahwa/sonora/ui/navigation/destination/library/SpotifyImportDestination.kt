package app.vanshajpahwa.sonora.ui.navigation.destination.library

import kotlinx.serialization.Serializable

/** Bringing playlists and albums in from Spotify. [link] may be a whole shared message. */
@Serializable
data class SpotifyImportDestination(
    val link: String? = null,
)
