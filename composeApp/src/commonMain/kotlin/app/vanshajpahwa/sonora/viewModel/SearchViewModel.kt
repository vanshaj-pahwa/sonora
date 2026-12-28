package app.vanshajpahwa.sonora.viewModel

import app.vanshajpahwa.sonora.ui.screen.other.SearchUIType
import androidx.compose.runtime.mutableStateOf
import app.vanshajpahwa.domain.repository.ArtistRepository
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.utils.toTrack
import app.vanshajpahwa.sonora.extension.getStringBlocking
import app.vanshajpahwa.sonora.resources.popular
import app.vanshajpahwa.sonora.resources.shuffle
import kotlinx.coroutines.Job
import app.vanshajpahwa.common.Config
import app.vanshajpahwa.domain.data.model.streams.YouTubeWatchEndpoint
import app.vanshajpahwa.domain.mediaservice.handler.PlaylistType
import app.vanshajpahwa.domain.mediaservice.handler.QueueData
import app.vanshajpahwa.sonora.resources.radio
import org.jetbrains.compose.resources.getString
import androidx.lifecycle.viewModelScope
import app.vanshajpahwa.common.SELECTED_LANGUAGE
import app.vanshajpahwa.common.CHART_SUPPORTED_COUNTRY
import app.vanshajpahwa.sonora.resources.song
import app.vanshajpahwa.sonora.resources.view_count
import app.vanshajpahwa.domain.data.entities.SearchHistory
import app.vanshajpahwa.domain.data.model.searchResult.albums.AlbumsResult
import app.vanshajpahwa.domain.data.model.searchResult.artists.ArtistsResult
import app.vanshajpahwa.domain.data.model.searchResult.playlists.PlaylistsResult
import app.vanshajpahwa.domain.data.model.searchResult.songs.SongsResult
import app.vanshajpahwa.domain.data.model.mood.Mood
import app.vanshajpahwa.domain.data.model.searchResult.videos.VideosResult
import app.vanshajpahwa.domain.data.type.SearchResultType
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.repository.CommonRepository
import app.vanshajpahwa.domain.data.type.RecentlyType
import app.vanshajpahwa.domain.repository.HomeRepository
import app.vanshajpahwa.domain.repository.SearchRepository
import app.vanshajpahwa.domain.utils.Resource
import app.vanshajpahwa.domain.utils.toQueryList
import app.vanshajpahwa.logger.LogLevel
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.sonora.viewModel.base.BaseViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.albums
import app.vanshajpahwa.sonora.resources.all
import app.vanshajpahwa.sonora.resources.artists
import app.vanshajpahwa.sonora.resources.featured_playlists
import app.vanshajpahwa.sonora.resources.playlists
import app.vanshajpahwa.sonora.resources.podcasts
import app.vanshajpahwa.sonora.resources.songs
import app.vanshajpahwa.sonora.resources.videos
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.repository.SongRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import app.vanshajpahwa.domain.repository.PlaylistRepository
import org.koin.core.component.inject
import app.vanshajpahwa.domain.data.entities.AlbumEntity
import app.vanshajpahwa.domain.data.entities.ArtistEntity
import app.vanshajpahwa.domain.data.entities.PlaylistEntity
import app.vanshajpahwa.domain.data.model.browse.album.AlbumBrowse
import app.vanshajpahwa.domain.data.model.browse.artist.ArtistBrowse
import app.vanshajpahwa.domain.data.model.browse.playlist.PlaylistBrowse
import app.vanshajpahwa.domain.repository.AlbumRepository
import app.vanshajpahwa.domain.utils.toAlbumEntity
import app.vanshajpahwa.domain.utils.toPlaylistEntity
import app.vanshajpahwa.domain.utils.toSongEntity
import app.vanshajpahwa.sonora.resources.album
import app.vanshajpahwa.sonora.resources.error
import app.vanshajpahwa.sonora.resources.state_error_title
import app.vanshajpahwa.sonora.resources.playing_next
import app.vanshajpahwa.sonora.resources.playlist
import app.vanshajpahwa.sonora.resources.playlist_is_empty
import app.vanshajpahwa.sonora.ui.component.AppSnackbar
import app.vanshajpahwa.sonora.ui.component.AppSnackbarMessage
import kotlinx.coroutines.flow.firstOrNull

// State cho tìm kiếm
data class SearchScreenState(
    val searchType: SearchType = SearchType.ALL,
    val searchAllResult: List<SearchResultType> = emptyList(),
    val searchSongsResult: List<SongsResult> = emptyList(),
    val searchVideosResult: List<VideosResult> = emptyList(),
    val searchAlbumsResult: List<AlbumsResult> = emptyList(),
    val searchArtistsResult: List<ArtistsResult> = emptyList(),
    val searchPlaylistsResult: List<PlaylistsResult> = emptyList(),
    val searchFeaturedPlaylistsResult: List<PlaylistsResult> = emptyList(),
    val searchPodcastsResult: List<PlaylistsResult> = emptyList(),
    val suggestQueries: List<String> = emptyList(),
    val suggestYTItems: List<SearchResultType> = emptyList(),
)

// Loại tìm kiếm
enum class SearchType {
    ALL,
    SONGS,
    VIDEOS,
    ALBUMS,
    ARTISTS,
    PLAYLISTS,
    FEATURED_PLAYLISTS,
    PODCASTS,
}

fun SearchType.toStringRes(): StringResource =
    when (this) {
        SearchType.ALL -> Res.string.all
        SearchType.SONGS -> Res.string.songs
        SearchType.VIDEOS -> Res.string.videos
        SearchType.ALBUMS -> Res.string.albums
        SearchType.ARTISTS -> Res.string.artists
        SearchType.PLAYLISTS -> Res.string.playlists
        SearchType.FEATURED_PLAYLISTS -> Res.string.featured_playlists
        SearchType.PODCASTS -> Res.string.podcasts
    }

// UI state cho tìm kiếm
sealed class SearchScreenUIState {
    object Empty : SearchScreenUIState()

    object Loading : SearchScreenUIState()

    object Success : SearchScreenUIState()

    object Error : SearchScreenUIState()
}

class SearchViewModel(
    private val dataStoreManager: DataStoreManager,
    private val searchRepository: SearchRepository,
    private val homeRepository: HomeRepository,
    private val commonRepository: CommonRepository,
    private val moodArtworkStore: MoodArtworkStore,
    private val songRepository: SongRepository,
    private val artistRepository: ArtistRepository,
) : BaseViewModel() {
    // The Search screen's query and view. Held here rather than in the screen's saved state,
    // which does not survive leaving the tab, so coming back shows the same search. This view
    // model is a single and lives as long as the app.
    val searchTextState = mutableStateOf("")
    val searchSubmittedState = mutableStateOf(false)
    val searchExpandedState = mutableStateOf(false)
    val searchUITypeState = mutableStateOf(SearchUIType.EMPTY)

    /**
     * Matches from the user's own library, shown above the network results.
     *
     * Search only ever asked YouTube, so with no connection it returned nothing, and even online a
     * song downloaded a minute earlier could not be found without a round trip. This reads Room, so
     * it answers instantly and keeps answering offline.
     *
     * Debounced because it runs on every keystroke, and flatMapLatest so an earlier query's results
     * cannot arrive after a later one's and overwrite them.
     */
    private val _localQuery = MutableStateFlow("")

    @OptIn(kotlinx.coroutines.FlowPreview::class, kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val localResults: StateFlow<List<SongEntity>> =
        _localQuery
            .debounce(LOCAL_SEARCH_DEBOUNCE_MS)
            .flatMapLatest { query ->
                if (query.isBlank()) {
                    flowOf(emptyList())
                } else {
                    songRepository.searchLocalSongs(query, LOCAL_SEARCH_LIMIT)
                }
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun searchLocal(query: String) {
        _localQuery.value = query
    }

    /**
     * Things the user actually opened, newest first, rather than the words they typed.
     *
     * Search history is a list of raw strings with no type, which is why it can only ever be drawn as
     * text with a delete button beside it. These are real entities, so each one keeps its artwork and
     * knows whether it is an artist, a song, an album or a playlist, and tapping one returns straight
     * to that page instead of running the search again.
     */
    private val _recentlyOpened: MutableStateFlow<List<RecentlyType>> = MutableStateFlow(emptyList())
    val recentlyOpened: StateFlow<List<RecentlyType>> get() = _recentlyOpened.asStateFlow()

    private var recentlyOpenedJob: Job? = null

    /** The source is a one-off read, so the landing page asks again each time it is shown. */
    fun refreshRecentlyOpened() {
        recentlyOpenedJob?.cancel()
        recentlyOpenedJob =
            viewModelScope.launch {
                commonRepository.getAllRecentData().collectLatest { data ->
                    _recentlyOpened.value = data
                }
            }
    }
    private val _searchScreenUIState = MutableStateFlow<SearchScreenUIState>(SearchScreenUIState.Empty)
    val searchScreenUIState: StateFlow<SearchScreenUIState> get() = _searchScreenUIState.asStateFlow()

    private val _searchScreenState = MutableStateFlow(SearchScreenState())
    val searchScreenState: StateFlow<SearchScreenState> get() = _searchScreenState.asStateFlow()

    private val _searchHistory: MutableStateFlow<List<String>> = MutableStateFlow(emptyList())
    val searchHistory: StateFlow<List<String>> get() = _searchHistory.asStateFlow()

    /** Browse categories shown on the empty search screen, the way YouTube Music itself does. */
    private val _moodAndGenres: MutableStateFlow<Mood?> = MutableStateFlow(null)
    val moodAndGenres: StateFlow<Mood?> get() = _moodAndGenres.asStateFlow()

    /** Cover art per category params, filled in as tiles scroll into view. */
    // Backed by the shared store, so a cover fetched on Home is already here and vice versa.
    val moodArtwork: StateFlow<Map<String, String>> get() = moodArtworkStore.artwork

    private val playlistRepository: PlaylistRepository by inject()

    /** The main chart for the user's region, shown as "Trending" on the landing page; null hides the section. */
    private val _trending = MutableStateFlow<ChartTopTracks?>(null)
    val trending: StateFlow<ChartTopTracks?> get() = _trending.asStateFlow()

    private var trendingJob: Job? = null

    /**
     * Called when the landing page is shown. Nothing is fetched once the region's chart is held, and
     * a failed load is tried again on the next visit.
     */
    fun loadTrending() {
        if (trendingJob?.isActive == true) return
        trendingJob =
            viewModelScope.launch {
                val region = supportedChartRegion(dataStoreManager.location.first())
                if (_trending.value?.region == region) return@launch
                _trending.value =
                    loadChartTopTracks(
                        homeRepository = homeRepository,
                        playlistRepository = playlistRepository,
                        region = region,
                        viewString = getString(Res.string.view_count),
                    )
            }
    }

    /** Plays the trending chart from [index], with the rest of it queued behind. */
    fun playTrending(index: Int) {
        val chart = _trending.value ?: return
        playChartTracks(chart, index)
    }

    var regionCode: String? = null
    var language: String? = null

    init {
        viewModelScope.launch {
            regionCode = dataStoreManager.location.first()
            language = dataStoreManager.getString(SELECTED_LANGUAGE).first()
        }
        getSearchHistory()
        refreshRecentlyOpened()
        getMoodAndGenres()
    }

    /**
     * Fetched once for the app's lifetime — this ViewModel is a Koin `single`, and the category
     * list changes about as often as YouTube ships a new mood, so re-fetching on every visit to
     * the search tab would be pure waste.
     */
    private fun getMoodAndGenres() {
        if (_moodAndGenres.value != null) return
        viewModelScope.launch {
            homeRepository.getMoodAndMomentsData().collect { resource ->
                if (resource is Resource.Success) {
                    _moodAndGenres.value = resource.data
                }
            }
        }
    }

    /**
     * Resolve the cover for one category. Called from the tile itself, so only categories the user
     * actually scrolls to cost a request — [requestedArtwork] keeps a tile scrolling in and out of
     * view from firing it again.
     */
    fun loadMoodArtwork(params: String) = moodArtworkStore.load(params)

    private fun getSearchHistory() {
        viewModelScope.launch {
            searchRepository.getSearchHistory().collect { values ->
                if (values.isNotEmpty()) {
                    values.toQueryList().reversed().let { list ->
                        _searchHistory.value = list
                        log("Search history updated: $list")
                    }
                } else {
                    _searchHistory.value = emptyList()
                    log("Search history is empty")
                }
            }
        }
    }

    /** Puts [query] in the Search tab and searches for it, for a page that leads there or comes back. */
    fun openWith(
        query: String,
        type: SearchType = SearchType.ALL,
        addToHistory: Boolean = true,
    ) {
        searchTextState.value = query
        searchSubmittedState.value = true
        searchExpandedState.value = false
        searchUITypeState.value = SearchUIType.SEARCH_RESULTS
        if (addToHistory) insertSearchHistory(query)
        setSearchType(type)
        SearchType.entries.forEach { markSearched(it, query) }
        val found = lastFound?.takeIf { !addToHistory && it.first == query }?.second
        if (found == null) {
            searchAll(query)
        } else {
            _searchScreenState.value = found.copy(searchType = type)
            _searchScreenUIState.value = SearchScreenUIState.Success
        }
    }

    private companion object {
        /** Outlives the view model, so a search that comes back after turning the phone needs no network. */
        var lastFound: Pair<String, SearchScreenState>? = null
    }

    fun insertSearchHistory(query: String) {
        viewModelScope.launch {
            searchRepository.insertSearchHistory(SearchHistory(query = query)).collectLatest {
                Logger.d(tag, "Inserted search history: $query, $it")
                getSearchHistory()
            }
        }
    }

    fun deleteSearchHistory() {
        viewModelScope.launch {
            searchRepository.deleteSearchHistory()
            delay(1000)
            getSearchHistory()
        }
    }

    fun deleteSearchHistoryItem(query: String) {
        viewModelScope.launch {
            searchRepository.deleteSearchHistoryItem(query)
            getSearchHistory()
        }
    }

    fun searchSongs(query: String) {
        _searchScreenUIState.value = SearchScreenUIState.Loading
        viewModelScope.launch {
            searchRepository.getSearchDataSong(query).collect { values ->
                when (values) {
                    is Resource.Success -> {
                        values.data?.let { songsList ->
                            _searchScreenState.update { state ->
                                state.copy(searchSongsResult = songsList)
                            }
                        }
                        _searchScreenUIState.value = SearchScreenUIState.Success
                    }

                    is Resource.Error -> {
                        _searchScreenUIState.value = SearchScreenUIState.Error
                    }
                }
            }
        }
    }

    // YouTube's spelling correction for the last All search, shown as "Did you mean".
    private val _correction = MutableStateFlow<String?>(null)
    val correction: StateFlow<String?> get() = _correction.asStateFlow()
    private var correctionJob: Job? = null

    fun searchAll(query: String) {
        _searchScreenUIState.value = SearchScreenUIState.Loading
        _correction.value = null
        correctionJob?.cancel()
        correctionJob =
            viewModelScope.launch {
                searchRepository.getSearchCorrection(query).collect { _correction.value = it }
            }
        viewModelScope.launch {
            var song = ArrayList<SongsResult>()
            val video = ArrayList<VideosResult>()
            var album = ArrayList<AlbumsResult>()
            var artist = ArrayList<ArtistsResult>()
            var playlist = ArrayList<PlaylistsResult>()
            var featuredPlaylist = ArrayList<PlaylistsResult>()
            var podcast = ArrayList<PlaylistsResult>()
            val temp: ArrayList<SearchResultType> = ArrayList()
            var failures = 0

            val job1 =
                launch {
                    searchRepository.getSearchDataSong(query).collect { values ->
                        when (values) {
                            is Resource.Success -> values.data?.let { song = it }
                            is Resource.Error -> failures++
                        }
                    }
                }
            val job2 =
                launch {
                    searchRepository.getSearchDataArtist(query).collect { values ->
                        when (values) {
                            is Resource.Success -> values.data?.let { artist = it }
                            is Resource.Error -> failures++
                        }
                    }
                }
            val job3 =
                launch {
                    searchRepository
                        .getSearchDataAlbum(query)
                        .collect { values ->
                            when (values) {
                                is Resource.Success -> values.data?.let { album = it }
                                is Resource.Error -> failures++
                            }
                        }
                }
            val job4 =
                launch {
                    searchRepository.getSearchDataPlaylist(query).collect { values ->
                        when (values) {
                            is Resource.Success -> values.data?.let { playlist = it }
                            is Resource.Error -> failures++
                        }
                    }
                }
            val job5 =
                launch {
                    searchRepository.getSearchDataVideo(query).collect { values ->
                        when (values) {
                            is Resource.Success -> values.data?.let { video.addAll(it) }
                            is Resource.Error -> failures++
                        }
                    }
                }
            val job6 =
                launch {
                    searchRepository.getSearchDataFeaturedPlaylist(query).collect { values ->
                        when (values) {
                            is Resource.Success -> values.data?.let { featuredPlaylist = it }
                            is Resource.Error -> failures++
                        }
                    }
                }
            val job7 =
                launch {
                    searchRepository.getSearchDataPodcast(query).collect { values ->
                        when (values) {
                            is Resource.Success -> values.data?.let { podcast = it }
                            is Resource.Error -> failures++
                        }
                    }
                }
            job1.join()
            job2.join()
            job3.join()
            job4.join()
            job5.join()
            job6.join()
            job7.join()
            // Every category failing means no connection, not an empty result.
            if (failures == 7) {
                _searchScreenUIState.value = SearchScreenUIState.Error
                return@launch
            }

            try {
                if (artist.size >= 3) {
                    for (i in 0..2) {
                        temp += artist[i]
                    }
                    temp.addAll(song)
                    temp.addAll(video)
                    temp.addAll(album)
                    temp.addAll(playlist)
                    temp.addAll(featuredPlaylist)
                    temp.addAll(podcast)
                } else {
                    temp.addAll(artist)
                    temp.addAll(song)
                    temp.addAll(video)
                    temp.addAll(album)
                    temp.addAll(playlist)
                    temp.addAll(featuredPlaylist)
                    temp.addAll(podcast)
                }

                _searchScreenState.update { state ->
                    state.copy(
                        searchAllResult = temp,
                        searchSongsResult = song,
                        searchArtistsResult = artist,
                        searchAlbumsResult = album,
                        searchPlaylistsResult = playlist,
                        searchVideosResult = video,
                        searchFeaturedPlaylistsResult = featuredPlaylist,
                        searchPodcastsResult = podcast,
                    )
                }
                lastFound = query to _searchScreenState.value
                _searchScreenUIState.value = SearchScreenUIState.Success
            } catch (e: Exception) {
                e.printStackTrace()
                _searchScreenUIState.value = SearchScreenUIState.Error
            }
        }
    }

    private var suggestJob: Job? = null

    fun suggestQuery(query: String) {
        // One request per pause in typing; a slow reply to an older prefix must not overwrite newer suggestions.
        suggestJob?.cancel()
        suggestJob = viewModelScope.launch {
            delay(150)
            searchRepository.getSuggestQuery(query).collect { values ->
                when (values) {
                    // An empty or failed reply clears the list, so suggestions for an earlier
                    // query never stay on screen under a new one.
                    is Resource.Success -> {
                        val suggestData = values.data
                        _searchScreenState.update { state ->
                            state.copy(
                                suggestQueries = suggestData?.queries.orEmpty(),
                                suggestYTItems = preferSongs(suggestData?.recommendedItems.orEmpty()),
                            )
                        }
                    }

                    is Resource.Error -> {
                        log("Error fetching suggest queries: ${values.message}", LogLevel.ERROR)
                        _searchScreenState.update { state ->
                            state.copy(suggestQueries = emptyList(), suggestYTItems = emptyList())
                        }
                    }
                }
            }
        }
    }

    fun searchAlbums(query: String) {
        _searchScreenUIState.value = SearchScreenUIState.Loading
        viewModelScope.launch {
            searchRepository.getSearchDataAlbum(query).collect { values ->
                when (values) {
                    is Resource.Success -> {
                        values.data?.let { albumsList ->
                            _searchScreenState.update { state ->
                                state.copy(
                                    searchType = SearchType.ALBUMS,
                                    searchAlbumsResult = albumsList,
                                )
                            }
                        }
                        _searchScreenUIState.value = SearchScreenUIState.Success
                    }

                    is Resource.Error -> {
                        _searchScreenUIState.value = SearchScreenUIState.Error
                    }
                }
            }
        }
    }

    fun searchFeaturedPlaylist(query: String) {
        _searchScreenUIState.value = SearchScreenUIState.Loading
        viewModelScope.launch {
            searchRepository.getSearchDataFeaturedPlaylist(query).collect { values ->
                when (values) {
                    is Resource.Success -> {
                        values.data?.let { featuredPlaylistList ->
                            _searchScreenState.update { state ->
                                state.copy(
                                    searchType = SearchType.FEATURED_PLAYLISTS,
                                    searchFeaturedPlaylistsResult = featuredPlaylistList,
                                )
                            }
                        }
                        _searchScreenUIState.value = SearchScreenUIState.Success
                    }

                    is Resource.Error -> {
                        _searchScreenUIState.value = SearchScreenUIState.Error
                    }
                }
            }
        }
    }

    fun searchPodcast(query: String) {
        _searchScreenUIState.value = SearchScreenUIState.Loading
        viewModelScope.launch {
            searchRepository.getSearchDataPodcast(query).collect { values ->
                when (values) {
                    is Resource.Success -> {
                        values.data?.let { podcastList ->
                            _searchScreenState.update { state ->
                                state.copy(
                                    searchType = SearchType.PODCASTS,
                                    searchPodcastsResult = podcastList,
                                )
                            }
                        }
                        _searchScreenUIState.value = SearchScreenUIState.Success
                    }

                    is Resource.Error -> {
                        _searchScreenUIState.value = SearchScreenUIState.Error
                    }
                }
            }
        }
    }

    fun searchArtists(query: String) {
        _searchScreenUIState.value = SearchScreenUIState.Loading
        viewModelScope.launch {
            searchRepository.getSearchDataArtist(query).collect { values ->
                when (values) {
                    is Resource.Success -> {
                        values.data?.let { artistsList ->
                            _searchScreenState.update { state ->
                                state.copy(
                                    searchType = SearchType.ARTISTS,
                                    searchArtistsResult = artistsList,
                                )
                            }
                        }
                        _searchScreenUIState.value = SearchScreenUIState.Success
                    }

                    is Resource.Error -> {
                        _searchScreenUIState.value = SearchScreenUIState.Error
                    }
                }
            }
        }
    }

    fun searchPlaylists(query: String) {
        _searchScreenUIState.value = SearchScreenUIState.Loading
        viewModelScope.launch {
            searchRepository.getSearchDataPlaylist(query).collect { values ->
                when (values) {
                    is Resource.Success -> {
                        values.data?.let { playlistsList ->
                            _searchScreenState.update { state ->
                                state.copy(
                                    searchType = SearchType.PLAYLISTS,
                                    searchPlaylistsResult = playlistsList,
                                )
                            }
                        }
                        _searchScreenUIState.value = SearchScreenUIState.Success
                    }

                    is Resource.Error -> {
                        _searchScreenUIState.value = SearchScreenUIState.Error
                    }
                }
            }
        }
    }

    fun searchVideos(query: String) {
        _searchScreenUIState.value = SearchScreenUIState.Loading
        viewModelScope.launch {
            searchRepository.getSearchDataVideo(query).collect { values ->
                when (values) {
                    is Resource.Success -> {
                        values.data?.let { videosList ->
                            _searchScreenState.update { state ->
                                state.copy(
                                    searchType = SearchType.VIDEOS,
                                    searchVideosResult = videosList,
                                )
                            }
                        }
                        _searchScreenUIState.value = SearchScreenUIState.Success
                    }

                    is Resource.Error -> {
                        _searchScreenUIState.value = SearchScreenUIState.Error
                    }
                }
            }
        }
    }

    /**
     * What the artist top result shows beyond the search row: an audience line, the newest release
     * and the artist's popular songs.
     *
     * Search returns an artist as a name, a picture and endpoint ids, nothing more, so this is one
     * artist fetch, made only when an artist wins the top result. The card draws from the search row
     * at once and fills in when this lands.
     */
    private val _artistSpotlight = MutableStateFlow<ArtistSpotlight?>(null)
    val artistSpotlight: StateFlow<ArtistSpotlight?> = _artistSpotlight
    private var spotlightJob: Job? = null

    /** What this device knows about the artist top result: plays in local history and the follow. */
    private val _artistLocal = MutableStateFlow<ArtistLocalInfo?>(null)
    val artistLocal: StateFlow<ArtistLocalInfo?> = _artistLocal
    private var artistLocalJob: Job? = null

    fun loadArtistSpotlight(artist: ArtistsResult) {
        val channelId = artist.browseId
        refreshLikedSongIds()
        val held = _artistSpotlight.value?.takeIf { it.channelId == channelId }
        if (held != null) {
            // The fetch is kept, but plays and the follow may have changed since it was made.
            refreshArtistLocal(artist, held.followId)
            return
        }
        spotlightJob?.cancel()
        _artistSpotlight.value = null
        _artistLocal.value = null
        refreshArtistLocal(artist, null)
        spotlightJob =
            viewModelScope.launch {
                artistRepository.getArtistData(channelId).collect { browse ->
                    val data = browse.data
                    _artistSpotlight.value =
                        if (browse is Resource.Success && data != null) {
                            ArtistSpotlight(
                                channelId = channelId,
                                name = data.name,
                                subscribers = data.subscribers,
                                topSongs = data.songs?.results.orEmpty().take(5).map { it.toTrack() },
                                shuffle = data.shuffleId,
                                radio = data.radioId,
                                songsBrowseId = data.songs?.browseId,
                                followId = data.channelId?.takeIf { it.isNotBlank() } ?: channelId,
                                latestRelease = data.latestRelease(),
                            )
                        } else {
                            // Settles the loading state; without it the skeleton rows would stay.
                            ArtistSpotlight(channelId = channelId, name = "")
                        }
                    if (browse is Resource.Success) {
                        val pageId = data?.channelId
                        if (!pageId.isNullOrBlank() && pageId != channelId) refreshArtistLocal(artist, pageId)
                        fillSpotlightDurations(channelId, data?.songs?.browseId)
                    }
                }
            }
    }

    /**
     * Counts the played songs credited to [artist] and reads whether the artist is followed.
     *
     * YouTube issues more than one channel id for the same artist, so a song counts when its
     * credits carry the id from search, the id the artist page reports ([pageChannelId]), or the
     * artist's exact name.
     */
    private fun refreshArtistLocal(
        artist: ArtistsResult,
        pageChannelId: String?,
    ) {
        artistLocalJob?.cancel()
        artistLocalJob =
            viewModelScope.launch {
                val ids = setOfNotNull(artist.browseId, pageChannelId?.takeIf { it.isNotBlank() })
                val name = artist.artist.trim()
                val played =
                    songRepository.getRecentSong(PLAYED_SONGS_SCAN_LIMIT, 0).count { song ->
                        song.artistId.orEmpty().any { it in ids } ||
                            (name.isNotEmpty() && song.artistName.orEmpty().any { it.trim().equals(name, ignoreCase = true) })
                    }
                var followed = false
                for (id in ids) {
                    if (artistRepository.getArtistById(id).firstOrNull()?.followed == true) followed = true
                }
                _artistLocal.value = ArtistLocalInfo(channelId = artist.browseId, playedSongs = played, followed = followed)
            }
    }

    /**
     * Follow on the artist top result: the same stored flag the artist page sets, on the id that
     * page uses. Following updates a stored row, and an artist only ever seen in search has none.
     */
    fun toggleArtistFollow(artist: ArtistsResult) {
        val spotlight = _artistSpotlight.value?.takeIf { it.channelId == artist.browseId }
        val followId = spotlight?.followId ?: artist.browseId
        val current = _artistLocal.value?.takeIf { it.channelId == artist.browseId }
        val follow = current?.followed != true
        _artistLocal.value =
            (current ?: ArtistLocalInfo(channelId = artist.browseId, playedSongs = 0, followed = false)).copy(followed = follow)
        viewModelScope.launch {
            if (follow) {
                artistRepository.insertArtist(
                    ArtistEntity(
                        channelId = followId,
                        name = spotlight?.name?.takeIf { it.isNotBlank() } ?: artist.artist,
                        thumbnails = artist.thumbnails.lastOrNull()?.url,
                    ),
                )
                artistRepository.updateFollowedStatus(followId, 1)
            } else {
                // Either id may be the one that was followed.
                setOf(followId, artist.browseId).forEach { artistRepository.updateFollowedStatus(it, 0) }
            }
        }
    }

    /**
     * Running times for the artist's top songs.
     *
     * The artist page lists its songs without one. The song search for the same query usually holds
     * most of them, and the artist's own songs playlist, one more request, holds the rest.
     */
    private suspend fun fillSpotlightDurations(
        channelId: String,
        songsPlaylistId: String?,
    ) {
        val missing = { _artistSpotlight.value?.takeIf { it.channelId == channelId }?.topSongs.orEmpty().any { !it.hasDuration() } }
        if (!missing()) return
        val fromSearch = _searchScreenState.value.searchSongsResult.associate { it.videoId to (it.duration to it.durationSeconds) }
        applySpotlightDurations(channelId, fromSearch)
        if (!missing() || songsPlaylistId.isNullOrEmpty()) return
        var tracks: List<Track>? = null
        playlistRepository.getPlaylistData(songsPlaylistId, getString(Res.string.view_count)).collect { res ->
            if (tracks == null && res is Resource.Success) tracks = res.data?.let { it.first.tracks }
        }
        applySpotlightDurations(channelId, tracks.orEmpty().associate { it.videoId to (it.duration to it.durationSeconds) })
    }

    private fun applySpotlightDurations(
        channelId: String,
        durations: Map<String, Pair<String?, Int?>>,
    ) {
        _artistSpotlight.update { current ->
            if (current == null || current.channelId != channelId) {
                current
            } else {
                current.copy(
                    topSongs =
                        current.topSongs.map { song ->
                            val found = durations[song.videoId]
                            if (song.hasDuration() || found == null) {
                                song
                            } else {
                                song.copy(duration = found.first, durationSeconds = found.second)
                            }
                        },
                )
            }
        }
    }

    /** Start radio on the artist top result: the same radio the artist page starts. */
    fun startArtistRadio(artist: ArtistsResult) {
        val endpoint =
            _artistSpotlight.value?.takeIf { it.channelId == artist.browseId }?.radio
                ?: artist.radioId.takeIf { it.isNotBlank() }?.let { YouTubeWatchEndpoint(playlistId = it) }
                ?: return
        playEndpoint(endpoint, "\"${artist.artist}\" ${getStringBlocking(Res.string.radio)}")
    }

    /** The artist's own shuffle where YouTube offers one, otherwise the top songs in a random order. */
    fun shuffleArtist(artist: ArtistsResult) {
        val spotlight = _artistSpotlight.value?.takeIf { it.channelId == artist.browseId }
        val endpoint =
            spotlight?.shuffle
                ?: artist.shuffleId.takeIf { it.isNotBlank() }?.let { YouTubeWatchEndpoint(playlistId = it) }
        val label = "\"${artist.artist}\" ${getStringBlocking(Res.string.shuffle)}"
        if (endpoint != null) {
            playEndpoint(endpoint, label)
        } else if (spotlight != null) {
            playTracks(spotlight.topSongs.shuffled(), 0, label)
        }
    }

    /** One of the artist's top songs, with the rest of them queued behind it. */
    fun playSpotlightSong(
        spotlight: ArtistSpotlight,
        index: Int,
    ) {
        playTracks(spotlight.topSongs, index, "\"${spotlight.name}\" ${getStringBlocking(Res.string.popular)}")
    }

    private fun playTracks(
        tracks: List<Track>,
        index: Int,
        label: String,
    ) {
        val track = tracks.getOrNull(index) ?: return
        viewModelScope.launch {
            setQueueData(
                QueueData.Data(
                    listTracks = ArrayList(tracks),
                    firstPlayedTrack = track,
                    playlistId = null,
                    playlistName = label,
                    playlistType = PlaylistType.RADIO,
                    continuation = null,
                ),
            )
            loadMediaItem(track, Config.PLAYLIST_CLICK, index)
        }
    }

    private fun playEndpoint(
        endpoint: YouTubeWatchEndpoint,
        label: String,
    ) {
        viewModelScope.launch {
            songRepository.getRadioFromEndpoint(endpoint).collectLatest { res ->
                val data = res.data
                when (res) {
                    is Resource.Success if data != null && data.first.isNotEmpty() -> {
                        setQueueData(
                            QueueData.Data(
                                listTracks = data.first,
                                firstPlayedTrack = data.first.first(),
                                playlistId = endpoint.playlistId,
                                playlistName = label,
                                playlistType = PlaylistType.RADIO,
                                continuation = data.second,
                            ),
                        )
                        loadMediaItem(data.first.first(), Config.PLAYLIST_CLICK, 0)
                    }

                    else -> {
                        Logger.w(tag, "Radio from endpoint failed: ${res.message}")
                        makeToast(getString(Res.string.state_error_title))
                    }
                }
            }
        }
    }

    /**
     * Ids of the songs in Favourites, for the heart on a result row. Read in one query rather than
     * one per row, and read again whenever a like may have changed.
     */
    private val _likedSongIds = MutableStateFlow<Set<String>>(emptySet())
    val likedSongIds: StateFlow<Set<String>> = _likedSongIds
    private var likedSongsJob: Job? = null

    fun refreshLikedSongIds() {
        likedSongsJob?.cancel()
        likedSongsJob =
            viewModelScope.launch {
                _likedSongIds.value =
                    songRepository
                        .getLikedSongs()
                        .firstOrNull()
                        .orEmpty()
                        .map { it.videoId }
                        .toSet()
            }
    }

    /** The stored row of the song top result, if it has one: its play count and whether it is liked. */
    private val topSongId = MutableStateFlow<String?>(null)

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val topSongLocal: StateFlow<SongEntity?> =
        topSongId
            .flatMapLatest { id ->
                if (id.isNullOrEmpty()) flowOf<SongEntity?>(null) else songRepository.getSongAsFlow(id)
            }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun watchTopSong(videoId: String?) {
        topSongId.value = videoId
    }

    /** Like on the song top result. The like is an update, so a song never stored gets its row first. */
    fun toggleSongLike(track: Track) {
        viewModelScope.launch {
            val stored = songRepository.getSongById(track.videoId).firstOrNull()
            if (stored == null) insertTracks(listOf(track))
            songRepository.updateLikeStatus(track.videoId, if (stored?.liked == true) 0 else 1)
            refreshLikedSongIds()
        }
    }

    fun playNext(track: Track) {
        viewModelScope.launch {
            mediaPlayerHandler.playNext(track)
            AppSnackbar.show(AppSnackbarMessage(getString(Res.string.playing_next)))
        }
    }

    private val albumRepository: AlbumRepository by inject()

    // The last album and playlist fetched for a card, so Play, Shuffle and Save share one request.
    private var heldAlbum: Pair<String, AlbumBrowse>? = null
    private var heldPlaylist: Pair<String, Pair<PlaylistBrowse, String?>>? = null

    private suspend fun albumData(browseId: String): AlbumBrowse? {
        heldAlbum?.takeIf { it.first == browseId }?.let { return it.second }
        var found: AlbumBrowse? = null
        albumRepository.getAlbumData(browseId).collect { res ->
            if (found == null && res is Resource.Success) found = res.data
        }
        return found?.also { heldAlbum = browseId to it }
    }

    private suspend fun playlistData(browseId: String): Pair<PlaylistBrowse, String?>? {
        heldPlaylist?.takeIf { it.first == browseId }?.let { return it.second }
        var found: Pair<PlaylistBrowse, String?>? = null
        playlistRepository.getPlaylistData(browseId, getString(Res.string.view_count)).collect { res ->
            if (found == null && res is Resource.Success) found = res.data
        }
        return found?.also { heldPlaylist = browseId to it }
    }

    /** Plays an album from its first track, as the album page does, or in a random order. */
    fun playAlbum(
        browseId: String,
        shuffled: Boolean = false,
    ) {
        viewModelScope.launch {
            val album = albumData(browseId)
            if (album == null) {
                makeToast(getString(Res.string.error))
                return@launch
            }
            val tracks = if (shuffled) album.tracks.shuffled() else album.tracks
            val first = tracks.firstOrNull()
            if (first == null) {
                makeToast(getString(Res.string.playlist_is_empty))
                return@launch
            }
            setQueueData(
                QueueData.Data(
                    listTracks = ArrayList(tracks),
                    firstPlayedTrack = first,
                    playlistId = browseId.replaceFirst("VL", ""),
                    playlistName = "${getString(Res.string.album)} \"${album.title}\"",
                    sourceName = album.title,
                    playlistType = PlaylistType.PLAYLIST,
                    continuation = null,
                ),
            )
            loadMediaItem(first, Config.ALBUM_CLICK, 0)
        }
    }

    /** Plays a playlist from its first track, or shuffled through YouTube's own shuffle when it has one. */
    fun playPlaylist(
        browseId: String,
        shuffled: Boolean = false,
    ) {
        viewModelScope.launch {
            val data = playlistData(browseId)
            if (data == null) {
                makeToast(getString(Res.string.error))
                return@launch
            }
            val playlist = data.first
            val shuffleEndpoint = playlist.shuffleEndpoint
            if (shuffled && shuffleEndpoint != null) {
                playEndpoint(shuffleEndpoint, "\"${playlist.title}\" ${getString(Res.string.shuffle)}")
                return@launch
            }
            val tracks = if (shuffled) playlist.tracks.shuffled() else playlist.tracks
            val first = tracks.firstOrNull()
            if (first == null) {
                makeToast(getString(Res.string.playlist_is_empty))
                return@launch
            }
            setQueueData(
                QueueData.Data(
                    listTracks = ArrayList(tracks),
                    firstPlayedTrack = first,
                    playlistId = playlist.id,
                    playlistName = "${getString(Res.string.playlist)} \"${playlist.title}\"",
                    sourceName = playlist.title,
                    playlistType = PlaylistType.PLAYLIST,
                    continuation = if (shuffled) null else data.second,
                ),
            )
            loadMediaItem(first, Config.PLAYLIST_CLICK, 0)
        }
    }

    /** Browse id of the album or playlist top result when it is saved on this device, else null. */
    private val _savedCollectionId = MutableStateFlow<String?>(null)
    val savedCollectionId: StateFlow<String?> = _savedCollectionId
    private var savedCollectionJob: Job? = null

    /** The browse id of the album or playlist top result and how many songs it holds. */
    private val _collectionSongs = MutableStateFlow<Pair<String, Int>?>(null)
    val collectionSongs: StateFlow<Pair<String, Int>?> = _collectionSongs
    private var collectionSongsJob: Job? = null

    /** Search results leave out how many songs an album has, and give the views of some playlists instead. */
    fun loadCollectionSongs(result: SearchResultType) {
        val (id, fetch) =
            when (result) {
                is AlbumsResult -> result.browseId to suspend { albumData(result.browseId)?.tracks?.size }
                is PlaylistsResult -> {
                    if (result.itemCount.trim().toIntOrNull() != null || result.itemCount.contains("song", ignoreCase = true)) return
                    result.browseId to suspend { playlistData(result.browseId)?.first?.trackCount }
                }
                else -> return
            }
        if (_collectionSongs.value?.first == id) return
        collectionSongsJob?.cancel()
        collectionSongsJob =
            viewModelScope.launch {
                fetch()?.takeIf { it > 0 }?.let { _collectionSongs.value = id to it }
            }
    }

    /** Calls [onLoaded] with the songs of an album or playlist, to add them to the queue. */
    fun loadCollectionTracks(
        result: SearchResultType,
        onLoaded: (List<Track>) -> Unit,
    ) {
        viewModelScope.launch {
            val tracks =
                when (result) {
                    is AlbumsResult -> albumData(result.browseId)?.tracks
                    is PlaylistsResult -> playlistData(result.browseId)?.first?.tracks
                    else -> null
                }
            when {
                tracks == null -> makeToast(getString(Res.string.error))
                tracks.isEmpty() -> makeToast(getString(Res.string.playlist_is_empty))
                else -> onLoaded(tracks)
            }
        }
    }

    fun loadCollectionSaved(result: SearchResultType) {
        savedCollectionJob?.cancel()
        savedCollectionJob =
            viewModelScope.launch {
                _savedCollectionId.value =
                    when (result) {
                        is AlbumsResult -> result.browseId.takeIf { storedAlbum(result.browseId)?.liked == true }
                        is PlaylistsResult -> result.browseId.takeIf { storedPlaylist(result.browseId)?.liked == true }
                        else -> null
                    }
            }
    }

    private suspend fun storedAlbum(browseId: String): AlbumEntity? = albumRepository.getAlbum(browseId).firstOrNull()

    // A playlist is stored under the id its page reports, which may drop the browse prefix.
    private suspend fun storedPlaylist(browseId: String): PlaylistEntity? =
        playlistRepository.getPlaylist(browseId).firstOrNull()
            ?: playlistRepository.getPlaylist(browseId.removePrefix("VL")).firstOrNull()

    /**
     * Save on an album or playlist top result: the favourite its own page sets, kept in the local
     * database only. One never opened has no row to mark, so it is fetched and stored first.
     */
    fun toggleCollectionSaved(result: SearchResultType) {
        viewModelScope.launch {
            when (result) {
                is AlbumsResult -> {
                    val id = result.browseId
                    val stored = storedAlbum(id)
                    if (stored == null) {
                        val album = albumData(id)
                        if (album == null) {
                            makeToast(getString(Res.string.error))
                            return@launch
                        }
                        albumRepository.insertAlbum(album.toAlbumEntity(id)).firstOrNull()
                        insertTracks(album.tracks)
                    }
                    val save = stored?.liked != true
                    albumRepository.updateAlbumLiked(id, if (save) 1 else 0)
                    _savedCollectionId.value = if (save) id else null
                }

                is PlaylistsResult -> {
                    val id = result.browseId
                    val stored = storedPlaylist(id)
                    val rowId =
                        if (stored != null) {
                            stored.id
                        } else {
                            val playlist = playlistData(id)?.first
                            if (playlist == null) {
                                makeToast(getString(Res.string.error))
                                return@launch
                            }
                            playlistRepository.insertAndReplacePlaylist(playlist.toPlaylistEntity())
                            insertTracks(playlist.tracks)
                            playlist.id
                        }
                    val save = stored?.liked != true
                    playlistRepository.updatePlaylistLiked(rowId, if (save) 1 else 0)
                    _savedCollectionId.value = if (save) id else null
                }

                else -> Unit
            }
        }
    }

    // A saved album or playlist lists its tracks from the song table, and a like is an update,
    // so either needs the rows to exist. An existing row is left as it is.
    private suspend fun insertTracks(tracks: List<Track>) {
        tracks.forEach { track ->
            songRepository.insertSong(track.toSongEntity().copy(inLibrary = Config.REMOVED_SONG_DATE_TIME)).firstOrNull()
        }
    }

    fun setSearchType(searchType: SearchType) {
        _searchScreenState.update { state ->
            state.copy(searchType = searchType)
        }
    }

    // Each type keeps its own result list, so a chip must know which query its list was fetched for.
    private val searchedQueries = mutableMapOf<SearchType, String>()

    fun markSearched(
        type: SearchType,
        query: String,
    ) {
        searchedQueries[type] = query
    }

    fun searchedQuery(type: SearchType): String? = searchedQueries[type]
}

/** Long enough to skip most keystrokes, short enough that results feel immediate. */
private const val LOCAL_SEARCH_DEBOUNCE_MS = 150L

/** Enough to be useful as a header section without pushing the network results off screen. */
private const val LOCAL_SEARCH_LIMIT = 10

data class ArtistSpotlight(
    val channelId: String,
    val name: String,
    val subscribers: String? = null,
    val topSongs: List<Track> = emptyList(),
    val shuffle: YouTubeWatchEndpoint? = null,
    val radio: YouTubeWatchEndpoint? = null,
    // The playlist behind the artist page's own "See all" for songs.
    val songsBrowseId: String? = null,
    // The id the artist page stores and follows the artist under.
    val followId: String = channelId,
    val latestRelease: ArtistRelease? = null,
)

/** The newest single or album on an artist's page. Either one opens and plays as an album. */
data class ArtistRelease(
    val browseId: String,
    val title: String,
    val thumbnail: String?,
)

data class ArtistLocalInfo(
    val channelId: String,
    val playedSongs: Int,
    val followed: Boolean,
)

/** Enough rows to cover a long listening history in one read. */
private const val PLAYED_SONGS_SCAN_LIMIT = 10_000

private val RELEASE_YEAR = Regex("""\d{4}""")

private fun releaseYear(text: String): Int = RELEASE_YEAR.find(text)?.value?.toIntOrNull() ?: 0

/**
 * The page lists singles and albums newest first, each in its own shelf, so the newest release is
 * the head of one of them. A single wins a tie on the year, being the more frequent kind.
 */
private fun ArtistBrowse.latestRelease(): ArtistRelease? {
    val single = singles?.results?.firstOrNull()
    val album = albums?.results?.firstOrNull()
    return when {
        single != null && (album == null || releaseYear(single.year) >= releaseYear(album.year)) ->
            ArtistRelease(single.browseId, single.title, single.thumbnails.lastOrNull()?.url)

        album != null -> ArtistRelease(album.browseId, album.title, album.thumbnails.lastOrNull()?.url)

        else -> null
    }
}

private const val NEW_RELEASES_BROWSE_ID = "FEmusic_new_releases"

/** YouTube publishes charts for a fixed list of countries; anywhere else falls back to Global. */
fun supportedChartRegion(location: String): String = if (location in CHART_SUPPORTED_COUNTRY.items) location else "ZZ"

private fun Track.hasDuration(): Boolean = (durationSeconds ?: 0) > 0 || duration?.contains(':') == true

/**
 * Suggestions with a video left out when the same track is also there as a song.
 *
 * YouTube suggests a song and its music video as separate rows. They read as a duplicate, and the
 * song is the one to keep: it is the audio master, and the video often opens with a skit.
 */
internal fun preferSongs(items: List<SearchResultType>): List<SearchResultType> {
    val songs = items.filterIsInstance<SongsResult>()
    if (songs.isEmpty()) return items
    return items.filterNot { item ->
        item is VideosResult &&
            songs.any { song ->
                val songTitle = matchKey(song.title.orEmpty())
                songTitle.isNotEmpty() &&
                    songTitle == matchKey(item.title) &&
                    song.artists.orEmpty().any { a -> item.artists.orEmpty().any { b -> sameArtistName(a.name, b.name) } }
            }
    }
}

private val BRACKETED_ASIDE = Regex("""\(.*?\)|\[.*?]""")
private val NOT_LETTER_OR_DIGIT = Regex("""[^\p{L}\p{N}]+""")

/** Lower case letters and digits only, without asides such as "(Official Video)". */
private fun matchKey(text: String): String = text.lowercase().replace(BRACKETED_ASIDE, "").replace(NOT_LETTER_OR_DIGIT, "")

/**
 * Whether two credits name the same artist. YouTube spells one artist differently on a song and on
 * its video often enough (a doubled or dropped letter) that an exact match misses real pairs, so a
 * name of five letters or more may differ by one character.
 */
private fun sameArtistName(
    first: String,
    second: String,
): Boolean {
    val a = matchKey(first)
    val b = matchKey(second)
    if (a.isEmpty() || b.isEmpty()) return false
    if (a == b) return true
    val short = if (a.length <= b.length) a else b
    val long = if (a.length <= b.length) b else a
    if (short.length < 5 || long.length - short.length > 1) return false
    var i = 0
    while (i < short.length && short[i] == long[i]) i++
    return if (short.length == long.length) {
        short.substring(i + 1) == long.substring(i + 1)
    } else {
        short.substring(i) == long.substring(i + 1)
    }
}
