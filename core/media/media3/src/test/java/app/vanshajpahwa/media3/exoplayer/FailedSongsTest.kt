package app.vanshajpahwa.media3.exoplayer

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FailedSongsTest {
    private val songs = FailedSongs()

    private fun fails(
        wantsToPlay: Boolean = true,
        hasNext: Boolean = true,
        repeatsOne: Boolean = false,
        connectionLost: Boolean = false,
    ) = songs.shouldSkip(wantsToPlay, hasNext, repeatsOne, connectionLost)

    @Test
    fun stopsAtTheThirdFailureInARow() {
        assertTrue(fails())
        assertTrue(fails())
        assertFalse(fails())
    }

    @Test
    fun aSongThatPlaysStartsTheCountAgain() {
        fails()
        fails()
        songs.onPlayed()
        assertTrue(fails())
    }

    @Test
    fun startsAgainAfterStopping() {
        repeat(3) { fails() }
        assertTrue(fails())
    }

    @Test
    fun staysWhenSkippingWouldBeWrong() {
        assertFalse(fails(wantsToPlay = false))
        assertFalse(fails(hasNext = false))
        assertFalse(fails(repeatsOne = true))
        assertFalse(fails(connectionLost = true))
    }
}
