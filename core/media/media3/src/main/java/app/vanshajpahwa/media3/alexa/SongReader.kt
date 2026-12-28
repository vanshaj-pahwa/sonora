package app.vanshajpahwa.media3.alexa

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.job
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

/**
 * Reads a song in pieces and stays a few of them ahead of the listener, so a short gap in the
 * connection is not heard. Only the pieces around the current place stay in memory.
 */
internal class SongReader(
    private val bytes: SongBytes,
    scope: CoroutineScope,
) {
    val size: Long = bytes.size

    private val scope = CoroutineScope(scope.coroutineContext + SupervisorJob(scope.coroutineContext.job))
    private val atOnce = Semaphore(READS_AT_ONCE)
    private val pieces = LinkedHashMap<Int, Deferred<ByteArray>>(16, 0.75f, true)

    /** Loads the start before anyone asks for it. */
    fun warmUp() {
        if (size > 0) load(0)
    }

    suspend fun read(
        start: Long,
        length: Int,
    ): ByteArray {
        require(start >= 0 && length > 0 && start + length <= size) { "outside of the song" }
        val first = (start / PIECE_BYTES).toInt()
        val last = ((start + length - 1) / PIECE_BYTES).toInt()
        val needed = (first..last).map { load(it) }
        val result = ByteArray(length)
        needed.forEachIndexed { index, piece ->
            val pieceStart = (first + index) * PIECE_BYTES
            val from = maxOf(start, pieceStart)
            val data = piece.await()
            val until = minOf(start + length, pieceStart + data.size)
            data.copyInto(result, (from - start).toInt(), (from - pieceStart).toInt(), (until - pieceStart).toInt())
        }
        // After the piece that is waited for, so that one has the whole connection at the start.
        (last + 1..minOf(last + PIECES_AHEAD, lastPiece)).forEach { load(it) }
        return result
    }

    fun stop() = scope.cancel()

    private val lastPiece: Int get() = ((size - 1) / PIECE_BYTES).toInt()

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun load(piece: Int): Deferred<ByteArray> =
        synchronized(pieces) {
            // One that failed is asked for again, instead of failing for as long as it is kept.
            pieces[piece]?.takeUnless { it.isCompleted && it.getCompletionExceptionOrNull() != null } ?: run {
                val start = piece * PIECE_BYTES
                val loading = scope.async { atOnce.withPermit { bytes.read(start, minOf(PIECE_BYTES, size - start).toInt()) } }
                pieces[piece] = loading
                while (pieces.size > PIECES_KEPT) pieces.remove(pieces.keys.first())
                loading
            }
        }

    private companion object {
        const val PIECE_BYTES = 128L * 1024
        const val PIECES_AHEAD = 12
        const val PIECES_KEPT = 48
        const val READS_AT_ONCE = 4
    }
}

/** The songs that were asked for last, being prepared or ready to be read. */
internal class SongShelf(
    private val scope: CoroutineScope,
    private val open: suspend (id: String) -> SongBytes,
) {
    private val songs = LinkedHashMap<String, Deferred<SongReader>>(4, 0.75f, true)

    /** Starts to get a song ready, or gives the one that already is. */
    @OptIn(ExperimentalCoroutinesApi::class)
    fun prepare(id: String): Deferred<SongReader> =
        synchronized(songs) {
            songs[id]?.takeUnless { it.isCompleted && it.getCompletionExceptionOrNull() != null } ?: run {
                val opening = scope.async { SongReader(open(id), scope).also { it.warmUp() } }
                songs[id] = opening
                while (songs.size > SONGS_KEPT) songs.remove(songs.keys.first())?.let(::release)
                opening
            }
        }

    fun clear() =
        synchronized(songs) {
            songs.values.forEach(::release)
            songs.clear()
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun release(song: Deferred<SongReader>) {
        song.invokeOnCompletion { error -> if (error == null) song.getCompleted().stop() }
    }

    private companion object {
        // The one that plays, the one after it, and one that was just skipped.
        const val SONGS_KEPT = 3
    }
}
