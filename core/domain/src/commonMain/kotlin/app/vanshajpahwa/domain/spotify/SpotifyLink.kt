package app.vanshajpahwa.domain.spotify

import kotlinx.serialization.Serializable

/** Something on Spotify that can be brought into Sonora. */
data class SpotifyLink(
    val kind: Kind,
    /** The id on Spotify. For [Kind.SHORT] the whole address, as it only leads to the real one. */
    val id: String,
) {
    enum class Kind { PLAYLIST, ALBUM, LIKED, SHORT }

    companion object {
        /** The first link in [text], which may be a bare link or a whole shared message. */
        fun find(text: String): SpotifyLink? {
            PAGE.find(text)?.let { return SpotifyLink(kindOf(it.groupValues[1]), it.groupValues[2]) }
            URI.find(text)?.let { return SpotifyLink(kindOf(it.groupValues[1]), it.groupValues[2]) }
            if (LIKED_SONGS.containsMatchIn(text)) return LIKED
            return SHARED.find(text)?.let { SpotifyLink(Kind.SHORT, "https://" + it.value) }
        }

        val LIKED = SpotifyLink(Kind.LIKED, "liked")

        private fun kindOf(word: String) = if (word == "album") Kind.ALBUM else Kind.PLAYLIST

        private val PAGE =
            Regex("""(?<![\w.-])open\.spotify\.com/(?:intl-[a-z-]+/)?(?:embed/)?(?:user/[^/\s]+/)?(playlist|album)/([A-Za-z0-9]{22})""")
        private val URI = Regex("""spotify:(?:user:[^:\s]+:)?(playlist|album):([A-Za-z0-9]{22})""")
        private val LIKED_SONGS = Regex("""(?<![\w.-])open\.spotify\.com/(?:intl-[a-z-]+/)?collection/tracks""")
        private val SHARED = Regex("""(?<![\w.-])(?:spotify\.link|spotify\.app\.link)/[A-Za-z0-9]+""")
    }
}

/** One song of a playlist or album, named the way Spotify names it. */
@Serializable
data class SourceSong(
    val key: String,
    val title: String,
    val artists: List<String>,
    val seconds: Int = 0,
    val cover: String? = null,
) {
    fun recording() = Recording(title, artists, seconds)
}

/** A playlist or album as it is on Spotify, before any of it is looked up. */
@Serializable
data class SourceList(
    val id: String,
    val title: String,
    val songs: List<SourceSong>,
    val cover: String? = null,
    val isAlbum: Boolean = false,
    /** Who an album is by. */
    val by: String? = null,
)
