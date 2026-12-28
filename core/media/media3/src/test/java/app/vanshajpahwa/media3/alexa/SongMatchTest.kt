package app.vanshajpahwa.media3.alexa

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SongMatchTest {
    private val songs =
        listOf(
            SongMatch.Song("1", "Kesariya (From \"Brahmastra\")", listOf("Pritam", "Arijit Singh")),
            SongMatch.Song("2", "Tum Hi Ho Bandhu", listOf("Neeraj Shridhar")),
            SongMatch.Song("3", "Don’t Stop Me Now - Remastered 2011", listOf("Queen")),
            SongMatch.Song("4", "Hello", listOf("Lionel Richie")),
            SongMatch.Song("5", "Hello", listOf("Adele")),
            SongMatch.Song("6", "केसरिया", listOf("अरिजीत सिंह")),
            SongMatch.Song("7", "Ilzaam", listOf("Jassi Gill")),
        )

    private fun isRelated(
        query: String,
        vararg titles: String,
    ) = SongMatch.choose(query, titles.map { SongMatch.Song("x", it, listOf("Hariharan")) }) != null

    @Test
    fun `the top result wins when it has the name`() {
        val covers =
            listOf(
                SongMatch.Song("1", "Pasoori", listOf("Dev Aditya")),
                SongMatch.Song("2", "Pasoori", listOf("Kriti Records")),
            )
        val video = SongMatch.Song("3", "Pasoori", listOf("Shae Gill", "Ali Sethi"))
        assertEquals("3", SongMatch.choose("pasoori", covers, video)?.id)
        // The song itself is taken over its video.
        val song = SongMatch.Song("4", "Pasoori", listOf("Ali Sethi"))
        assertEquals("4", SongMatch.choose("pasoori", covers + song, video)?.id)
        // A top result with another name is left out.
        val other = SongMatch.Song("5", "Dame Tu Cosita", listOf("El Chombo"))
        assertEquals("1", SongMatch.choose("pasoori", covers, other)?.id)
        assertNull(SongMatch.choose("blorptang", covers, other))
    }

    @Test
    fun `a band named like the song does not win over the first result`() {
        val soundtrack = SongMatch.Song("a", "Brahmastra (Original Motion Picture Soundtrack)", listOf("Pritam"))
        val band = SongMatch.Song("b", "Brahmastra", listOf("Brahmastra"))
        assertEquals(soundtrack, SongMatch.find("brahmastra", listOf(soundtrack, band)))
        assertEquals(listOf(soundtrack, band), SongMatch.named("brahmastra", listOf(soundtrack, band)))
        assertEquals(listOf(soundtrack), SongMatch.named("brahmastra by pritam", listOf(band, soundtrack)))
    }

    @Test
    fun `a playlist is found by a name that is nearly right`() {
        val names = listOf("Gym", "Road trip", "Punjabi hits")
        assertEquals("Road trip", SongMatch.closest("roadtrip", names) { it })
        assertEquals("Punjabi hits", SongMatch.closest("panjabi hits", names) { it })
        assertNull(SongMatch.closest("sad songs", names) { it })
        assertNull(SongMatch.closest("gym", emptyList<String>()) { it })
    }

    @Test
    fun `the song with the name wins over a first result with another name`() {
        val results =
            listOf(
                SongMatch.Song("1", "Afreen Afreen", listOf("Rahat Fateh Ali Khan"), "Coke Studio"),
                SongMatch.Song("2", "Pasoori Nu", listOf("Arijit Singh")),
                SongMatch.Song("3", "Pasoori", listOf("Shae Gill", "Ali Sethi")),
            )
        assertEquals("3", SongMatch.choose("pasoori", results)?.id)
        assertEquals("2", SongMatch.choose("pasuri new version", results)?.id)
        assertEquals("1", SongMatch.choose("coke studio", results)?.id)
        assertNull(SongMatch.choose("blorptang", results))
    }

    @Test
    fun `results that share nothing with the words are not the song`() {
        assertFalse(isRelated("qwxzv blorptang nonexistent zzkk", "Shree Hanuman Chalisa", "Perfect"))
        assertFalse(isRelated("kesariya"))
    }

    @Test
    fun `results may be spelled differently or be in another script`() {
        assertTrue(isRelated("kesaria tera", "Kesariya"))
        assertTrue(isRelated("chaiya chaiya", "Chaiyya Chaiyya"))
        assertTrue(isRelated("kesariya", "केसरिया"))
        assertTrue(isRelated("केसरिया", "Kesariya"))
        assertTrue(isRelated("something by hariharan", "Tu Hi Re"))
        assertTrue(isRelated("black bird", "Blackbird"))
        assertTrue(isRelated("dj", "Turn Down for What"))
    }

    private fun find(query: String) = SongMatch.find(query, songs)?.id

    @Test
    fun `finds a song by its name with or without the artist`() {
        assertEquals("1", find("kesariya"))
        assertEquals("1", find("Kesariya by Arijit Singh"))
        assertEquals("3", find("don't stop me now"))
        assertEquals("6", find("केसरिया"))
    }

    @Test
    fun `the artist decides between two songs with one name`() {
        assertEquals("5", find("hello by adele"))
        assertEquals("4", find("hello lionel richie"))
    }

    @Test
    fun `an artist may be heard slightly wrong`() {
        assertEquals("7", find("ilzam by jassie gill"))
    }

    @Test
    fun `another song is not taken for the one that was asked for`() {
        assertNull(find("tum hi ho"))
        assertNull(find("kesariya dance mix"))
        assertNull(find("hello by coldplay"))
        assertNull(find("queen"))
        assertNull(find(""))
    }
}
