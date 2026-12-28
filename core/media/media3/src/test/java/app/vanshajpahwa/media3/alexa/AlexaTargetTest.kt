package app.vanshajpahwa.media3.alexa

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AlexaTargetTest {
    @Test
    fun `an address may be pasted with everything around it`() {
        val host = "sonora-alexa.example.workers.dev"
        assertEquals(host, AlexaTarget.address(" https://Sonora-Alexa.example.workers.dev/alexa ", false))
        assertEquals(host, AlexaTarget.address(host, false))
        assertEquals("https://$host/phone", AlexaTarget(host, "").url)
    }

    @Test
    fun `other text is no address`() {
        listOf("", "sonora", "a b.dev", "http://", "-a.dev", "8.8.8.8").forEach { assertNull(it, AlexaTarget.address(it, false)) }
    }

    @Test
    fun `an address without encryption needs a test build`() {
        assertNull(AlexaTarget.address("10.0.2.2:8787", false))
        assertEquals("http://10.0.2.2:8787/phone", AlexaTarget(AlexaTarget.address("10.0.2.2:8787", true)!!, "").url)
    }

    @Test
    fun `a key is read the way it is typed`() {
        assertEquals("01234567891ABCDEFGHJ", AlexaTarget.key("o1234-56789 iabcd-efghj"))
        assertNull(AlexaTarget.key("01234-56789"))
        assertNull(AlexaTarget.key("U1234-56789-1ABCD-EFGHJ"))
    }

    @Test
    fun `only AAC in an MP4 passes for an Echo`() {
        val mp4 = "\u0000\u0000\u0000\u0018ftypdash....moov....mp4a"
        assertTrue(isAac(mp4.toByteArray(Charsets.ISO_8859_1)))
        assertFalse(isAac("\u001aE\u00df\u00a3....webm....A_OPUS".toByteArray(Charsets.ISO_8859_1)))
        assertFalse(isAac(mp4.replace("mp4a", "Opus").toByteArray(Charsets.ISO_8859_1)))
        assertFalse(isAac(ByteArray(0)))
    }
}
