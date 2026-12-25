package app.vanshajpahwa.sonora.ui.navigation.destination.list

import kotlinx.serialization.Serializable

/**
 * A browsable catalog page.
 *
 * [type] is one of [ALBUMS], [PODCASTS] or [NEW_RELEASES]. What each shows depends on whether the
 * user is signed in: their own recommendations when YouTube personalises the response, and new or
 * popular content when it does not. Albums and New releases read the same response; Albums adds the
 * user's own albums and leaves the music videos out.
 */
@Serializable
data class CatalogDestination(
    val type: String,
) {
    companion object {
        const val ALBUMS = "albums"
        const val PODCASTS = "podcasts"
        const val NEW_RELEASES = "new_releases"
    }
}
