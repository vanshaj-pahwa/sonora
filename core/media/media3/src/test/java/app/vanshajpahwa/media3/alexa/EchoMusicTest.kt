package app.vanshajpahwa.media3.alexa

import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.data.model.searchResult.songs.Artist
import app.vanshajpahwa.domain.mediaservice.alexa.EchoChoice
import app.vanshajpahwa.domain.mediaservice.alexa.EchoQueue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

class EchoMusicTest {
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private val broken = mutableMapOf<String, FailureReason>()
    private var similar: (Track) -> List<Track> = { emptyList() }
    private var stored: EchoQueue? = null

    private fun id(n: Int) = "song%07d".format(n)

    private fun track(n: Int) =
        Track(null, listOf(Artist(null, "Singer")), null, null, true, false, null, null, "Song number $n", id(n), null, null, null, null)

    private fun tracks(range: IntRange) = range.map(::track)

    private fun music() =
        EchoMusic(
            scope = scope,
            shelf =
                SongShelf(scope) { id ->
                    broken[id]?.let { throw SongFailure(it) }
                    object : SongBytes {
                        override val size = 10L

                        override suspend fun read(
                            start: Long,
                            length: Int,
                        ) = ByteArray(length)
                    }
                },
            similar = { similar(it) },
            saved =
                object : EchoMusic.Saved {
                    override fun read() = stored

                    override fun write(queue: EchoQueue) {
                        stored = queue
                    }
                },
        )

    private suspend fun failsWith(
        reason: FailureReason,
        run: suspend () -> Unit,
    ) = try {
        run()
        fail("should not work")
    } catch (e: SongFailure) {
        assertEquals(reason, e.reason)
    }

    @Test
    fun `a song goes on with similar ones and never repeats`() =
        runBlocking {
            similar = { tracks(1..3) }
            val music = music()
            val start = music.start(EchoStart(tracks(1..1)))
            val heard = mutableListOf(start.song.videoId)
            repeat(2) { heard += music.move(start.queue, it, forward = true).song.videoId }
            assertEquals(listOf(id(1), id(2), id(3)), heard)
            failsWith(FailureReason.End) { music.move(start.queue, 2, forward = true) }
        }

    @Test
    fun `an album plays in its own order and then goes on`() =
        runBlocking {
            similar = { tracks(8..9) }
            val music = music()
            val start = music.start(EchoStart(tracks(1..3), from = "Album"))
            assertEquals(id(3), music.move(start.queue, 1, forward = true).song.videoId)
            assertEquals(id(8), music.move(start.queue, 2, forward = true).song.videoId)
            assertEquals(id(2), music.move(start.queue, 2, forward = false).song.videoId)
            failsWith(FailureReason.End) { music.move(start.queue, 0, forward = false) }
        }

    @Test
    fun `the rest of an artist comes before similar songs`() =
        runBlocking {
            similar = { tracks(20..21) }
            val list = CompletableDeferred<List<Track>>()
            val music = music()
            val start = music.start(EchoStart(tracks(1..1), rest = { list.await() }))
            list.complete(tracks(1..2))
            assertEquals(id(2), music.move(start.queue, 0, forward = true).song.videoId)
            assertEquals(id(20), music.move(start.queue, 1, forward = true).song.videoId)
        }

    @Test
    fun `songs that do not open are skipped, three at most`() =
        runBlocking {
            broken += listOf(2, 3).associate { id(it) to FailureReason.Unavailable }
            val start = music().start(EchoStart(tracks(1..6)))
            val next = music().move(start.queue, 0, forward = true)
            assertEquals(id(4) to 3, next.song.videoId to next.index)
            broken[id(4)] = FailureReason.Failed
            failsWith(FailureReason.Unavailable) { music().move(start.queue, 0, forward = true) }
            broken[id(5)] = FailureReason.Offline
            failsWith(FailureReason.Offline) { music().move(start.queue, 3, forward = true) }
        }

    @Test
    fun `a bot check is told, and any other trouble only ends the queue`() =
        runBlocking {
            var reason = FailureReason.BotCheck
            similar = { throw SongFailure(reason) }
            val music = music()
            val start = music.start(EchoStart(tracks(1..1)))
            failsWith(FailureReason.BotCheck) { music.move(start.queue, 0, forward = true) }
            reason = FailureReason.Failed
            failsWith(FailureReason.End) { music.move(start.queue, 0, forward = true) }
        }

    @Test
    fun `a tapped song follows the current one, or the one that was given already`() =
        runBlocking {
            val music = music()
            val start = music.start(EchoStart(tracks(1..6)))
            music.onPlaying(start.queue, 0)
            music.edit(EchoEdit(start.queue, 0) { playNext(it, 4) })
            assertEquals(id(5), music.move(start.queue, 0, forward = true).song.videoId)
            music.edit(EchoEdit(start.queue, 0) { playNext(it, 5) })
            assertEquals(id(5), music.move(start.queue, 0, forward = true).song.videoId)
            assertEquals(id(6), music.move(start.queue, 1, forward = true).song.videoId)
        }

    @Test
    fun `a choice follows the current song, and songs asked for earlier stay out`() =
        runBlocking {
            val slow = CompletableDeferred<Unit>()
            val music = music()
            val start =
                music.start(
                    EchoStart(tracks(1..2), rest = {
                        slow.await()
                        tracks(3..5)
                    }),
                )
            music.onPlaying(start.queue, 0)
            music.follow(EchoFollow(start.queue, 0, EchoChoice(tracks(10..13), index = 1, from = "Other")))
            slow.complete(Unit)
            val heard = mutableListOf<String>()
            repeat(3) { heard += music.move(start.queue, it, forward = true).song.videoId }
            assertEquals(listOf(id(11), id(12), id(13)), heard)
            similar = { tracks(20..20) }
            assertEquals(id(20), music.move(start.queue, 3, forward = true).song.videoId)
        }

    @Test
    fun `a change to an old queue does nothing`() =
        runBlocking {
            val music = music()
            val start = music.start(EchoStart(tracks(1..4)))
            music.edit(EchoEdit("old", 0) { playNext(it, 3) })
            assertEquals(id(2), music.move(start.queue, 0, forward = true).song.videoId)
        }

    @Test
    fun `an old queue is refused and the last one survives a restart`() =
        runBlocking {
            val first = music().start(EchoStart(tracks(1..3)))
            val afterRestart = music()
            assertEquals(id(2), afterRestart.move(first.queue, 0, forward = true).song.videoId)
            afterRestart.start(EchoStart(tracks(5..6)))
            failsWith(FailureReason.NotFound) { afterRestart.move(first.queue, 0, forward = true) }
        }

    @Test
    fun `loop starts again and shuffle keeps the place`() =
        runBlocking {
            val music = music()
            val start = music.start(EchoStart(tracks(1..4)))
            music.setLoop(start.queue, true)
            assertEquals(id(1), music.move(start.queue, 3, forward = true).song.videoId)
            music.setShuffle(start.queue, 1, true)
            assertEquals(id(1), music.move(start.queue, 1, forward = false).song.videoId)
            music.setShuffle(start.queue, 1, false)
            assertEquals(id(3), music.move(start.queue, 1, forward = true).song.videoId)
        }
}
