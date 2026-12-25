package app.vanshajpahwa.sonora.viewModel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.vanshajpahwa.domain.data.entities.ArtistEntity
import app.vanshajpahwa.domain.data.model.home.chart.Chart
import app.vanshajpahwa.domain.data.model.searchResult.artists.ArtistsResult
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.repository.ArtistRepository
import app.vanshajpahwa.domain.repository.HomeRepository
import app.vanshajpahwa.domain.repository.SearchRepository
import app.vanshajpahwa.domain.repository.SongRepository
import app.vanshajpahwa.domain.utils.Resource
import app.vanshajpahwa.logger.SpeedLog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/** One artist the first run picker can show, from the chart or from an artist search. */
data class FirstRunArtist(
    val id: String,
    val name: String,
    val thumbnail: String?,
)

/** YouTube issues more than one channel id for the same artist, so a matching name counts too. */
fun FirstRunArtist.isSameArtist(other: FirstRunArtist): Boolean = id == other.id || name.trim().equals(other.name.trim(), ignoreCase = true)

private const val PICK_FIELD_SEPARATOR = '\t'
private const val PICK_LINE_SEPARATOR = '\n'

/** The stored form of the picks: one artist per line, its id, name and image separated by tabs. */
fun encodeFirstRunPicks(picks: List<FirstRunArtist>): String =
    picks.joinToString(PICK_LINE_SEPARATOR.toString()) { pick ->
        listOf(pick.id, pick.name, pick.thumbnail.orEmpty())
            .joinToString(PICK_FIELD_SEPARATOR.toString()) { field ->
                field.replace(PICK_FIELD_SEPARATOR, ' ').replace(PICK_LINE_SEPARATOR, ' ')
            }
    }

fun decodeFirstRunPicks(stored: String): List<FirstRunArtist> =
    stored
        .split(PICK_LINE_SEPARATOR)
        .mapNotNull { line ->
            val fields = line.split(PICK_FIELD_SEPARATOR)
            val id = fields.getOrNull(0)?.trim().orEmpty()
            val name = fields.getOrNull(1)?.trim().orEmpty()
            if (id.isEmpty() || name.isEmpty()) {
                null
            } else {
                FirstRunArtist(id = id, name = name, thumbnail = fields.getOrNull(2)?.takeIf { it.isNotBlank() })
            }
        }.distinctBy { it.id }

enum class FirstRunStage {
    /** Not known yet whether the picker is due. Nothing of the app is shown meanwhile. */
    Checking,
    Hidden,
    Picker,

    /** The picker opened on demand on a debuggable build. It follows nobody and stores nothing. */
    Preview,
}

/**
 * Decides, once per process, whether the first run picker is shown.
 *
 * It is due only for someone who has never finished or skipped it, is signed out and has played
 * nothing. An install that fails either of the last two is marked as done on the spot, so the
 * question is settled by one stored flag on every later start.
 */
class FirstRunGate(
    private val dataStoreManager: DataStoreManager,
    private val songRepository: SongRepository,
) {
    // Read before the first frame. For everyone past first run this is the whole decision, so the
    // app is never covered while a flow is waited on.
    private val _stage =
        MutableStateFlow(
            if (runCatching { runBlocking { dataStoreManager.firstRunDone.first() } }.getOrDefault(true)) {
                FirstRunStage.Hidden
            } else {
                FirstRunStage.Checking
            },
        )
    val stage: StateFlow<FirstRunStage> = _stage.asStateFlow()

    private var previewRequested = false

    /** Settles [FirstRunStage.Checking]. A slow or failing read hides the picker instead of holding the app. */
    suspend fun resolve() {
        if (_stage.value != FirstRunStage.Checking) return
        val newUser: Boolean? =
            withTimeoutOrNull(RESOLVE_TIMEOUT_MS) {
                try {
                    dataStoreManager.loggedIn.first() != DataStoreManager.TRUE &&
                        dataStoreManager.cookie.first().isEmpty() &&
                        songRepository.getRecentSong(limit = 1, offset = 0).isEmpty()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    null
                }
            }
        if (_stage.value != FirstRunStage.Checking) return
        if (newUser == true) {
            _stage.value = FirstRunStage.Picker
            return
        }
        _stage.value = if (previewRequested) FirstRunStage.Preview else FirstRunStage.Hidden
        previewRequested = false
        if (newUser == false) dataStoreManager.setFirstRunDone(true)
    }

    /**
     * Opens the picker as a preview. Only a debuggable build does; false means this build ignores
     * the request.
     */
    fun openPreview(): Boolean {
        if (!SpeedLog.enabled) return false
        when (_stage.value) {
            FirstRunStage.Hidden -> _stage.value = FirstRunStage.Preview
            FirstRunStage.Checking -> previewRequested = true
            else -> Unit
        }
        return true
    }

    fun close() {
        _stage.value = FirstRunStage.Hidden
    }

    private companion object {
        const val RESOLVE_TIMEOUT_MS = 2_000L
    }
}

/** A language chip of the picker. [word] is the English name YouTube is searched with. */
enum class FirstRunLanguage(
    val word: String,
) {
    Punjabi("punjabi"),
    Hindi("hindi"),
    English("english"),
    Tamil("tamil"),
    Telugu("telugu"),
    Urdu("urdu"),
    Bengali("bengali"),
}

// Only regions where the main languages split the catalogue and the search answers well for each.
// A region that is not listed gets the chart alone.
private val REGION_LANGUAGES: Map<String, List<FirstRunLanguage>> =
    mapOf(
        "IN" to
            listOf(
                FirstRunLanguage.Punjabi,
                FirstRunLanguage.Hindi,
                FirstRunLanguage.English,
                FirstRunLanguage.Tamil,
                FirstRunLanguage.Telugu,
            ),
        "PK" to listOf(FirstRunLanguage.Urdu, FirstRunLanguage.Punjabi, FirstRunLanguage.English),
        "BD" to listOf(FirstRunLanguage.Bengali, FirstRunLanguage.Hindi, FirstRunLanguage.English),
    )

sealed interface FirstRunGrid {
    data object Loading : FirstRunGrid

    data object Failed : FirstRunGrid

    /** Empty only for a search that matched nobody. */
    data class Loaded(
        val artists: List<FirstRunArtist>,
    ) : FirstRunGrid
}

/** Seven full rows of three. */
private const val GRID_SIZE = 21
private const val SEARCH_DEBOUNCE_MS = 350L

/** Done is offered from this many picks. */
const val FIRST_RUN_MIN_PICKS = 3

class FirstRunViewModel(
    private val dataStoreManager: DataStoreManager,
    private val homeRepository: HomeRepository,
    private val searchRepository: SearchRepository,
    private val artistRepository: ArtistRepository,
    private val gate: FirstRunGate,
) : ViewModel() {
    private val _languages = MutableStateFlow<List<FirstRunLanguage>>(emptyList())

    /** The language chips for the user's region, after Popular. Empty when Popular stands alone. */
    val languages: StateFlow<List<FirstRunLanguage>> = _languages.asStateFlow()

    private val _language = MutableStateFlow<FirstRunLanguage?>(null)

    /** The selected chip. Null is Popular, the region's chart. */
    val language: StateFlow<FirstRunLanguage?> = _language.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _picked = MutableStateFlow<List<FirstRunArtist>>(emptyList())

    /** In the order they were picked. Kept across chips and searches. */
    val picked: StateFlow<List<FirstRunArtist>> = _picked.asStateFlow()

    // What each chip has loaded, kept until the process ends so a chip is asked for once.
    private val chipGrids = MutableStateFlow<Map<FirstRunLanguage?, FirstRunGrid>>(emptyMap())
    private val chipJobs = mutableMapOf<FirstRunLanguage?, Job>()

    private val searchGrid = MutableStateFlow<FirstRunGrid>(FirstRunGrid.Loading)
    private val searchAttempt = MutableStateFlow(0)

    /** The search results while there is a query, otherwise the selected chip's artists. */
    val grid: StateFlow<FirstRunGrid> =
        combine(_query, _language, chipGrids, searchGrid) { query, language, chips, search ->
            if (query.isNotBlank()) search else chips[language] ?: FirstRunGrid.Loading
        }.stateIn(viewModelScope, SharingStarted.Eagerly, FirstRunGrid.Loading)

    private var finishing = false

    init {
        viewModelScope.launch {
            _languages.value = REGION_LANGUAGES[dataStoreManager.location.first().uppercase()].orEmpty()
        }
        loadChip(null)
        viewModelScope.launch {
            combine(_query.map { it.trim() }, searchAttempt) { query, attempt -> query to attempt }
                .distinctUntilChanged()
                .collectLatest { (query, _) ->
                    if (query.isEmpty()) return@collectLatest
                    searchGrid.value = FirstRunGrid.Loading
                    delay(SEARCH_DEBOUNCE_MS)
                    val found = searchArtists(query)
                    searchGrid.value = if (found == null) FirstRunGrid.Failed else FirstRunGrid.Loaded(found.cleaned())
                }
        }
    }

    fun setQuery(query: String) {
        // Set first, so the results of an earlier search are never shown for the new text.
        if (query.trim() != _query.value.trim()) searchGrid.value = FirstRunGrid.Loading
        _query.value = query
    }

    /** Selects a chip and leaves the search, so the chip's artists are what the grid shows. */
    fun selectLanguage(language: FirstRunLanguage?) {
        _query.value = ""
        _language.value = language
        loadChip(language)
    }

    fun toggle(artist: FirstRunArtist) {
        _picked.update { picks ->
            if (picks.any { it.isSameArtist(artist) }) picks.filterNot { it.isSameArtist(artist) } else picks + artist
        }
    }

    /** Asks again for whatever the grid failed to load. */
    fun retry() {
        if (_query.value.isNotBlank()) searchAttempt.update { it + 1 } else loadChip(_language.value)
    }

    /**
     * Follows the picks the way the artist page follows an artist, stores them for Home and
     * retires the picker. In a preview nothing is followed or stored and the picker only closes.
     */
    fun done() {
        val picks = _picked.value
        if (picks.size < FIRST_RUN_MIN_PICKS || finishing) return
        if (gate.stage.value == FirstRunStage.Preview) {
            closePreview()
            return
        }
        finishing = true
        viewModelScope.launch {
            // Leaving the app must not stop this between two artists.
            withContext(NonCancellable) {
                picks.forEach { pick ->
                    runCatching {
                        artistRepository.insertArtist(
                            ArtistEntity(channelId = pick.id, name = pick.name, thumbnails = pick.thumbnail),
                        )
                        artistRepository.updateFollowedStatus(pick.id, 1)
                    }
                }
                dataStoreManager.setFirstRunPicks(encodeFirstRunPicks(picks))
                dataStoreManager.setFirstRunDone(true)
            }
            gate.close()
            finishing = false
        }
    }

    /** Retires the picker with nobody followed. In a preview it only closes. */
    fun skip() {
        if (finishing) return
        if (gate.stage.value == FirstRunStage.Preview) {
            closePreview()
            return
        }
        finishing = true
        viewModelScope.launch {
            withContext(NonCancellable) { dataStoreManager.setFirstRunDone(true) }
            gate.close()
            finishing = false
        }
    }

    // This view model outlives the picker, so a preview is put back to how it opens.
    private fun closePreview() {
        gate.close()
        _picked.value = emptyList()
        _query.value = ""
        _language.value = null
    }

    private fun loadChip(language: FirstRunLanguage?) {
        val held = chipGrids.value[language]
        if (held is FirstRunGrid.Loaded) return
        if (held is FirstRunGrid.Loading && chipJobs[language]?.isActive == true) return
        val loading: FirstRunGrid = FirstRunGrid.Loading
        chipGrids.update { it + (language to loading) }
        chipJobs[language] =
            viewModelScope.launch {
                val artists = if (language == null) chartArtists() else languageArtists(language)
                val loaded: FirstRunGrid = if (artists.isEmpty()) FirstRunGrid.Failed else FirstRunGrid.Loaded(artists)
                chipGrids.update { it + (language to loaded) }
            }
    }

    /** The artists of the chart for the user's region. Empty when the chart cannot be read. */
    private suspend fun chartArtists(): List<FirstRunArtist> {
        val region = supportedChartRegion(dataStoreManager.location.first())
        var chart: Chart? = null
        // Collected to the end: the flow catches its own failures and may emit nothing at all.
        homeRepository.getChartData(region).collect { result ->
            if (chart == null && result is Resource.Success) chart = result.data
        }
        return chart
            ?.artists
            ?.itemArtists
            .orEmpty()
            .map { FirstRunArtist(id = it.browseId, name = it.title, thumbnail = it.thumbnails.lastOrNull()?.url) }
            .cleaned()
            .take(GRID_SIZE)
    }

    /**
     * Artists for a language chip, from two artist searches taken in turn. One search alone
     * returns few artists for some languages.
     */
    private suspend fun languageArtists(language: FirstRunLanguage): List<FirstRunArtist> {
        val lists =
            coroutineScope {
                listOf("${language.word} songs", "${language.word} singers")
                    .map { query -> async { searchArtists(query).orEmpty() } }
                    .awaitAll()
            }
        val longest = lists.maxOfOrNull { it.size } ?: 0
        return (0 until longest)
            .flatMap { index -> lists.mapNotNull { it.getOrNull(index) } }
            // A channel named after the language is a compilation channel, not an artist.
            .filterNot { it.name.contains(language.word, ignoreCase = true) }
            .cleaned()
            .take(GRID_SIZE)
    }

    /** Null when the search failed, as opposed to matching nobody. */
    private suspend fun searchArtists(query: String): List<FirstRunArtist>? {
        var found: List<ArtistsResult>? = null
        searchRepository.getSearchDataArtist(query).collect { result ->
            if (found == null && result is Resource.Success) found = result.data
        }
        return found?.map {
            FirstRunArtist(id = it.browseId, name = it.artist, thumbnail = it.thumbnails.lastOrNull()?.url)
        }
    }
}

private fun List<FirstRunArtist>.cleaned(): List<FirstRunArtist> =
    filter { it.id.isNotBlank() && it.name.isNotBlank() }
        .distinctBy { it.id }
        .distinctBy { it.name.trim().lowercase() }
