package app.vanshajpahwa.domain.spotify

import app.vanshajpahwa.domain.data.model.browse.album.Track
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.Serializable

/** Looks songs up on YouTube Music. A failure means the search itself did not work. */
interface SongLookup {
    suspend fun songs(query: String): Result<List<Track>>

    suspend fun videos(query: String): Result<List<Track>>

    /** Saves the matching album to the library and gives back its id, or null when there is none. */
    suspend fun saveAlbum(album: SourceList): Result<String?>
}

/** Where found songs and the playlists made of them are kept. */
interface ImportLibrary {
    suspend fun keep(track: Track)

    /** Those of [videoIds] that are stored. */
    suspend fun stored(videoIds: List<String>): Set<String>

    suspend fun hasPlaylist(id: Long): Boolean

    /** Adds [videoIds] to the playlist [id], or to a new one when it is null. Gives back its id. */
    suspend fun addToPlaylist(
        id: Long?,
        list: SourceList,
        videoIds: List<String>,
    ): Long

    suspend fun load(): ImportMemory

    suspend fun save(memory: ImportMemory)
}

/** What is remembered between imports, so that one can go on later and nothing is looked up twice. */
@Serializable
data class ImportMemory(
    val lists: List<SourceList> = emptyList(),
    /** How many songs of [lists] have been looked at, counted over all of them. */
    val done: Int = 0,
    val missing: List<SourceSong> = emptyList(),
    /** The last album that was saved whole. */
    val albumId: String? = null,
    /** Spotify song to YouTube Music song. */
    val matches: Map<String, String> = emptyMap(),
    /** Spotify list to what was made of it. */
    val made: Map<String, Made> = emptyMap(),
) {
    @Serializable
    data class Made(
        val playlistId: Long,
        /** The songs that were brought in, including any that were removed from the playlist since. */
        val songs: List<String>,
    )

    val total: Int get() = lists.sumOf { it.songs.size }

    /** The same memory without the import it was made by. */
    fun cleared() = copy(lists = emptyList(), done = 0, missing = emptyList(), albumId = null)
}

/** A song that was just found, for showing it. */
data class FoundSong(
    val key: String,
    val title: String,
    val artist: String,
    val cover: String?,
)

data class ImportStatus(
    val title: String,
    val phase: Phase,
    val done: Int,
    val total: Int,
    val missing: List<SourceSong>,
    /** What was made last: a playlist of the listener's own, or a saved album. */
    val playlistId: Long? = null,
    val albumId: String? = null,
    /** The songs found last, newest at the end. */
    val latest: List<FoundSong> = emptyList(),
    /** The cover of the playlist or album itself. */
    val cover: String? = null,
) {
    enum class Phase {
        Running,

        /** Stopped by the listener, or cut off when the app was closed. */
        Paused,

        /** Searches stopped working. What was found is kept. */
        Stopped,
        Finished,
    }

    val found: Int get() = done - missing.size
}

/** Brings playlists and albums in, a few songs at a time, and keeps what it has when it is stopped. */
class SpotifyImporter(
    private val lookup: SongLookup,
    private val library: ImportLibrary,
    private val scope: CoroutineScope,
    private val pauseMs: Long = 400,
) {
    private val _status = MutableStateFlow<ImportStatus?>(null)
    val status: StateFlow<ImportStatus?> = _status.asStateFlow()

    private val turn = Mutex()
    private var job: Job? = null
    private val stopping = MutableStateFlow(false)

    fun start(lists: List<SourceList>) {
        val wanted = lists.filter { it.songs.isNotEmpty() }
        if (wanted.isEmpty()) return
        run { it.cleared().copy(lists = wanted) }
    }

    /** Goes on with an import that was paused, or cut off when the app was closed. */
    fun resume() {
        stopping.value = false
        if (job?.isActive != true) run { it }
    }

    /** Like [resume], and returns once the import has ended or stopped. */
    suspend fun finish() {
        resume()
        job?.join()
    }

    /** Shows an import from before the app was closed, without going on with it. */
    fun restore() {
        if (job?.isActive == true || _status.value != null) return
        scope.launch {
            turn.withLock {
                val memory = library.load()
                if (memory.lists.isEmpty() || _status.value != null) return@withLock
                Run(memory).show(memory.lists.last(), if (memory.done < memory.total) ImportStatus.Phase.Paused else ImportStatus.Phase.Finished)
            }
        }
    }

    fun pause() {
        stopping.value = true
    }

    fun dismiss() {
        val before = job
        before?.cancel()
        _status.value = null
        job = scope.launch { turn.withLock { library.save(library.load().cleared()) } }
    }

    private fun run(prepare: (ImportMemory) -> ImportMemory) {
        stopping.value = false
        job?.cancel()
        job =
            scope.launch {
                turn.withLock {
                    val memory = prepare(library.load())
                    if (memory.lists.isNotEmpty()) Run(memory).go()
                }
            }
    }

    private inner class Run(
        private var memory: ImportMemory,
    ) {
        private val total = memory.total
        private var failuresInARow = 0
        private var latest = emptyList<FoundSong>()

        suspend fun go() {
            // A playlist that was deleted is made again in full.
            memory = memory.copy(made = memory.made.filterValues { library.hasPlaylist(it.playlistId) })
            var start = 0
            for (list in memory.lists) {
                val end = start + list.songs.size
                if (memory.done < end) {
                    show(list, ImportStatus.Phase.Running)
                    val whole = list.isAlbum && memory.done == start && saveWholeAlbum(list)
                    if (!whole && !songBySong(list, start)) {
                        show(list, if (stopping.value) ImportStatus.Phase.Paused else ImportStatus.Phase.Stopped)
                        return
                    }
                    memory = memory.copy(done = end)
                    library.save(memory)
                }
                start = end
            }
            show(memory.lists.last(), ImportStatus.Phase.Finished)
        }

        private suspend fun saveWholeAlbum(list: SourceList): Boolean {
            val id = lookup.saveAlbum(list).getOrNull() ?: return false
            memory = memory.copy(albumId = id)
            return true
        }

        /** False when the searches stopped working and the rest has to wait. */
        private suspend fun songBySong(
            list: SourceList,
            start: Int,
        ): Boolean {
            val before = memory.made[list.id]?.songs.orEmpty().toSet()
            var sinceSave = 0
            while (memory.done < start + list.songs.size) {
                if (stopping.value) {
                    put(list, start)
                    return false
                }
                val group = list.songs.drop(memory.done - start).take(AT_ONCE)
                val results = lookUp(group.filter { it.key !in before })
                val failed = results.count { it.value.isFailure }
                failuresInARow = if (failed == 0) 0 else failuresInARow + failed
                if (failed > 0) {
                    if (failuresInARow >= STOP_AFTER_FAILURES) {
                        put(list, start)
                        return false
                    }
                    // Tried again in a moment, so a short gap in the connection costs no song.
                    delay(pauseMs * failuresInARow * failuresInARow)
                    continue
                }
                memory =
                    memory.copy(
                        done = memory.done + group.size,
                        missing = memory.missing + results.filter { it.value.getOrNull() == null }.keys,
                        matches = memory.matches + results.mapNotNull { (song, match) -> match.getOrNull()?.let { song.key to it.id } },
                    )
                latest = (latest + results.mapNotNull { (song, match) -> match.getOrNull()?.track?.toFound(song) }).takeLast(LATEST)
                show(list, ImportStatus.Phase.Running)
                sinceSave += group.size
                if (sinceSave >= SAVE_EVERY) {
                    put(list, start)
                    sinceSave = 0
                }
            }
            put(list, start)
            return true
        }

        private suspend fun lookUp(songs: List<SourceSong>): Map<SourceSong, Result<Match?>> {
            if (songs.isEmpty()) return emptyMap()
            val known = library.stored(songs.mapNotNull { memory.matches[it.key] })
            val results =
                coroutineScope {
                    songs
                        .map { song ->
                            async {
                                val match = memory.matches[song.key]?.takeIf { it in known }
                                song to if (match != null) Result.success(Match(match)) else find(song)
                            }
                        }.awaitAll()
                }
            if (songs.any { memory.matches[it.key] !in known }) delay(pauseMs)
            return results.toMap()
        }

        private suspend fun find(song: SourceSong): Result<Match?> {
            val query = listOfNotNull(song.title, song.artists.firstOrNull()).joinToString(" ")
            val wanted = song.recording()
            for (search in listOf(lookup::songs, lookup::videos)) {
                val tracks = search(query).getOrElse { return Result.failure(it) }
                val at = wanted.findIn(tracks.map { Recording(it.title, it.artists.orEmpty().map { by -> by.name }, it.durationSeconds ?: 0) })
                if (at != null) {
                    library.keep(tracks[at])
                    return Result.success(Match(tracks[at].videoId, tracks[at]))
                }
            }
            return Result.success(null)
        }

        private fun Track.toFound(song: SourceSong) =
            FoundSong(song.key, song.title, song.artists.joinToString(", "), thumbnails?.lastOrNull()?.url)

        /** Puts the songs found so far in the playlist, leaving out those that were put there before. */
        private suspend fun put(
            list: SourceList,
            start: Int,
        ) {
            val made = memory.made[list.id]
            val before = made?.songs.orEmpty().toSet()
            val new =
                list.songs
                    .take(memory.done - start)
                    .filter { it.key !in before && it.key in memory.matches }
                    .distinctBy { it.key }
            if (new.isNotEmpty()) {
                val id = library.addToPlaylist(made?.playlistId, list, new.map { memory.matches.getValue(it.key) })
                memory = memory.copy(made = memory.made + (list.id to ImportMemory.Made(id, before.toList() + new.map { it.key })))
            }
            library.save(memory)
        }

        fun show(
            list: SourceList,
            phase: ImportStatus.Phase,
        ) {
            _status.value =
                ImportStatus(
                    title = list.title,
                    phase = phase,
                    done = memory.done,
                    total = total,
                    missing = memory.missing,
                    playlistId = memory.made[list.id]?.playlistId,
                    albumId = memory.albumId,
                    latest = latest,
                    cover = list.cover,
                )
        }
    }

    /** [track] is missing for a song that was found by an earlier import. */
    private class Match(
        val id: String,
        val track: Track? = null,
    )

    private companion object {
        /** How many found songs the page can show at once. */
        const val LATEST = 5

        /** YouTube Music slows down whoever asks for much at once. */
        const val AT_ONCE = 2
        const val SAVE_EVERY = 20
        const val STOP_AFTER_FAILURES = 6
    }
}
