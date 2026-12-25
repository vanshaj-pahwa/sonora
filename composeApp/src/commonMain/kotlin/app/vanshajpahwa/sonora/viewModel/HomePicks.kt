package app.vanshajpahwa.sonora.viewModel

import androidx.lifecycle.viewModelScope
import app.vanshajpahwa.common.Config
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.data.model.browse.artist.ArtistBrowse
import app.vanshajpahwa.domain.data.model.browse.artist.ResultRelated
import app.vanshajpahwa.domain.data.model.streams.YouTubeWatchEndpoint
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.mediaservice.handler.PlaylistType
import app.vanshajpahwa.domain.mediaservice.handler.QueueData
import app.vanshajpahwa.domain.repository.ArtistRepository
import app.vanshajpahwa.domain.repository.SongRepository
import app.vanshajpahwa.domain.utils.Resource
import app.vanshajpahwa.domain.utils.toTrack
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.home_picks_mix
import app.vanshajpahwa.sonora.resources.popular
import app.vanshajpahwa.sonora.resources.state_error_title
import app.vanshajpahwa.sonora.viewModel.base.BaseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

/** What Home shows for the artists picked on first run. A row with nothing in it is left out. */
data class HomePicksState(
    /** One mix per picked artist, in pick order. */
    val mixes: List<FirstRunArtist>,
    val because: HomePicksBecause? = null,
    /** Artists related to the picks, without the picks themselves. */
    val related: List<ResultRelated> = emptyList(),
)

/** Music by one picked artist: their top songs, or their releases when the page lists no songs. */
data class HomePicksBecause(
    val artistName: String,
    val tracks: List<Track>,
    val releases: List<HomePicksRelease>,
)

data class HomePicksRelease(
    val browseId: String,
    val title: String,
    val thumbnail: String?,
)

/** One artist page answers for a pick's songs, radio and related artists, so only this many are asked for. */
private const val MAX_ARTIST_PAGES = 5
private const val BECAUSE_ROW_COUNT = 10
private const val RELATED_ROW_COUNT = 12

/**
 * Builds the Home sections for the artists picked on first run, for as long as [lowHistory] says
 * the listening history is too short to fill Home on its own.
 *
 * It belongs to [host], runs in its scope and plays through it. Nothing else on Home waits for it.
 */
class HomePicksController(
    private val host: BaseViewModel,
    dataStoreManager: DataStoreManager,
    private val artistRepository: ArtistRepository,
    private val songRepository: SongRepository,
    retries: Flow<Unit>,
    lowHistory: StateFlow<Boolean>,
) {
    private val _state = MutableStateFlow<HomePicksState?>(null)

    /** Null when there are no picks, or the history has outgrown them. */
    val state: StateFlow<HomePicksState?> = _state.asStateFlow()

    // Artist pages already fetched, by the pick's id. Only touched on the main thread.
    private val pages = mutableMapOf<String, ArtistBrowse>()
    private val attempt = MutableStateFlow(0)
    private var playJob: Job? = null

    init {
        host.viewModelScope.launch {
            retries.collect { attempt.update { it + 1 } }
        }
        host.viewModelScope.launch {
            combine(
                dataStoreManager.firstRunPicks.map { decodeFirstRunPicks(it) },
                lowHistory,
                attempt,
            ) { picks, low, tick -> (if (low) picks else emptyList<FirstRunArtist>()) to tick }
                .distinctUntilChanged()
                .collectLatest { (picks, _) -> load(picks) }
        }
    }

    private suspend fun load(picks: List<FirstRunArtist>) {
        if (picks.isEmpty()) {
            _state.value = null
            return
        }
        // The mixes need nothing from the network, so they are up before the pages are asked for.
        _state.value = build(picks)
        val missing = picks.take(MAX_ARTIST_PAGES).filter { it.id !in pages }
        if (missing.isEmpty()) return
        coroutineScope {
            missing
                .map { pick -> async { fetchPage(pick.id)?.let { pages[pick.id] = it } } }
                .awaitAll()
        }
        _state.value = build(picks)
    }

    private fun build(picks: List<FirstRunArtist>): HomePicksState {
        val loaded = picks.mapNotNull { pick -> pages[pick.id]?.let { pick to it } }
        val because =
            loaded.firstNotNullOfOrNull { (pick, page) ->
                val tracks =
                    page.songs
                        ?.results
                        .orEmpty()
                        .distinctBy { it.videoId }
                        .take(BECAUSE_ROW_COUNT)
                        .map { it.toTrack() }
                val releases =
                    if (tracks.isNotEmpty()) {
                        emptyList<HomePicksRelease>()
                    } else {
                        val singles =
                            page.singles?.results.orEmpty().map {
                                HomePicksRelease(it.browseId, it.title, it.thumbnails.lastOrNull()?.url)
                            }
                        val albums =
                            page.albums?.results.orEmpty().map {
                                HomePicksRelease(it.browseId, it.title, it.thumbnails.lastOrNull()?.url)
                            }
                        (singles + albums)
                            .filter { it.browseId.isNotBlank() }
                            .distinctBy { it.browseId }
                            .take(BECAUSE_ROW_COUNT)
                    }
                if (tracks.isEmpty() && releases.isEmpty()) null else HomePicksBecause(pick.name, tracks, releases)
            }
        val pickIds = picks.map { it.id }.toSet()
        val pickNames = picks.map { it.name.trim().lowercase() }.toSet()
        val relatedLists = loaded.map { (_, page) -> page.related?.results.orEmpty() }
        val longest = relatedLists.maxOfOrNull { it.size } ?: 0
        // Taken in turn, so the row is not all from the first pick.
        val related =
            (0 until longest)
                .flatMap { index -> relatedLists.mapNotNull { it.getOrNull(index) } }
                .filter {
                    it.browseId.isNotBlank() &&
                        it.browseId !in pickIds &&
                        it.title.trim().lowercase() !in pickNames
                }.distinctBy { it.browseId }
                .distinctBy { it.title.trim().lowercase() }
                .take(RELATED_ROW_COUNT)
        val mixes =
            picks.map { pick ->
                if (pick.thumbnail != null) {
                    pick
                } else {
                    pick.copy(thumbnail = pages[pick.id]?.thumbnails?.lastOrNull()?.url)
                }
            }
        return HomePicksState(mixes = mixes, because = because, related = related)
    }

    /**
     * Starts the artist's radio, the one the artist page starts. Without one it is the artist's
     * shuffle, then their top songs in a random order. A pick past the first few is fetched here.
     */
    fun playMix(pick: FirstRunArtist) {
        playJob?.cancel()
        playJob =
            host.viewModelScope.launch {
                val page = pages[pick.id] ?: fetchPage(pick.id)?.also { pages[pick.id] = it }
                val label = getString(Res.string.home_picks_mix, pick.name)
                for (endpoint in listOfNotNull(page?.radioId, page?.shuffleId)) {
                    if (playEndpoint(endpoint, label)) return@launch
                }
                val songs =
                    page
                        ?.songs
                        ?.results
                        .orEmpty()
                        .map { it.toTrack() }
                        .shuffled()
                if (songs.isNotEmpty()) {
                    playTracks(songs, 0, label)
                } else {
                    host.makeToast(getString(Res.string.state_error_title))
                }
            }
    }

    /** One of the songs in [HomePicksBecause.tracks], with the rest of the row queued behind it. */
    fun playSong(index: Int) {
        val because = _state.value?.because ?: return
        playJob?.cancel()
        playJob =
            host.viewModelScope.launch {
                playTracks(because.tracks, index, "\"${because.artistName}\" ${getString(Res.string.popular)}")
            }
    }

    private fun playTracks(
        tracks: List<Track>,
        index: Int,
        label: String,
    ) {
        val track = tracks.getOrNull(index) ?: return
        host.setQueueData(
            QueueData.Data(
                listTracks = ArrayList(tracks),
                firstPlayedTrack = track,
                playlistId = null,
                playlistName = label,
                playlistType = PlaylistType.RADIO,
                continuation = null,
            ),
        )
        host.loadMediaItem(track, Config.PLAYLIST_CLICK, index)
    }

    private suspend fun playEndpoint(
        endpoint: YouTubeWatchEndpoint,
        label: String,
    ): Boolean {
        var found: Pair<List<Track>, String?>? = null
        songRepository.getRadioFromEndpoint(endpoint).collect { result ->
            if (found == null && result is Resource.Success) found = result.data?.takeIf { it.first.isNotEmpty() }
        }
        val radio = found ?: return false
        host.setQueueData(
            QueueData.Data(
                listTracks = radio.first,
                firstPlayedTrack = radio.first.first(),
                playlistId = endpoint.playlistId,
                playlistName = label,
                playlistType = PlaylistType.RADIO,
                continuation = radio.second,
            ),
        )
        host.loadMediaItem(radio.first.first(), Config.PLAYLIST_CLICK, 0)
        return true
    }

    /** Collected to the end: the flow catches its own failures and may emit nothing at all. */
    private suspend fun fetchPage(id: String): ArtistBrowse? {
        var page: ArtistBrowse? = null
        artistRepository.getArtistData(id).collect { result ->
            if (page == null && result is Resource.Success) page = result.data
        }
        return page
    }
}
