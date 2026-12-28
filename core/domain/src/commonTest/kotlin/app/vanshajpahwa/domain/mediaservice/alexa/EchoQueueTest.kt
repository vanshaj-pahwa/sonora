package app.vanshajpahwa.domain.mediaservice.alexa

import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.data.model.searchResult.songs.Artist
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class EchoQueueTest {
    private fun track(
        id: String,
        title: String = "Song $id",
    ) = Track(null, listOf(Artist(null, "Singer")), null, null, true, false, null, null, title, id, null, null, null, null)

    private val album = EchoQueue("q", "Album", List(6) { track("$it") })

    private fun EchoQueue.ids() = songs.map { it.videoId }

    @Test
    fun `it moves one song at a time and ends`() {
        assertEquals(1, album.after(0))
        assertNull(album.after(5))
        assertEquals(4, album.before(5))
        assertNull(album.before(0))
    }

    @Test
    fun `a looping queue has no end`() {
        val loop = album.copy(isLooping = true)
        assertEquals(0, loop.after(5))
        assertEquals(5, loop.before(0))
    }

    @Test
    fun `shuffle keeps what was played and comes undone`() {
        val shuffled = album.shuffled(2, on = true, Random(1))
        assertEquals(listOf("0", "1", "2"), shuffled.ids().take(3))
        assertEquals(setOf("3", "4", "5"), shuffled.ids().drop(3).toSet())
        assertEquals(album.ids(), shuffled.shuffled(2, on = false).ids())
    }

    @Test
    fun `what comes next starts again only in a loop`() {
        fun EchoQueue.next(index: Int) = coming(index).map { it.song.videoId }
        assertEquals(listOf("4", "5"), album.next(3))
        assertEquals(emptyList(), album.next(5))
        val loop = album.copy(isLooping = true)
        assertEquals(listOf("5", "0", "1", "2", "3", "4"), loop.next(4))
        // A song that was played cannot move, or the place of the current one would change.
        assertEquals(listOf(true, false, false, false, false, false), loop.coming(4).map { it.canMove })
    }

    @Test
    fun `a chosen album takes the place of what follows`() {
        val other = listOf(track("a"), track("b"))
        assertEquals(listOf("0", "1", "a", "b"), album.playing(1).followedBy(1, other, "Other").ids())
        // The song that waits on the Echo already stays before it.
        assertEquals(listOf("0", "1", "2", "a", "b"), album.copy(given = 2).followedBy(1, other, "Other").ids())
        val shuffled = album.shuffled(1, on = true).followedBy(1, other, "Other")
        assertEquals(shuffled.ids(), shuffled.shuffled(1, on = false).ids())
    }

    @Test
    fun `a chosen song plays next`() {
        assertEquals(listOf("0", "1", "4", "2", "3", "5"), album.playing(1).playNext(1, 4).ids())
        assertEquals(listOf("0", "1", "5", "4", "2", "3"), album.playing(1).playNext(1, 4).playNext(1, 5).ids())
        for (place in listOf(-1, 0, 1, 6)) assertEquals(album.ids(), album.playing(1).playNext(1, place).ids())
    }

    @Test
    fun `a chosen song never takes the place of one that waits on the Echo`() {
        val waiting = album.playing(1).copy(given = 2)
        assertEquals(listOf("0", "1", "2", "4", "3", "5"), waiting.playing(1).playNext(1, 4).ids())
        assertEquals(listOf(false, true, true, true), waiting.coming(1).map { it.canMove })
        assertEquals(false, waiting.coming(1).first().isRightAfter)
        assertEquals(listOf("0", "1", "2", "4", "3", "5"), waiting.playing(2).playNext(2, 4).ids())
        // Shuffle takes the waiting song back.
        assertEquals(1, waiting.shuffled(1, on = true).given)
    }

    @Test
    fun `a song is moved, removed and put back, never ahead of one that waits on the Echo`() {
        val queue = album.copy(given = 2)
        assertEquals(listOf("0", "1", "2", "4", "5", "3"), queue.move(1, 3, 5).ids())
        assertEquals(listOf("0", "1", "2", "5", "3", "4"), queue.move(1, 5, 3).ids())
        for ((from, to) in listOf(2 to 4, 4 to 2, 4 to 6, 1 to 3)) assertEquals(album.ids(), queue.move(1, from, to).ids())
        assertEquals(listOf("0", "1", "2", "4", "5"), queue.without(1, 3).ids())
        assertEquals(album.ids(), queue.without(1, 3).with(1, 3, track("3")).ids())
        assertEquals(album.ids(), queue.without(1, 2).ids())
        assertEquals(listOf("0", "1", "2"), queue.cleared(1).ids())
        assertEquals(false, queue.copy(isLooping = true).cleared(1).isLooping)
        // A removed song stays away when shuffle is turned off.
        assertEquals(listOf("0", "1", "2", "4", "5"), queue.without(1, 3).shuffledBehindGiven(1, on = false).ids())
    }

    @Test
    fun `added songs keep their order and come before the rest`() {
        val queue = album.playing(1).add(1, listOf(track("a"))).add(1, listOf(track("b"), track("c")))
        assertEquals(listOf("0", "1", "a", "b", "c", "2", "3", "4", "5"), queue.ids())
        assertEquals(listOf("0", "1", "b", "c", "d", "2", "3", "4", "5"), queue.without(1, 2).add(1, listOf(track("d"))).ids())
        assertEquals(listOf("0", "1", "b", "c", "2", "a", "3", "4", "5"), queue.move(1, 2, 5).ids())
        assertEquals("x", album.playing(5).add(5, listOf(track("x"))).ids().last())
    }

    @Test
    fun `shuffle on the phone leaves the waiting song where it is`() {
        val queue = album.copy(given = 2).shuffledBehindGiven(1, on = true, Random(3))
        assertEquals(listOf("0", "1", "2"), queue.ids().take(3))
        assertEquals(2, queue.given)
        assertEquals(album.ids(), queue.shuffledBehindGiven(1, on = false).ids())
    }

    @Test
    fun `the rest of an artist is added once`() {
        val more = album.withRest(listOf(track("5"), track("6")))
        assertEquals(List(7) { "$it" }, more.ids())
        assertEquals(more.ids(), more.shuffled(0, on = true, Random(3)).shuffled(0, on = false).ids())
    }

    @Test
    fun `similar songs never repeat one that was in the queue`() {
        val sameSongAsVideo = track("video", title = "Song 3 (Official Video)")
        assertEquals(album.ids() + "new", album.withSimilar(listOf(track("2"), sameSongAsVideo, track("new"), track("new"))).ids())
    }

    @Test
    fun `the place in the song is counted while it plays`() {
        val song = EchoPlaying("t", "a", null, lengthMs = 200_000, positionMs = 10_000, isPlaying = true, heardAt = 1_000)
        assertEquals(15_000, song.positionAt(6_000))
        assertEquals(200_000, song.positionAt(900_000))
        assertEquals(10_000, song.copy(isPlaying = false).positionAt(6_000))
        assertEquals(250_000, song.trustedFor(1_000))
        assertEquals(1_800_000, song.copy(isPlaying = false).trustedFor(1_000))
    }
}
