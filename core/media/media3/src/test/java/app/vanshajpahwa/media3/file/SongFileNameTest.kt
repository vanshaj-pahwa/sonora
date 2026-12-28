package app.vanshajpahwa.media3.file

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SongFileNameTest {
    @Test
    fun `names the file after the artist and the title`() {
        assertEquals("Queen - Bohemian Rhapsody.m4a", SongFileName.of("Queen", "Bohemian Rhapsody"))
        assertEquals("Queen - Live Aid.m4a", SongFileName.of("Queen", "Queen - Live Aid"))
        assertEquals("Intro.m4a", SongFileName.of(null, "Intro"))
    }

    @Test
    fun `leaves out what a file name cannot hold`() {
        assertEquals("AC DC - What s Next.m4a", SongFileName.of("AC/DC", "What:s  Next?"))
        assertEquals("Song.m4a", SongFileName.of("", "..."))
    }

    @Test
    fun `cuts a long name between letters`() {
        val name = SongFileName.of("लता मंगेशकर", "क".repeat(200))
        assertTrue(name.encodeToByteArray().size <= 205)
        assertTrue(name.endsWith("क.m4a"))
        assertTrue('\uFFFD' !in name)
    }
}
