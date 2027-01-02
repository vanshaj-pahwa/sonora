package app.vanshajpahwa.domain.spotify

import kotlin.test.Test
import kotlin.test.assertEquals

class RecordingTest {
    private fun song(
        title: String,
        artist: String,
        seconds: Int = 0,
    ) = Recording(title, listOf(artist), seconds)

    private fun find(
        wanted: Recording,
        vararg found: Recording,
    ) = wanted.findIn(found.toList())

    @Test
    fun picksTheOriginalAndNotAVersionOfIt() {
        val wanted = song("Told You So", "Martin Garrix", 187)
        assertEquals(1, find(wanted, song("Told You So (Brooks Remix)", "Martin Garrix", 186), song("Told You So", "Martin Garrix", 188)))
        assertEquals(null, find(wanted, song("Told You So (Live)", "Martin Garrix", 187)))
        assertEquals(null, find(wanted, song("Told You So - Slowed + Reverb", "Martin Garrix")))
        assertEquals(0, find(song("Told You So - Brooks Remix", "Martin Garrix"), song("Told You So (Brooks Remix)", "Martin Garrix")))
        assertEquals(null, find(song("Told You So - Brooks Remix", "Martin Garrix"), song("Told You So (Other Remix)", "Martin Garrix")))
    }

    @Test
    fun anotherArtistOrLengthIsAnotherSong() {
        assertEquals(null, find(song("One More Time", "Daft Punk", 320), song("One More Time", "Someone Else", 320)))
        assertEquals(null, find(song("One More Time", "Daft Punk", 320), song("One More Time", "Daft Punk", 326)))
        assertEquals(0, find(song("One More Time", "Daft Punk"), song("One More Time", "Daft Punk", 320)))
    }

    @Test
    fun filmAndRemasterNotesDoNotMatter() {
        assertEquals(0, find(song("Kesariya (From \"Brahmastra\")", "Pritam", 268), song("Kesariya", "Pritam", 268)))
        assertEquals(0, find(song("Let It Be - Remastered 2009", "The Beatles", 243), song("Let It Be", "The Beatles", 243)))
        assertEquals(0, find(song("Tum Hi Ho", "Arijit Singh", 262), song("Tum Hi Ho | Aashiqui 2 | Arijit Singh", "T-Series", 262)))
        assertEquals(0, find(song("Excuses (feat. Gurinder Gill)", "AP Dhillon", 176), song("Excuses", "AP Dhillon, Gurinder Gill", 177)))
    }

    @Test
    fun notesAfterABarTellVersionsApart() {
        val wanted = song("Kesariya", "Pritam")
        val violin = song("Kesariya - Brahmastra | Violin Version | Ranbir Kapoor | Pritam", "Music Factory", 78)
        assertEquals(null, find(wanted, violin))
        assertEquals(1, find(wanted, violin, song("Kesariya (From \"Brahmastra\")", "Pritam", 268)))
    }

    @Test
    fun aCreditedArtistWinsOverOneNamedInTheTitle() {
        val upload = song("Tum Hi Ho | Aashiqui 2 | Arijit Singh", "T-Series", 262)
        assertEquals(1, find(song("Tum Hi Ho", "Arijit Singh"), upload, song("Tum Hi Ho", "Arijit Singh", 262)))
    }

    @Test
    fun karaokeCopiesAreNotTheSong() {
        val copy = song("Levitating (Made Popular By Dua Lipa ft. DaBaby) [Vocal Version] (feat. DaBaby)", "Party Tyme Karaoke", 203)
        assertEquals(null, find(song("Levitating", "Dua Lipa", 203), copy))
        assertEquals(1, find(song("Levitating", "Dua Lipa", 203), copy, song("Levitating", "Dua Lipa", 204)))
        assertEquals(null, find(song("Levitating", "Dua Lipa", 203), song("Levitating (Originally Performed by Dua Lipa)", "The Dua Lipa Cover Band", 203)))
    }

    @Test
    fun everyReleaseIsFoundWithTheBestFirst() {
        val found =
            listOf(
                song("Levitating (Live)", "Dua Lipa", 204),
                song("Levitating (feat. DaBaby)", "Dua Lipa", 203),
                song("Levitating", "Someone Else", 203),
                song("Levitating", "Dua Lipa", 203),
            )
        assertEquals(listOf(1, 3), song("Levitating", "Dua Lipa", 204).findAllIn(found))
    }

    @Test
    fun lofiChannelsAreNotTheSong() {
        val upload = Recording("Kesariya - VIBIE, Arijit Singh, Pritam (Lyrics) | 7clouds Hindi", listOf("Arijit Singh", "VIBIE", "Pritam", "Bollywood Lofi"), 241)
        assertEquals(null, find(song("Kesariya", "Pritam"), upload))
    }

    @Test
    fun uploadsNamedAfterTheArtistAreRead() {
        assertEquals(0, find(song("Softly", "Karan Aujla", 155), song("Karan Aujla - Softly (Official Video)", "Karan Aujla", 156)))
    }

    @Test
    fun longerTitleNeedsTheSameLength() {
        assertEquals(0, find(song("Paradise", "Coldplay", 278), song("Paradise Lost and Found", "Coldplay", 278)))
        assertEquals(null, find(song("Paradise", "Coldplay", 278), song("Paradise Lost and Found", "Coldplay", 281)))
        assertEquals(null, find(song("Paradise", "Coldplay"), song("Paradise Lost and Found", "Coldplay")))
    }

    @Test
    fun wordsThatAreAlsoVersionsStayInTheName() {
        assertEquals(0, find(song("Live Forever", "Oasis", 276), song("Live Forever", "Oasis", 276)))
        assertEquals(0, find(song("Dancing With a Stranger", "Sam Smith", 171), song("Dancing With A Stranger", "Sam Smith", 171)))
    }
}
