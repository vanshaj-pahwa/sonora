package app.vanshajpahwa.sonora.viewModel

import androidx.lifecycle.viewModelScope
import app.vanshajpahwa.common.Config
import app.vanshajpahwa.domain.data.entities.AlbumEntity
import app.vanshajpahwa.domain.data.entities.ArtistEntity
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.data.entities.analytics.PlaybackEventEntity
import app.vanshajpahwa.domain.data.entities.analytics.query.TopPlayedAlbum
import app.vanshajpahwa.domain.data.entities.analytics.query.TopPlayedArtist
import app.vanshajpahwa.domain.data.entities.analytics.query.TopPlayedTracks
import app.vanshajpahwa.domain.extension.now
import app.vanshajpahwa.domain.extension.startTimestampOfThisYear
import app.vanshajpahwa.domain.repository.AlbumRepository
import app.vanshajpahwa.domain.repository.AnalyticsRepository
import app.vanshajpahwa.domain.repository.ArtistRepository
import app.vanshajpahwa.domain.repository.SongRepository
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.utils.LocalResource
import app.vanshajpahwa.domain.utils.Resource
import app.vanshajpahwa.sonora.viewModel.base.BaseViewModel
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

class AnalyticsViewModel(
    private val analyticsRepository: AnalyticsRepository,
    private val songRepository: SongRepository,
    private val artistRepository: ArtistRepository,
    private val albumRepository: AlbumRepository,
    private val dataStoreManager: DataStoreManager,
) : BaseViewModel() {

    /** Drives the empty state: "no plays yet" and "tracking is off" need different wording. */
    val localTrackingEnabled = dataStoreManager.localTrackingEnabled.map { it == DataStoreManager.TRUE }
    private val _analyticsUIState: MutableStateFlow<AnalyticsUiState> =
        MutableStateFlow(AnalyticsUiState())
    val analyticsUIState: StateFlow<AnalyticsUiState> get() = _analyticsUIState.asStateFlow()

    init {
        getSongCount()
        getArtistCount()
        getTotalListenTime()
        getRecentlyRecord()
        viewModelScope.launch {
            val saved = dataStoreManager.getString(ANALYTICS_DAY_RANGE_KEY).firstOrNull()
            val dayRange = saved?.let {
                runCatching { AnalyticsUiState.DayRange.valueOf(it) }.getOrNull()
            } ?: AnalyticsUiState.DayRange.LAST_7_DAYS
            _analyticsUIState.update { it.copy(dayRange = dayRange) }
            getDataForDayRange(dayRange)
        }
    }

    companion object {
        private const val ANALYTICS_DAY_RANGE_KEY = "analytics_day_range"

        // Repeat plays collapse into one row, so more events are read than rows are shown.
        private const val RECENT_EVENT_WINDOW = 50
        private const val RECENT_ROW_LIMIT = 5
    }

    private fun getDataForDayRange(dayRange: AnalyticsUiState.DayRange) {
        getTopTracks(dayRange)
        getTopArtists(dayRange)
        getTopAlbums(dayRange)
        getScrobblesLineChart(dayRange)
    }

    private fun getSongCount() {
        viewModelScope.launch {
            _analyticsUIState.update {
                it.copy(
                    songCount = LocalResource.Loading(),
                )
            }
            analyticsRepository.getDistinctPlayedSongCount().collect { count ->
                _analyticsUIState.update {
                    it.copy(
                        songCount = LocalResource.Success(count),
                    )
                }
            }
        }
    }

    private fun getArtistCount() {
        viewModelScope.launch {
            _analyticsUIState.update {
                it.copy(
                    artistCount = LocalResource.Loading(),
                )
            }
            analyticsRepository.getDistinctPlayedArtistCount().collect { count ->
                _analyticsUIState.update {
                    it.copy(
                        artistCount = LocalResource.Success(count),
                    )
                }
            }
        }
    }

    private fun getTotalListenTime() {
        viewModelScope.launch {
            _analyticsUIState.update {
                it.copy(
                    totalListenTimeInSeconds = LocalResource.Loading(),
                )
            }
            analyticsRepository.getTotalListeningTimeInSeconds().collect { total ->
                _analyticsUIState.update {
                    it.copy(
                        totalListenTimeInSeconds = LocalResource.Success(total),
                    )
                }
            }
        }
    }

    private fun getTopTracks(dayRange: AnalyticsUiState.DayRange) {
        viewModelScope.launch {
            _analyticsUIState.update {
                it.copy(
                    topTracks = LocalResource.Loading(),
                )
            }
            if (dayRange == AnalyticsUiState.DayRange.THIS_YEAR) {
                analyticsRepository
                    .queryTopPlayedSongsInRange(
                        startTimestamp = startTimestampOfThisYear(),
                        endTimestamp = now(),
                    ).collect { topPlayedTracks ->
                        topPlayedTracks
                            .mapNotNull {
                                val song = songRepository.getSongById(it.videoId).lastOrNull() ?: return@mapNotNull null
                                it to song
                            }.let { pairs ->
                                _analyticsUIState.update {
                                    it.copy(
                                        topTracks = LocalResource.Success(pairs),
                                    )
                                }
                            }
                    }
            } else {
                val x =
                    when (dayRange) {
                        AnalyticsUiState.DayRange.LAST_7_DAYS -> 7
                        AnalyticsUiState.DayRange.LAST_30_DAYS -> 30
                        AnalyticsUiState.DayRange.LAST_90_DAYS -> 90
                    }
                analyticsRepository.queryTopPlayedSongsLastXDays(x).collect { topPlayedTracks ->
                    topPlayedTracks
                        .mapNotNull {
                            val song = songRepository.getSongById(it.videoId).lastOrNull() ?: return@mapNotNull null
                            it to song
                        }.let { pairs ->
                            log("Top played tracks: $pairs")
                            _analyticsUIState.update {
                                it.copy(
                                    topTracks = LocalResource.Success(pairs),
                                )
                            }
                        }
                }
            }
        }
    }

    private fun getTopArtists(dayRange: AnalyticsUiState.DayRange) {
        viewModelScope.launch {
            _analyticsUIState.update {
                it.copy(
                    topArtists = LocalResource.Loading(),
                )
            }
            if (dayRange == AnalyticsUiState.DayRange.THIS_YEAR) {
                analyticsRepository
                    .queryTopArtistsInRange(
                        startTimestamp = startTimestampOfThisYear(),
                        endTimestamp = now(),
                    ).collect { topPlayedArtists ->
                        topPlayedArtists
                            .mapNotNull { topPlayedArtist ->
                                val artist =
                                    artistRepository.getArtistById(topPlayedArtist.channelId).lastOrNull()
                                        ?: getArtistFromYouTube(topPlayedArtist.channelId)
                                        ?: return@mapNotNull null
                                topPlayedArtist to artist
                            }.let { pairs ->
                                log("Top played artists: $pairs")
                                _analyticsUIState.update {
                                    it.copy(
                                        topArtists = LocalResource.Success(pairs),
                                    )
                                }
                            }
                    }
            } else {
                val x =
                    when (dayRange) {
                        AnalyticsUiState.DayRange.LAST_7_DAYS -> 7
                        AnalyticsUiState.DayRange.LAST_30_DAYS -> 30
                        AnalyticsUiState.DayRange.LAST_90_DAYS -> 90
                    }
                analyticsRepository.queryTopArtistsLastXDays(x).collect { topPlayedArtists ->
                    topPlayedArtists
                        .mapNotNull { topPlayedArtist ->
                            val artist =
                                artistRepository.getArtistById(topPlayedArtist.channelId).lastOrNull()
                                    ?: getArtistFromYouTube(topPlayedArtist.channelId)
                                    ?: return@mapNotNull null
                            topPlayedArtist to artist
                        }.let { pairs ->
                            _analyticsUIState.update {
                                it.copy(
                                    topArtists = LocalResource.Success(pairs),
                                )
                            }
                        }
                }
            }
        }
    }

    private suspend fun getArtistFromYouTube(channelId: String): ArtistEntity? =
        artistRepository
            .getArtistData(channelId)
            .lastOrNull()
            ?.takeIf {
                it is Resource.Success && it.data != null
            }.let { it?.data }
            ?.let {
                val entity =
                    ArtistEntity(
                        channelId = channelId,
                        name = it.name,
                        thumbnails = it.thumbnails?.lastOrNull()?.url,
                        followed = false,
                        followedAt = null,
                        // Stored for the photo, not opened by anyone.
                        inLibrary = Config.REMOVED_SONG_DATE_TIME,
                    )
                artistRepository.insertArtist(entity)
                entity
            }

    private fun getTopAlbums(dayRange: AnalyticsUiState.DayRange) {
        viewModelScope.launch {
            _analyticsUIState.update {
                it.copy(
                    topAlbums = LocalResource.Loading(),
                )
            }
            if (dayRange == AnalyticsUiState.DayRange.THIS_YEAR) {
                analyticsRepository
                    .queryTopAlbumsInRange(
                        startTimestamp = startTimestampOfThisYear(),
                        endTimestamp = now(),
                    ).collect { topPlayedAlbums ->
                        topPlayedAlbums
                            .mapNotNull {
                                val album = albumRepository.getAlbum(it.albumBrowseId).lastOrNull() ?: return@mapNotNull null
                                it to album
                            }.let { pairs ->
                                _analyticsUIState.update {
                                    it.copy(
                                        topAlbums = LocalResource.Success(pairs),
                                    )
                                }
                            }
                    }
            } else {
                val x =
                    when (dayRange) {
                        AnalyticsUiState.DayRange.LAST_7_DAYS -> 7
                        AnalyticsUiState.DayRange.LAST_30_DAYS -> 30
                        AnalyticsUiState.DayRange.LAST_90_DAYS -> 90
                    }
                analyticsRepository.queryTopAlbumsLastXDays(x).collect { topPlayedAlbums ->
                    topPlayedAlbums
                        .mapNotNull {
                            val album = albumRepository.getAlbum(it.albumBrowseId).lastOrNull() ?: return@mapNotNull null
                            it to album
                        }.let { pairs ->
                            log("Top played albums: $pairs")
                            _analyticsUIState.update {
                                it.copy(
                                    topAlbums = LocalResource.Success(pairs),
                                )
                            }
                        }
                }
            }
        }
    }

    private fun getRecentlyRecord() {
        viewModelScope.launch {
            analyticsRepository
                .getPlaybackEventsByOffset(
                    offset = 0,
                    limit = RECENT_EVENT_WINDOW,
                ).collect { events ->
                    // Events arrive newest first, so each run keeps the time of its latest play.
                    val runs = mutableListOf<Pair<PlaybackEventEntity, Int>>()
                    events.forEach { event ->
                        val last = runs.lastOrNull()
                        if (last != null && last.first.videoId == event.videoId) {
                            runs[runs.lastIndex] = last.first to last.second + 1
                        } else {
                            runs.add(event to 1)
                        }
                    }
                    val rows = mutableListOf<AnalyticsUiState.RecentPlay>()
                    for ((event, playCount) in runs) {
                        if (rows.size == RECENT_ROW_LIMIT) break
                        val song = songRepository.getSongById(event.videoId).lastOrNull() ?: continue
                        rows.add(AnalyticsUiState.RecentPlay(event = event, song = song, playCount = playCount))
                    }
                    if (rows.isNotEmpty()) {
                        _analyticsUIState.update { state ->
                            state.copy(
                                recentlyRecord = LocalResource.Success(rows.toList()),
                            )
                        }
                    }
                }
        }
    }

    private fun getScrobblesLineChart(dayRange: AnalyticsUiState.DayRange) {
        viewModelScope.launch {
            _analyticsUIState.update {
                it.copy(
                    scrobblesLineChart = LocalResource.Loading(),
                )
            }
            val chartTypes =
                when (dayRange) {
                    AnalyticsUiState.DayRange.LAST_7_DAYS -> {
                        (0 until 7).map {
                            AnalyticsUiState.ChartType.Day(
                                day = now().date.minus(DatePeriod(days = it)),
                            )
                        }
                    }

                    AnalyticsUiState.DayRange.LAST_30_DAYS -> {
                        (0 until 30).map {
                            AnalyticsUiState.ChartType.Day(
                                day = now().date.minus(DatePeriod(days = it)),
                            )
                        }
                    }

                    AnalyticsUiState.DayRange.LAST_90_DAYS -> {
                        (0 until 3).map {
                            AnalyticsUiState.ChartType.Month(
                                month = now().date.minus(DatePeriod(months = it)).month,
                                year = now().date.minus(DatePeriod(months = it)).year,
                            )
                        }
                    }

                    AnalyticsUiState.DayRange.THIS_YEAR -> {
                        val currentMonth = now().date.month
                        (1..currentMonth.number).map {
                            AnalyticsUiState.ChartType.Month(
                                month = kotlinx.datetime.Month(it),
                                year = now().date.year,
                            )
                        }
                    }
                }
            val currentTimeZone = TimeZone.currentSystemDefault()
            val data =
                chartTypes.map {
                    when (it) {
                        is AnalyticsUiState.ChartType.Day -> {
                            val startTimestamp = it.day.atStartOfDayIn(currentTimeZone).toLocalDateTime(currentTimeZone)
                            val endTimestamp =
                                it.day
                                    .plus(DatePeriod(days = 1))
                                    .atStartOfDayIn(currentTimeZone)
                                    .toLocalDateTime(currentTimeZone)
                            val count =
                                analyticsRepository
                                    .getPlaybackEventCountInRange(
                                        startTimestamp = startTimestamp,
                                        endTimestamp = endTimestamp,
                                    ).lastOrNull() ?: 0L
                            Pair(it, count)
                        }

                        is AnalyticsUiState.ChartType.Month -> {
                            val startTimestamp =
                                LocalDate(
                                    year = it.year,
                                    month = it.month.number,
                                    day = 1,
                                ).atStartOfDayIn(currentTimeZone).toLocalDateTime(currentTimeZone)
                            val endTimestamp =
                                if (it.month == kotlinx.datetime.Month.DECEMBER) {
                                    LocalDate(
                                        year = it.year + 1,
                                        month = 1,
                                        day = 1,
                                    ).atStartOfDayIn(currentTimeZone).toLocalDateTime(currentTimeZone)
                                } else {
                                    LocalDate(
                                        year = it.year,
                                        month = it.month.number + 1,
                                        day = 1,
                                    ).atStartOfDayIn(currentTimeZone).toLocalDateTime(currentTimeZone)
                                }
                            val count =
                                analyticsRepository
                                    .getPlaybackEventCountInRange(
                                        startTimestamp = startTimestamp,
                                        endTimestamp = endTimestamp,
                                    ).lastOrNull() ?: 0L
                            Pair(it, count)
                        }
                    }
                }
            log("Scrobbles line chart data: $data")
            _analyticsUIState.update {
                it.copy(
                    scrobblesLineChart = LocalResource.Success(data),
                )
            }
        }
    }

    fun setDayRange(dayRange: AnalyticsUiState.DayRange) {
        _analyticsUIState.update {
            it.copy(
                dayRange = dayRange,
            )
        }
        getDataForDayRange(dayRange)
        viewModelScope.launch {
            dataStoreManager.putString(ANALYTICS_DAY_RANGE_KEY, dayRange.name)
        }
    }
}

data class AnalyticsUiState(
    val songCount: LocalResource<Long> = LocalResource.Loading(),
    val artistCount: LocalResource<Long> = LocalResource.Loading(),
    val totalListenTimeInSeconds: LocalResource<Long> = LocalResource.Loading(),
    val dayRange: DayRange = DayRange.LAST_7_DAYS,
    val recentlyRecord: LocalResource<List<RecentPlay>> = LocalResource.Loading(),
    val topTracks: LocalResource<List<Pair<TopPlayedTracks, SongEntity>>> = LocalResource.Loading(),
    val topArtists: LocalResource<List<Pair<TopPlayedArtist, ArtistEntity>>> = LocalResource.Loading(),
    val topAlbums: LocalResource<List<Pair<TopPlayedAlbum, AlbumEntity>>> = LocalResource.Loading(),
    val scrobblesLineChart: LocalResource<List<Pair<ChartType, Long>>> = LocalResource.Loading(),
) {
    /** A run of back to back plays of one song, dated by the latest of them. */
    data class RecentPlay(
        val event: PlaybackEventEntity,
        val song: SongEntity,
        val playCount: Int,
    )

    enum class DayRange {
        LAST_7_DAYS,
        LAST_30_DAYS,
        LAST_90_DAYS,
        THIS_YEAR,
    }

    sealed class ChartType {
        data class Day(
            val day: LocalDate,
        ) : ChartType()

        data class Month(
            val month: kotlinx.datetime.Month,
            val year: Int,
        ) : ChartType()
    }
}