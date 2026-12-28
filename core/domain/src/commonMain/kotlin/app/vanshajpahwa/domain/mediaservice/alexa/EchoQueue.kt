package app.vanshajpahwa.domain.mediaservice.alexa

import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.utils.identity
import app.vanshajpahwa.domain.utils.withoutRepeatsOf
import kotlinx.serialization.Serializable
import kotlin.random.Random

/** A song that follows on the Echo. */
data class EchoNext(
    val song: Track,
    val place: Int,
    val canMove: Boolean,
    /** Whether a moved song follows the current one, or the one that waits on the Echo already. */
    val isRightAfter: Boolean,
)

/** Songs that were picked on the phone for the Echo, to be played from [index] on. */
data class EchoChoice(
    val songs: List<Track>,
    val index: Int = 0,
    val from: String? = null,
    val cover: String? = null,
)

data class EchoOrder(
    val isShuffled: Boolean = false,
    val isLooping: Boolean = false,
)

/** When a choice starts. The phone cannot start the Echo, so a silent one has to be asked. */
enum class EchoTurn { AfterThisSong, AfterNextSong, WhenAsked }

/**
 * What an Echo plays, one song after the other. The Echo says where it is in it, so nothing up to
 * that place ever changes.
 */
@Serializable
data class EchoQueue(
    val name: String,
    val from: String? = null,
    val songs: List<Track>,
    /** The ids in the order of the album or playlist, for when shuffle is turned off. */
    val natural: List<String> = songs.map { it.videoId },
    val isShuffled: Boolean = false,
    val isLooping: Boolean = false,
    /** The last place the Echo was given. Its song can already wait there, so it stays where it is. */
    val given: Int = 0,
    /** Where the next added song goes, so that several of them stay in the order they were added. */
    val addTo: Int = 0,
) {
    private fun free(index: Int) = maxOf(index, given) + 1

    /** The place after [index], or null when more songs are needed first. */
    fun after(index: Int): Int? =
        when {
            index + 1 in songs.indices -> index + 1
            isLooping && songs.isNotEmpty() -> 0
            else -> null
        }

    /** What comes after [index]. A queue that loops goes on with its first song. */
    fun coming(index: Int): List<EchoNext> {
        val free = free(index)
        val places = (index + 1..songs.lastIndex) + if (isLooping) (0..minOf(index, songs.lastIndex)) else IntRange.EMPTY
        return places.map { EchoNext(songs[it], it, canMove = it >= free, isRightAfter = free == index + 1) }
    }

    /** Moves the song at [place] to the first place that the Echo has not been given yet. */
    fun playNext(
        index: Int,
        place: Int,
    ): EchoQueue = move(index, place, free(index))

    /** Moves a song. Both places have to be behind what the Echo has been given. */
    fun move(
        index: Int,
        from: Int,
        to: Int,
    ): EchoQueue {
        val places = free(index)..songs.lastIndex
        if (from !in places || to !in places) return this
        val add = addTo - (if (from < addTo) 1 else 0)
        return copy(
            songs = songs.toMutableList().apply { add(to, removeAt(from)) },
            addTo = if (to < add) add + 1 else add,
        )
    }

    fun without(
        index: Int,
        place: Int,
    ): EchoQueue {
        if (place !in free(index)..songs.lastIndex) return this
        val id = songs[place].videoId
        return copy(
            songs = songs.filterIndexed { at, _ -> at != place },
            natural = natural - id,
            addTo = if (place < addTo) addTo - 1 else addTo,
        )
    }

    /** Puts a removed song back, as near to its old place as the Echo allows. */
    fun with(
        index: Int,
        place: Int,
        song: Track,
    ): EchoQueue {
        val at = place.coerceIn(minOf(free(index), songs.size), songs.size)
        return copy(
            songs = songs.toMutableList().apply { add(at, song) },
            natural = natural + song.videoId,
            addTo = if (at < addTo) addTo + 1 else addTo,
        )
    }

    /** Adds songs behind the ones that were added before, and ahead of the rest. */
    fun add(
        index: Int,
        tracks: List<Track>,
    ): EchoQueue {
        val at = maxOf(free(index), addTo).coerceAtMost(songs.size)
        return copy(
            songs = songs.toMutableList().apply { addAll(at, tracks) },
            natural = natural + tracks.map { it.videoId },
            addTo = at + tracks.size,
        )
    }

    /** Leaves only what the Echo has been given. Repeating that would keep similar songs away. */
    fun cleared(index: Int): EchoQueue {
        val kept = songs.take(free(index))
        return copy(songs = kept, natural = kept.map { it.videoId }, isLooping = false, addTo = 0)
    }

    /** Like [shuffled], for a change on the phone, which cannot take a waiting song back. */
    fun shuffledBehindGiven(
        index: Int,
        on: Boolean,
        random: Random = Random.Default,
    ): EchoQueue = shuffled(maxOf(index, given), on, random)

    /** Puts [tracks] in the place of everything the Echo has not been given yet. */
    fun followedBy(
        index: Int,
        tracks: List<Track>,
        from: String?,
    ): EchoQueue {
        val kept = songs.take(maxOf(index, given) + 1)
        val all = kept + tracks
        return copy(from = from, songs = all, natural = all.map { it.videoId }, isShuffled = false, isLooping = false, addTo = 0)
    }

    /** The Echo plays [index]. The song after it can be waiting there already. */
    fun playing(index: Int): EchoQueue = if (given == index + 1) this else copy(given = index)

    fun before(index: Int): Int? =
        when {
            index - 1 in songs.indices -> index - 1
            isLooping && songs.isNotEmpty() -> songs.lastIndex
            else -> null
        }

    fun shuffled(
        index: Int,
        on: Boolean,
        random: Random = Random.Default,
    ): EchoQueue {
        val played = songs.take(index + 1)
        val coming = songs.drop(index + 1)
        val places = natural.withIndex().associate { (place, id) -> id to place }
        val order = if (on) coming.shuffled(random) else coming.sortedBy { places[it.videoId] ?: Int.MAX_VALUE }
        return copy(songs = played + order, isShuffled = on, given = index, addTo = 0)
    }

    /** The rest of the album or playlist the queue was made from, repeats included. */
    fun withRest(tracks: List<Track>): EchoQueue {
        val known = songs.map { it.videoId }.toSet()
        val rest = tracks.filter { it.videoId !in known }
        return copy(
            songs = songs + if (isShuffled) rest.shuffled() else rest,
            natural = natural + rest.map { it.videoId },
        )
    }

    /** Similar songs, without any that the queue already has in one upload or another. */
    fun withSimilar(tracks: List<Track>): EchoQueue {
        val fresh = tracks.withoutRepeatsOf(songs.map { it.identity() })
        return copy(songs = songs + fresh, natural = natural + fresh.map { it.videoId })
    }
}
