package app.vanshajpahwa.sonora.viewModel

import androidx.lifecycle.viewModelScope
import app.vanshajpahwa.domain.spotify.ImportStatus
import app.vanshajpahwa.domain.spotify.LinkAnswer
import app.vanshajpahwa.domain.spotify.SourceList
import app.vanshajpahwa.domain.spotify.SpotifyDataFile
import app.vanshajpahwa.domain.spotify.SpotifyImporter
import app.vanshajpahwa.domain.spotify.SpotifyLibrary
import app.vanshajpahwa.domain.spotify.SpotifyLink
import app.vanshajpahwa.domain.spotify.SpotifyLogin
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.spotify_liked_songs
import app.vanshajpahwa.sonora.viewModel.base.BaseViewModel
import com.mohamedrejeb.calf.core.PlatformContext
import com.mohamedrejeb.calf.io.KmpFile
import com.mohamedrejeb.calf.io.readByteArray
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.zip.ZipInputStream

enum class ImportProblem { NotALink, NotFound, NeedsLogin, Busy, NoAnswer, BadFile }

data class ImportPick(
    val looking: Boolean = false,
    val problem: ImportProblem? = null,
    /** What was found and waits for a yes. A data file may hold many playlists. */
    val found: List<SourceList> = emptyList(),
    /** The ids of those that are ticked. */
    val chosen: Set<String> = emptySet(),
) {
    val chosenLists get() = found.filter { it.id in chosen }
}

class SpotifyImportViewModel(
    private val spotify: SpotifyLibrary,
    private val importer: SpotifyImporter,
) : BaseViewModel() {
    val status: StateFlow<ImportStatus?> = importer.status

    /** Null until it is known, so the page does not ask for a login that is there. */
    val login: StateFlow<SpotifyLogin?> = spotify.login.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _pick = MutableStateFlow(ImportPick())
    val pick: StateFlow<ImportPick> = _pick.asStateFlow()

    private var looking: Job? = null

    init {
        importer.restore()
    }

    fun open(text: String) {
        val link = SpotifyLink.find(text)
        if (link == null) _pick.value = ImportPick(problem = ImportProblem.NotALink) else open(link)
    }

    fun openLikedSongs() = open(SpotifyLink.LIKED)

    private fun open(link: SpotifyLink) =
        look {
            when (val answer = spotify.read(link, getString(Res.string.spotify_liked_songs))) {
                is LinkAnswer.Found -> found(listOf(answer.list))
                LinkAnswer.NeedsLogin -> ImportPick(problem = ImportProblem.NeedsLogin)
                LinkAnswer.NotFound -> ImportPick(problem = ImportProblem.NotFound)
                LinkAnswer.Busy -> ImportPick(problem = ImportProblem.Busy)
                LinkAnswer.NoAnswer -> ImportPick(problem = ImportProblem.NoAnswer)
            }
        }

    /** Opens the ZIP that Spotify sends, or one of the files inside it. */
    fun open(
        file: KmpFile,
        context: PlatformContext,
    ) = look {
        val likedSongs = getString(Res.string.spotify_liked_songs)
        val lists =
            withContext(Dispatchers.IO) {
                try {
                    texts(file.readByteArray(context)).flatMap { SpotifyDataFile.read(it, likedSongs) }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    emptyList()
                }
            }
        // Two playlists of one name are told apart by their place in the file.
        val named = lists.groupBy { it.id }.values.flatMap { same -> same.mapIndexed { i, list -> if (i == 0) list else list.copy(id = "${list.id}#$i") } }
        if (named.isEmpty()) ImportPick(problem = ImportProblem.BadFile) else found(named)
    }

    private fun texts(bytes: ByteArray): List<String> {
        if (!bytes.decodeToString(0, minOf(2, bytes.size)).startsWith("PK")) return listOf(bytes.decodeToString())
        return ZipInputStream(bytes.inputStream()).use { zip ->
            generateSequence { zip.nextEntry }
                .filter { DATA_FILE.matches(it.name.substringAfterLast('/')) }
                .map { zip.readBytes().decodeToString() }
                .toList()
        }
    }

    private fun found(lists: List<SourceList>) = ImportPick(found = lists, chosen = lists.map { it.id }.toSet())

    private fun look(block: suspend () -> ImportPick) {
        looking?.cancel()
        _pick.value = ImportPick(looking = true)
        looking = viewModelScope.launch { _pick.value = block() }
    }

    fun toggle(id: String) = _pick.update { it.copy(chosen = if (id in it.chosen) it.chosen - id else it.chosen + id) }

    fun clearPick() {
        looking?.cancel()
        _pick.value = ImportPick()
    }

    fun start() {
        importer.start(_pick.value.chosenLists)
        clearPick()
    }

    fun pause() = importer.pause()

    fun resume() = importer.resume()

    fun finish() = importer.dismiss()

    private companion object {
        val DATA_FILE = Regex("""(?:Playlist\d*|YourLibrary)\.json""")
    }
}
