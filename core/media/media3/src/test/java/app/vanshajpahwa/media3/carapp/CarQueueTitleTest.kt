package app.vanshajpahwa.media3.carapp

import org.junit.Assert.assertEquals
import org.junit.Test

class CarQueueTitleTest {
    @Test
    fun `a labelled name loses its label and quotes`() {
        assertEquals("First Light", plainQueueName("Album \"First Light\""))
        assertEquals("Road Trip", plainQueueName("Playlists \"Road Trip\""))
    }

    @Test
    fun `a radio keeps the word in lower case`() {
        assertEquals("First Light radio", plainQueueName("\"First Light\" Radio"))
    }

    @Test
    fun `a plain name is left as it is`() {
        assertEquals("Most played", plainQueueName("Most played"))
        assertEquals("Album", plainQueueName("Album"))
        assertEquals("The \"Best\" Songs", plainQueueName("The \"Best\" Songs"))
    }
}
