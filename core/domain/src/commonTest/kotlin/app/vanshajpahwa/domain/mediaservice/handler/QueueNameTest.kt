package app.vanshajpahwa.domain.mediaservice.handler

import kotlin.test.Test
import kotlin.test.assertEquals

class QueueNameTest {
    @Test
    fun artistRadio() {
        assertEquals("Blue Harbour radio", queueName("\"Blue Harbour\" Radio", isRadio = true))
        assertEquals("Blue Harbour radio", queueName("Blue Harbour", isRadio = true))
        assertEquals("Blue Harbour radio", queueName("\"Blue Harbour Radio\" Radio", isRadio = true))
        assertEquals("Blue Harbour radio", queueName("Blue Harbour Radio radio", isRadio = true))
    }

    @Test
    fun songRadio() {
        assertEquals("First Light radio", queueName("\"First Light\" Radio", isRadio = true))
        assertEquals("The Best Days radio", queueName("\"The \"Best\" Days\" Radio", isRadio = true))
        assertEquals("First Light radio", queueName("\u201CFirst Light\u201D", isRadio = true))
    }

    @Test
    fun album() {
        assertEquals("First Light", queueName("Album \"First Light\""))
        assertEquals("Album", queueName("Album"))
    }

    @Test
    fun playlist() {
        assertEquals("Road Trip", queueName("Playlist \"Road Trip\""))
        assertEquals("Road Trip", queueName("Playlists \"Road Trip\""))
        assertEquals("Road Trip shuffle", queueName("\"Road Trip\" Shuffle", isRadio = true))
        assertEquals("The \"Best\" Songs", queueName("The \"Best\" Songs"))
        assertEquals("Morning Radio", queueName("Playlist \"Morning Radio\""))
    }

    @Test
    fun radioInTheMiddleOfTheName() {
        assertEquals("My Radio Days radio", queueName("\"My Radio Days\" Radio", isRadio = true))
        assertEquals("Radio Nights radio", queueName("Radio Nights", isRadio = true))
        assertEquals("My Radio Days", queueName("Album \"My Radio Days\""))
        assertEquals("Radiology radio", queueName("Radiology", isRadio = true))
    }

    @Test
    fun onlyAYouTubeRadioIsCalledOne() {
        val list = QueueData.Data(playlistName = "Speed dial", playlistType = PlaylistType.RADIO)
        assertEquals("Speed dial", list.withPlainName().playlistName)
        assertEquals("Speed dial radio", list.copy(playlistId = "RDAMVMabc").withPlainName().playlistName)
    }

    @Test
    fun emptyName() {
        assertEquals("", queueName(""))
        assertEquals("", queueName("  ", isRadio = true))
        assertEquals("", queueName("\"\" Radio", isRadio = true))
        assertEquals("", QueueData.Data(playlistName = null).withPlainName().titleFor("a"))
    }

    @Test
    fun cleaningTwiceChangesNothing() {
        val once = queueName("\"First Light\" Radio", isRadio = true)
        assertEquals(once, queueName(once, isRadio = true))
        assertEquals(once, queueName(once))
    }

    @Test
    fun songsTheQueueAddedItselfPlayAsARadio() {
        val album =
            QueueData
                .Data(playlistName = "Album \"First Light\"", sourceName = "First Light", autoAddedIds = setOf("b"))
                .withPlainName()
        assertEquals("First Light", album.titleFor("a"))
        assertEquals("First Light radio", album.titleFor("b"))
    }
}
