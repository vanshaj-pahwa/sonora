package app.vanshajpahwa.media3.service.download

import android.content.Context
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.data.model.metadata.Lyrics
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.mediaservice.handler.NetworkKind
import app.vanshajpahwa.domain.repository.LyricsCanvasRepository
import app.vanshajpahwa.domain.repository.SongRepository
import app.vanshajpahwa.domain.utils.Resource
import app.vanshajpahwa.domain.utils.toLyricsEntity
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.media3.utils.NetworkWatcher
import app.vanshajpahwa.media3.utils.SavedCovers
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File

/** Saves the cover and the lyrics of a downloaded song, so both show without a connection. */
internal class SongExtras(
    private val context: Context,
    private val scope: CoroutineScope,
    private val songs: SongRepository,
    private val lyrics: LyricsCanvasRepository,
    private val settings: DataStoreManager,
    private val network: NetworkWatcher,
) {
    private val _pending = MutableStateFlow<Set<String>>(emptySet())

    /** Songs whose cover and lyrics are on the way. */
    val pending: StateFlow<Set<String>> = _pending

    private val slots = Semaphore(PARALLEL)
    private val listLock = Mutex()

    // A song without lyrics anywhere is noted too, or it would be asked for on every start.
    private val lyricsChecked = File(context.filesDir, "lyrics_checked")

    fun save(videoId: String) {
        if (videoId in _pending.value) return
        _pending.update { it + videoId }
        scope.launch {
            try {
                slots.withPermit { withTimeoutOrNull(TIMEOUT_MS) { saveNow(videoId) } }
            } finally {
                _pending.update { it - videoId }
            }
        }
    }

    private suspend fun saveNow(videoId: String) {
        val song = songs.getSongById(videoId).firstOrNull() ?: return
        song.thumbnails?.let { SavedCovers.save(context, it) }
        saveLyrics(song)
    }

    private suspend fun saveLyrics(song: SongEntity) {
        val videoId = song.videoId
        val found = lyrics.getSavedLyrics(videoId).firstOrNull() != null || findLyrics(song)?.let { lyrics.insertLyrics(it.toLyricsEntity(videoId)) } != null
        if (found || network.kind.value != NetworkKind.None) {
            listLock.withLock { if (videoId !in checkedLyrics()) lyricsChecked.appendText("$videoId\n") }
        }
    }

    private suspend fun findLyrics(song: SongEntity): Lyrics? {
        val artist = song.artistName?.firstOrNull { !it.contains("Various Artists") }.orEmpty()
        val seconds = song.durationSeconds.takeIf { it > 0 }
        val sonora: suspend () -> Lyrics? = { lyrics.getSonoraLyrics(song.videoId).found() }
        val lrclib: suspend () -> Lyrics? = { lyrics.getLrclibLyricsData(artist, song.title, seconds).found() }
        val better: suspend () -> Lyrics? = { lyrics.getBetterLyrics(artist, song.title, seconds).found() }
        val order =
            when (settings.lyricsProvider.first()) {
                DataStoreManager.LRCLIB -> listOf(lrclib, sonora)
                DataStoreManager.BETTER_LYRICS -> listOf(better, sonora, lrclib)
                else -> listOf(sonora, lrclib)
            }
        return order.firstNotNullOfOrNull { it() }
    }

    private suspend fun Flow<Resource<Lyrics>>.found(): Lyrics? =
        runCatching { firstOrNull { it is Resource.Success || it is Resource.Error }?.data }
            .onFailure { Logger.w("SongExtras", "lyrics: ${it.message}") }
            .getOrNull()
            ?.takeIf { !it.lines.isNullOrEmpty() }

    private fun checkedLyrics(): Set<String> = if (lyricsChecked.exists()) lyricsChecked.readLines().toSet() else emptySet()

    /** Fills in downloads that have no cover or lyrics yet, without using mobile data. */
    suspend fun fillIn() {
        network.kind.first { it == NetworkKind.Unmetered }
        val downloaded = songs.getDownloadedSongs().firstOrNull().orEmpty()
        val checked = checkedLyrics()
        downloaded.forEach { song ->
            val coverMissing = song.thumbnails?.let { it.startsWith("http") && SavedCovers.find(context, it) == null } == true
            if (coverMissing || song.videoId !in checked) {
                save(song.videoId)
                pending.first { song.videoId !in it }
                delay(PAUSE_MS)
            }
        }
    }

    suspend fun deleteUnusedCovers() {
        val used = songs.getDownloadedSongs().firstOrNull().orEmpty().mapNotNull { it.thumbnails }
        SavedCovers.keepOnly(context, used)
    }

    private companion object {
        const val PARALLEL = 4
        const val TIMEOUT_MS = 25_000L
        const val PAUSE_MS = 300L
    }
}
