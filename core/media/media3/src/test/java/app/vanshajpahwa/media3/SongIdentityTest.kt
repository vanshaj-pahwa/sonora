package app.vanshajpahwa.media3

import app.vanshajpahwa.domain.utils.SongIdentity
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SongIdentityTest {
    private var nextId = 0

    private fun song(
        title: String,
        vararg artists: String,
        id: String = "id${nextId++}",
    ) = SongIdentity.of(id, title, artists.toList())

    private fun assertSame(
        first: SongIdentity,
        second: SongIdentity,
    ) {
        assertTrue(first.isSameSongAs(second))
        assertTrue(second.isSameSongAs(first))
    }

    private fun assertDifferent(
        first: SongIdentity,
        second: SongIdentity,
    ) {
        assertFalse(first.isSameSongAs(second))
        assertFalse(second.isSameSongAs(first))
    }

    @Test
    fun `the same id is the same song whatever it is called`() {
        assertSame(song("One", "A", id = "x"), song("Two", "B", id = "x"))
    }

    @Test
    fun `the video of a song is the song`() {
        val audio = song("First Light", "Ann Lee")
        assertSame(audio, song("First Light (Official Video)", "Ann Lee"))
        assertSame(audio, song("Ann Lee - First Light [Official Music Video]", "Ann Lee"))
        assertSame(audio, song("First Light | Official Audio | Some Label", "Ann Lee"))
        assertSame(audio, song("first light", "Ann Lee - Topic"))
        assertSame(audio, song("First Light (feat. Bo Ray)", "Ann Lee"))
        assertSame(song("First Light (feat. Bo Ray)", "Ann Lee"), song("First Light", "Ann Lee", "Bo Ray"))
    }

    @Test
    fun `other recordings and other artists stay apart`() {
        val audio = song("First Light", "Ann Lee")
        assertDifferent(audio, song("First Light", "Cy Dow"))
        assertDifferent(audio, song("First Light (Live)", "Ann Lee"))
        assertDifferent(audio, song("First Light (Slowed)", "Ann Lee"))
        assertDifferent(audio, song("First Light (Live) [Official Video]", "Ann Lee"))
        assertDifferent(audio, song("Second Light", "Ann Lee"))
        assertDifferent(song("Light (feat. Bo Ray)", "Ann Lee"), song("Light (feat. Cy Dow)", "Ann Lee"))
    }

    @Test
    fun `titles in other scripts are compared by their letters`() {
        assertSame(song("पहली रोशनी", "Ann Lee"), song("पहली रोशनी (Official Video)", "Ann Lee"))
        assertDifferent(song("पहली रोशनी", "Ann Lee"), song("दूसरी रोशनी", "Ann Lee"))
    }
}
