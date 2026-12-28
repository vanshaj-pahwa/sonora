package app.vanshajpahwa.media3.alexa

import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.mediaservice.alexa.EchoChoice
import app.vanshajpahwa.domain.mediaservice.alexa.EchoQueue
import app.vanshajpahwa.logger.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import java.util.UUID

/** Where a new queue starts, and how it goes on. */
internal class EchoStart(
    val songs: List<Track>,
    val index: Int = 0,
    val from: String? = null,
    val positionMs: Long = 0,
    /** The rest of the album, artist or playlist, when that takes longer than Alexa waits. */
    val rest: (suspend () -> List<Track>)? = null,
)

/** One place in the queue, to be played now. */
internal class EchoPlace(
    val queue: String,
    val index: Int,
    val song: Track,
    val from: String?,
    val positionMs: Long = 0,
)

/** A change to what follows, made on the phone while the Echo played [index]. */
internal class EchoEdit(
    val queue: String,
    val index: Int,
    val change: EchoQueue.(index: Int) -> EchoQueue,
)

/** The songs of [choice] are to follow what the Echo plays at [index]. */
internal class EchoFollow(
    val queue: String,
    val index: Int,
    val choice: EchoChoice,
)

/**
 * The queue of the Echo. It is not the queue of the phone, and nothing here touches the phone's
 * player.
 */
internal class EchoMusic(
    private val scope: CoroutineScope,
    private val shelf: SongShelf,
    private val similar: suspend (Track) -> List<Track>,
    private val saved: Saved,
) {
    interface Saved {
        fun read(): EchoQueue?

        fun write(queue: EchoQueue)
    }

    private val changes = Mutex()
    private var current: EchoQueue? = null
    private var isRead = false
    private var filling: Pair<String, Deferred<Unit>>? = null
    private var gettingReady: Job? = null

    // Songs that are still on their way belong to what was asked for before the last choice.
    private var choices = 0

    suspend fun start(start: EchoStart): EchoPlace {
        val songs = start.songs.filter(::canPlay)
        val first = start.songs.getOrNull(start.index)?.let(songs::indexOf)?.takeIf { it >= 0 } ?: 0
        val song = songs.getOrNull(first) ?: throw SongFailure(FailureReason.NotFound)
        val queue = EchoQueue(UUID.randomUUID().toString().take(8), start.from, songs, given = first)
        change(queue.name) { queue }
        shelf.prepare(song.videoId)
        if (start.rest != null) fill(queue.name, EchoQueue::withRest) { start.rest.invoke() }
        return EchoPlace(queue.name, first, song, start.from, start.positionMs)
    }

    /** The next or previous song that can be played. Gives up after a few that cannot. */
    suspend fun move(
        name: String,
        index: Int,
        forward: Boolean,
    ): EchoPlace {
        var at = index
        repeat(TRIES) {
            val queue = known(name)
            val place = (if (forward) queue.after(at) ?: more(name).after(at) else queue.before(at)) ?: throw SongFailure(FailureReason.End)
            lateinit var song: Track
            change(name) {
                val latest = known(name)
                song = latest.songs[place]
                latest.copy(given = place)
            }
            if (opens(song)) return EchoPlace(name, place, song, queue.from)
            Logger.w(TAG, "skipped a song that does not open")
            at = place
        }
        throw SongFailure(FailureReason.Unavailable)
    }

    suspend fun setShuffle(
        name: String,
        index: Int,
        on: Boolean,
    ) = change(name) { known(name).shuffled(index, on) }

    suspend fun setLoop(
        name: String,
        on: Boolean,
    ) = change(name) { known(name).copy(isLooping = on) }

    suspend fun edit(edit: EchoEdit) {
        try {
            change(edit.queue) { edit.change(known(edit.queue), edit.index) }
            prepareNext(edit.queue, edit.index)
        } catch (e: SongFailure) {
            Logger.w(TAG, "not changed: ${e.message}")
        }
    }

    suspend fun follow(follow: EchoFollow) {
        val songs = follow.choice.songs.drop(follow.choice.index).filter(::canPlay)
        if (songs.isEmpty()) return
        try {
            change(follow.queue) {
                choices++
                known(follow.queue).followedBy(follow.index, songs, follow.choice.from)
            }
            prepareNext(follow.queue, follow.index)
        } catch (e: SongFailure) {
            Logger.w(TAG, "not chosen: ${e.message}")
        }
    }

    /** The Echo plays this place, so the one after it is made ready while there is time. */
    suspend fun onPlaying(
        name: String,
        index: Int,
    ) {
        try {
            change(name) { known(name).playing(index) }
        } catch (e: SongFailure) {
            return
        }
        prepareNext(name, index)
    }

    private fun prepareNext(
        name: String,
        index: Int,
    ) {
        gettingReady?.cancel()
        gettingReady =
            scope.launch {
                // The song that is starting needs the connection first.
                delay(HEAD_START_MS)
                runCatching {
                    val queue = known(name)
                    val coming = if (queue.isLooping || queue.songs.lastIndex - index >= FEW) queue else more(name)
                    coming.after(index)?.let { shelf.prepare(coming.songs[it].videoId).await() }
                }.onFailure { if (it is CancellationException) throw it else Logger.w(TAG, "next song is not ready: ${it.message}") }
            }
    }

    private suspend fun opens(song: Track): Boolean =
        try {
            // Slow is not broken: the Echo waits longer for the sound than Alexa for an answer.
            withTimeoutOrNull(OPEN_WAIT_MS) { shelf.prepare(song.videoId).await() }
            true
        } catch (e: SongFailure) {
            if (e.reason == FailureReason.Offline || e.reason == FailureReason.BotCheck) throw e
            false
        }

    /** The queue with similar songs added, once the rest of what was asked for is in it. */
    private suspend fun more(name: String): EchoQueue {
        val size = known(name).songs.size
        filling?.takeIf { it.first == name }?.second?.join()
        val queue = known(name)
        if (queue.songs.size > size) return queue
        fill(name, EchoQueue::withSimilar) {
            queue.songs
                .takeLast(SEEDS)
                .reversed()
                .firstNotNullOfOrNull { seed ->
                    similar(seed).takeIf { queue.withSimilar(it).songs.size > queue.songs.size }
                }.orEmpty()
        }.await()
        return known(name)
    }

    private fun fill(
        name: String,
        add: EchoQueue.(List<Track>) -> EchoQueue,
        load: suspend () -> List<Track>,
    ): Deferred<Unit> {
        val asked = choices
        val job =
            scope.async {
                try {
                    val tracks = load().filter(::canPlay)
                    if (tracks.isNotEmpty()) change(name) { if (choices == asked) known(name).add(tracks) else known(name) }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // The user has to see this one. Anything else only ends the queue.
                    if ((e as? SongFailure)?.reason == FailureReason.BotCheck) throw e
                    Logger.w(TAG, "no more songs: ${e.message}")
                }
            }
        filling = name to job
        return job
    }

    private fun canPlay(track: Track): Boolean = SongFinder.YOUTUBE_ID.matches(track.videoId)

    private fun known(name: String): EchoQueue {
        if (!isRead) {
            isRead = true
            if (current == null) current = saved.read()
        }
        return current?.takeIf { it.name == name } ?: throw SongFailure(FailureReason.NotFound)
    }

    private suspend fun change(
        name: String,
        make: () -> EchoQueue,
    ) = changes.withLock {
        val queue = make()
        check(queue.name == name)
        current = queue
        isRead = true
        saved.write(queue)
    }

    private companion object {
        const val TRIES = 3
        const val SEEDS = 3
        const val FEW = 3
        const val HEAD_START_MS = 6_000L
        const val OPEN_WAIT_MS = 1_500L
    }
}
