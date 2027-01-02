package app.vanshajpahwa.domain.utils

import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.data.model.searchResult.songs.Artist
import app.vanshajpahwa.domain.data.model.searchResult.songs.Thumbnail
import kotlin.test.Test
import kotlin.test.assertEquals

class SpeedDialTest {
    private fun song(
        id: String,
        title: String = "Title $id",
        artist: String = "Artist",
    ) = Track(
        album = null,
        artists = listOf(Artist(null, artist)),
        duration = "3:00",
        durationSeconds = 180,
        isAvailable = true,
        isExplicit = false,
        likeStatus = null,
        thumbnails = listOf(Thumbnail(120, "https://example.com/$id", 120)),
        title = title,
        videoId = id,
        videoType = null,
        category = null,
        feedbackTokens = null,
        resultType = null,
    )

    private fun fill(
        own: List<Track>,
        account: List<Track>,
        size: Int = 5,
    ) = fillSpeedDial(own.map { it.toSongEntity() }, account, size).map { it.videoId }

    @Test
    fun emptyPhoneShowsTheAccountSongs() {
        assertEquals(listOf("a", "b"), fill(emptyList(), listOf(song("a"), song("b"))))
    }

    @Test
    fun phoneSongsComeFirstAndOnlyEmptyPlacesAreFilled() {
        assertEquals(listOf("p", "q", "a"), fill(listOf(song("p"), song("q")), listOf(song("a"), song("b")), size = 3))
    }

    @Test
    fun aFullPhoneLeavesNoPlaceForTheAccount() {
        assertEquals(listOf("p", "q"), fill(listOf(song("p"), song("q")), listOf(song("a")), size = 2))
    }

    @Test
    fun noSongIsShownTwice() {
        val own = listOf(song("p", title = "Yellow"))
        val account = listOf(song("p"), song("v", title = "Yellow (Official Video)"), song("a"), song("a"), song("b"))
        assertEquals(listOf("p", "a", "b"), fill(own, account))
    }

    @Test
    fun eachNewPhoneSongPushesOutTheLastAccountSong() {
        val account = listOf(song("a"), song("b"), song("c"))
        assertEquals(listOf("a", "b", "c"), fill(emptyList(), account, size = 3))
        assertEquals(listOf("p", "a", "b"), fill(listOf(song("p")), account, size = 3))
        assertEquals(listOf("p", "q", "a"), fill(listOf(song("p"), song("q")), account, size = 3))
    }
}
