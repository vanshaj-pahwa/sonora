package app.vanshajpahwa.sonora.viewModel

import androidx.lifecycle.viewModelScope
import app.vanshajpahwa.common.Config
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.data.model.home.chart.Chart
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.mediaservice.handler.PlaylistType
import app.vanshajpahwa.domain.mediaservice.handler.QueueData
import app.vanshajpahwa.domain.repository.HomeRepository
import app.vanshajpahwa.domain.repository.PlaylistRepository
import app.vanshajpahwa.domain.utils.Resource
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.view_count
import app.vanshajpahwa.sonora.viewModel.base.BaseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.core.component.inject

/**
 * Backs the Charts page: the chart for the user's region and the global one, one at a time.
 *
 * The region comes from the content location setting rather than a picker of its own, so the page
 * shows the same country the rest of the app is already tuned to.
 */
class ChartsViewModel(
    private val homeRepository: HomeRepository,
    private val dataStoreManager: DataStoreManager,
) : BaseViewModel() {
    private val playlistRepository: PlaylistRepository by inject()

    private val _regions = MutableStateFlow<List<String>>(emptyList())
    val regions: StateFlow<List<String>> = _regions.asStateFlow()

    private val _selected = MutableStateFlow<String?>(null)
    val selected: StateFlow<String?> = _selected.asStateFlow()

    private val _chart = MutableStateFlow<Chart?>(null)
    val chart: StateFlow<Chart?> = _chart.asStateFlow()

    private val _loading = MutableStateFlow(true)
    val loading: StateFlow<Boolean> = _loading.asStateFlow()

    /** The selected region's main chart with its tracks; null until loaded, and when it cannot be. */
    private val _topTracks = MutableStateFlow<ChartTopTracks?>(null)
    val topTracks: StateFlow<ChartTopTracks?> = _topTracks.asStateFlow()

    private var job: Job? = null

    init {
        viewModelScope.launch {
            val local = supportedChartRegion(dataStoreManager.location.first())
            _regions.value = if (local == GLOBAL) listOf(GLOBAL) else listOf(local, GLOBAL)
            select(_regions.value.first())
        }
    }

    fun select(region: String) {
        if (_selected.value == region && _chart.value != null) return
        _selected.value = region
        job?.cancel()
        job =
            viewModelScope.launch {
                _loading.value = true
                _topTracks.value = null
                var loaded: Chart? = null
                homeRepository.getChartData(region).collect { result ->
                    loaded = (result as? Resource.Success)?.data
                    _chart.value = loaded
                    _loading.value = false
                }
                // After the page, so the playlists show at once and the rows arrive above them.
                loaded?.let { page ->
                    _topTracks.value =
                        loadChartTopTracks(
                            homeRepository = homeRepository,
                            playlistRepository = playlistRepository,
                            region = region,
                            viewString = getString(Res.string.view_count),
                            chart = page,
                        )
                }
            }
    }

    /** Plays the main chart from [index], with the rest of the chart queued behind it. */
    fun playTopTrack(index: Int) {
        val top = _topTracks.value ?: return
        playChartTracks(top, index)
    }

    companion object {
        const val GLOBAL = "ZZ"
    }
}

/** The main chart of a region: the first chart playlist YouTube lists for it, and that playlist's tracks. */
data class ChartTopTracks(
    val region: String,
    val playlistId: String,
    val title: String,
    val tracks: List<Track>,
)

/** How many tracks of the main chart a page shows before sending the user to the full list. */
const val CHART_TOP_TRACKS_SHOWN = 5

/**
 * The main chart of [region] with its tracks, or null when any step fails.
 *
 * The chart page lists playlists, not tracks, so this takes two requests: the page, then the first
 * playlist on it. Pass [chart] when the page is already loaded to skip the first one.
 */
suspend fun loadChartTopTracks(
    homeRepository: HomeRepository,
    playlistRepository: PlaylistRepository,
    region: String,
    viewString: String,
    chart: Chart? = null,
): ChartTopTracks? {
    val page = chart ?: homeRepository.getChartData(region).firstSuccessOrNull() ?: return null
    val main =
        page.listChartItem
            .firstOrNull { it.playlists.isNotEmpty() }
            ?.playlists
            ?.firstOrNull() ?: return null
    val playlist = playlistRepository.getPlaylistData(main.id, viewString).firstSuccessOrNull()?.first ?: return null
    if (playlist.tracks.isEmpty()) return null
    return ChartTopTracks(
        region = region,
        playlistId = playlist.id,
        title = playlist.title.ifBlank { main.title },
        tracks = playlist.tracks,
    )
}

/**
 * Collected to the end instead of stopped at the first value: these flows catch exceptions inside
 * their own body, which would swallow the signal an early exit relies on.
 */
private suspend fun <T> Flow<Resource<T>>.firstSuccessOrNull(): T? {
    var found: T? = null
    collect { if (found == null && it is Resource.Success) found = it.data }
    return found
}

/** Queues the whole chart and starts at [index]. */
fun BaseViewModel.playChartTracks(
    chart: ChartTopTracks,
    index: Int,
) {
    val track = chart.tracks.getOrNull(index) ?: return
    setQueueData(
        QueueData.Data(
            listTracks = ArrayList(chart.tracks),
            firstPlayedTrack = track,
            playlistId = chart.playlistId,
            playlistName = chart.title,
            playlistType = PlaylistType.PLAYLIST,
            continuation = null,
        ),
    )
    loadMediaItem(track, Config.PLAYLIST_CLICK, index)
}
