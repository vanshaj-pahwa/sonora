package app.vanshajpahwa.media3

import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import app.vanshajpahwa.media3.service.mediasourcefactory.ConnectionRetryPolicy
import app.vanshajpahwa.media3.service.mediasourcefactory.NoConnectionException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.FileNotFoundException
import java.io.IOException

@UnstableApi
class ConnectionRetryPolicyTest {
    @Test
    fun `a failed lookup without internet is a lost connection`() {
        assertTrue(ConnectionRetryPolicy.isConnectionLost(NoConnectionException("a")))
        assertTrue(ConnectionRetryPolicy.isConnectionLost(IOException(NoConnectionException("a"))))
    }

    @Test
    fun `a song that cannot be played is not`() {
        assertFalse(ConnectionRetryPolicy.isConnectionLost(IOException("Failed to resolve stream URL")))
        assertFalse(ConnectionRetryPolicy.isConnectionLost(FileNotFoundException()))
        assertFalse(ConnectionRetryPolicy.isConnectionLost(null))
    }

    @Test
    fun `it keeps trying for about half an hour and then stops`() {
        val waited = (1..360).sumOf { ConnectionRetryPolicy.retryDelayMs(it) }
        assertTrue(waited in 25 * 60_000L..35 * 60_000L)
        assertEquals(C.TIME_UNSET, ConnectionRetryPolicy.retryDelayMs(361))
    }
}
