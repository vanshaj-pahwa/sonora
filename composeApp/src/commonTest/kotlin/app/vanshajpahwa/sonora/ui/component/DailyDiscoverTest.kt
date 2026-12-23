package app.vanshajpahwa.sonora.ui.component

import app.vanshajpahwa.domain.data.model.home.Content
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DailyDiscoverTest {
    private fun content(
        videoId: String? = null,
        playlistId: String? = null,
        browseId: String? = null,
    ) = Content(
        album = null,
        artists = null,
        description = null,
        isExplicit = null,
        playlistId = playlistId,
        browseId = browseId,
        thumbnails = emptyList(),
        title = "item",
        videoId = videoId,
        views = null,
    )

    @Test
    fun shelfIsRecognisedByHeadingWhateverItHolds() {
        assertTrue(isDailyDiscoverShelf("Daily discover"))
        assertTrue(isDailyDiscoverShelf("Your DAILY DISCOVER mix"))
        assertFalse(isDailyDiscoverShelf("Quick picks"))
    }

    @Test
    fun songsPlayRatherThanOpen() {
        assertNull(discoverTarget(content(videoId = "v", playlistId = "p", browseId = "b")))
    }

    @Test
    fun playlistOpensPlaylistEvenWithBrowseId() {
        assertEquals(DiscoverTarget.Playlist("RDp"), discoverTarget(content(playlistId = "RDp", browseId = "VLRDp")))
    }

    @Test
    fun channelBrowseIdOpensArtist() {
        assertEquals(DiscoverTarget.Artist("UCabc"), discoverTarget(content(browseId = "UCabc")))
    }

    @Test
    fun otherBrowseIdOpensAlbum() {
        assertEquals(DiscoverTarget.Album("MPREb_x"), discoverTarget(content(browseId = "MPREb_x")))
    }

    @Test
    fun itemWithNothingToOpenIsIgnored() {
        assertNull(discoverTarget(content(playlistId = "", browseId = "")))
    }
}
