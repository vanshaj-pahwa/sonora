package app.vanshajpahwa.media3.alexa

import app.vanshajpahwa.domain.data.model.streams.AacStream
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test

class YouTubeBytesTest {
    private var lookups = 0
    private var now = 0L

    /** A server that answers with zeros at the addresses in [good] and refuses all others. */
    private fun server(good: Set<Int>) =
        OkHttpClient
            .Builder()
            .addInterceptor { chain ->
                val request = chain.request()
                val isGood = request.url.pathSegments.last().toInt() in good
                val (from, to) = request.header("Range")!!.removePrefix("bytes=").split('-').map { it.toInt() }
                Response
                    .Builder()
                    .request(request)
                    .protocol(Protocol.HTTP_1_1)
                    .code(if (isGood) 206 else 403)
                    .message("")
                    .header("Content-Range", "bytes $from-$to/$SIZE")
                    .body((if (isGood) ByteArray(to - from + 1) else ByteArray(0)).toResponseBody())
                    .build()
            }.build()

    private suspend fun song(
        good: Set<Int>,
        size: Long? = SIZE,
    ) = YouTubeBytes.of(server(good), clock = { now }) { AacStream.Found("https://example.com/${++lookups}", size) }

    private suspend fun YouTubeBytes.failure(): FailureReason? =
        try {
            read(0, 10)
            null
        } catch (e: SongFailure) {
            e.reason
        }

    @Test
    fun `a refused address is renewed`() =
        runBlocking {
            assertEquals(10, song(good = setOf(3)).read(0, 10).size)
            assertEquals(3, lookups)
        }

    @Test
    fun `it gives up and does not look the song up again with every piece`() =
        runBlocking {
            val song = song(good = emptySet())
            repeat(5) { assertEquals(FailureReason.Unavailable, song.failure()) }
            assertEquals(3, lookups)
        }

    @Test
    fun `a song that was given up is tried again later`() =
        runBlocking {
            val song = song(good = setOf(4))
            assertEquals(FailureReason.Unavailable, song.failure())
            now += 60_000
            assertEquals(null, song.failure())
        }

    @Test
    fun `an address may be refused many times in a long song when each new one works`() =
        runBlocking {
            val good = mutableSetOf(1)
            val song = song(good)
            repeat(6) {
                assertEquals(null, song.failure())
                good.clear()
                good += lookups + 1
            }
            assertEquals(6, lookups)
        }

    @Test
    fun `an address without a size is renewed as well`() =
        runBlocking {
            assertEquals(SIZE, song(good = setOf(2), size = null).size)
            assertEquals(2, lookups)
        }

    private companion object {
        const val SIZE = 1_000L
    }
}
