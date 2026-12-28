package app.vanshajpahwa.media3.alexa

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger

class SongReaderTest {
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private val file = ByteArray(5_000_123) { (it * 31 % 251).toByte() }
    private val reads = AtomicInteger()

    private fun song(failFirst: Boolean = false) =
        object : SongBytes {
            override val size = file.size.toLong()

            override suspend fun read(
                start: Long,
                length: Int,
            ): ByteArray {
                if (reads.incrementAndGet() == 1 && failFirst) throw IOException("lost")
                return file.copyOfRange(start.toInt(), start.toInt() + length)
            }
        }

    @Test
    fun `the pieces make up the whole song`() =
        runBlocking {
            val reader = SongReader(song(), scope)
            val result = ByteArray(file.size)
            var at = 0
            while (at < file.size) {
                val length = minOf(262_144, file.size - at)
                reader.read(at.toLong(), length).copyInto(result, at)
                at += length
            }
            assertArrayEquals(file, result)
            assertEquals(39, reads.get())
        }

    @Test
    fun `any part can be read, also across two pieces and at the end`() =
        runBlocking {
            val reader = SongReader(song(), scope)
            for ((start, length) in listOf(0 to 1, 524_280 to 100, 1_048_575 to 2, file.size - 7 to 7)) {
                assertArrayEquals(file.copyOfRange(start, start + length), reader.read(start.toLong(), length))
            }
        }

    @Test
    fun `nothing else is loaded while the first piece is on its way`() =
        runBlocking {
            val gate = CompletableDeferred<Unit>()
            val slow =
                object : SongBytes {
                    override val size = file.size.toLong()

                    override suspend fun read(
                        start: Long,
                        length: Int,
                    ): ByteArray {
                        reads.incrementAndGet()
                        gate.await()
                        return ByteArray(length)
                    }
                }
            val reading = scope.async { SongReader(slow, scope).read(0, 1000) }
            delay(200)
            assertEquals(1, reads.get())
            gate.complete(Unit)
            assertEquals(1000, reading.await().size)
        }

    @Test
    fun `a piece that failed is loaded again`() =
        runBlocking {
            val reader = SongReader(song(failFirst = true), scope)
            assertTrue(runCatching { reader.read(0, 10) }.isFailure)
            assertArrayEquals(file.copyOfRange(0, 10), reader.read(0, 10))
        }

    @Test
    fun `a song is opened once, and again after it failed`() =
        runBlocking {
            val opened = AtomicInteger()
            val shelf =
                SongShelf(scope) {
                    if (opened.incrementAndGet() == 1) throw SongFailure(FailureReason.Offline)
                    song()
                }
            assertTrue(runCatching { shelf.prepare("a").await() }.isFailure)
            val reader = shelf.prepare("a").await()
            assertEquals(reader, shelf.prepare("a").await())
            assertEquals(2, opened.get())
        }
}
