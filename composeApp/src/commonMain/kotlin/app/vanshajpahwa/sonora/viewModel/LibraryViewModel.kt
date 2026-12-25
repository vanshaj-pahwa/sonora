package app.vanshajpahwa.sonora.viewModel

import androidx.lifecycle.viewModelScope
import app.vanshajpahwa.common.Config
import androidx.compose.runtime.Immutable
import app.vanshajpahwa.common.LibraryChipType
import app.vanshajpahwa.common.LibraryPlaylistFilter
import app.vanshajpahwa.common.LibraryTab
import app.vanshajpahwa.domain.data.entities.AlbumEntity
import app.vanshajpahwa.domain.data.entities.DownloadState
import app.vanshajpahwa.domain.data.entities.LocalPlaylistEntity
import app.vanshajpahwa.domain.data.entities.PlaylistEntity
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.data.model.searchResult.playlists.PlaylistsResult
import app.vanshajpahwa.domain.data.type.PlaylistType
import app.vanshajpahwa.domain.data.type.RecentlyType
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.repository.AlbumRepository
import app.vanshajpahwa.domain.repository.ArtistRepository
import app.vanshajpahwa.domain.repository.CommonRepository
import app.vanshajpahwa.domain.repository.LocalPlaylistRepository
import app.vanshajpahwa.domain.repository.PlaylistRepository
import app.vanshajpahwa.domain.repository.PodcastRepository
import app.vanshajpahwa.domain.repository.SongRepository
import app.vanshajpahwa.domain.utils.LocalResource
import app.vanshajpahwa.domain.utils.Resource
import app.vanshajpahwa.domain.utils.collectResource
import app.vanshajpahwa.domain.utils.isRadioPlaylistId
import app.vanshajpahwa.domain.utils.toArrayListTrack
import app.vanshajpahwa.domain.utils.toSongEntity
import app.vanshajpahwa.sonora.viewModel.base.BaseViewModel
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.lastOrNull
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDateTime
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.add_to_queue
import app.vanshajpahwa.sonora.resources.added_local_playlist
import app.vanshajpahwa.sonora.resources.added_to_queue
import app.vanshajpahwa.sonora.resources.delete
import app.vanshajpahwa.sonora.resources.error
import app.vanshajpahwa.sonora.resources.playlist_is_empty
import app.vanshajpahwa.sonora.resources.synced
import app.vanshajpahwa.sonora.resources.syncing
import app.vanshajpahwa.sonora.resources.unsynced
import app.vanshajpahwa.sonora.resources.unsyncing
import app.vanshajpahwa.sonora.resources.updated
import app.vanshajpahwa.sonora.resources.updated_to_youtube_playlist
import app.vanshajpahwa.sonora.resources.updating
import app.vanshajpahwa.sonora.resources.youtube_liked_music

/** Several rows change together when a playlist is saved or synced; the lists are read once after. */
private const val PLAYLIST_CHANGE_SETTLE_MILLIS = 150L

class LibraryViewModel(
    private val dataStoreManager: DataStoreManager,
    private val songRepository: SongRepository,
    private val commonRepository: CommonRepository,
    private val playlistRepository: PlaylistRepository,
    private val localPlaylistRepository: LocalPlaylistRepository,
    private val albumRepository: AlbumRepository,
    private val podcastRepository: PodcastRepository,
    private val artistRepository: ArtistRepository,
) : BaseViewModel() {
    // Backing data for the shortcut cards at the top of the screen.
    //
    // Downloaded and Most Played carry the track list itself, not just a count, because their cards
    // show the artwork of what is inside. The other two only ever render a number, so they are
    // collected as counts and the song rows are never held in memory.
    private val _downloadedShortcut: MutableStateFlow<List<SongEntity>> = MutableStateFlow(emptyList())
    val downloadedShortcut: StateFlow<List<SongEntity>> get() = _downloadedShortcut.asStateFlow()

    private val _mostPlayedShortcut: MutableStateFlow<List<SongEntity>> = MutableStateFlow(emptyList())
    val mostPlayedShortcut: StateFlow<List<SongEntity>> get() = _mostPlayedShortcut.asStateFlow()

    private val _favoriteCount: MutableStateFlow<Int> = MutableStateFlow(0)
    val favoriteCount: StateFlow<Int> get() = _favoriteCount.asStateFlow()

    private val _followedCount: MutableStateFlow<Int> = MutableStateFlow(0)
    val followedCount: StateFlow<Int> get() = _followedCount.asStateFlow()

    init {
        viewModelScope.launch {
            commonRepository.observeDownloadedSongCount().distinctUntilChanged().collectLatest {
                _downloadedShortcut.value = songRepository.getDownloadedSongs().first().orEmpty()
            }
        }
        viewModelScope.launch {
            songRepository
                .getMostPlayedSongs()
                .map { songs -> songs.sortedByDescending { it.totalPlayTime } }
                .flowOn(Dispatchers.Default)
                .collectLatest { _mostPlayedShortcut.value = it }
        }
        viewModelScope.launch {
            commonRepository.observeLikedSongCount().collectLatest { _favoriteCount.value = it }
        }
        viewModelScope.launch {
            commonRepository.observeFollowedArtistCount().collectLatest { _followedCount.value = it }
        }
    }

    private val _currentTab: MutableStateFlow<LibraryTab> = MutableStateFlow(LibraryTab.LIBRARY)
    val currentTab: StateFlow<LibraryTab> get() = _currentTab.asStateFlow()

    // The filter the user picked last. The page shows All in its place while that filter has
    // nothing to list, and comes back to it without the choice being rewritten.
    private val _playlistFilter: MutableStateFlow<LibraryPlaylistFilter> = MutableStateFlow(LibraryPlaylistFilter.ALL)
    val playlistFilter: StateFlow<LibraryPlaylistFilter> get() = _playlistFilter.asStateFlow()

    // Raised after a song is taken off the list by hand, which need not change the newest date.
    private val recentEdits = MutableStateFlow(0)

    /** Changes when something new is opened or played, and not on every tick of a song's play time. */
    private val recentChanges = commonRepository.observeLatestRecentDate().distinctUntilChanged()

    /**
     * Read when there is something new to list. The last list stays up while the next one is read,
     * and while the page is away, so coming back shows it at once.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    val recentlyAdded: StateFlow<LocalResource<List<RecentlyType>>> =
        combine(recentChanges, dataStoreManager.loggedIn.distinctUntilChanged(), recentEdits) { _, loggedIn, _ ->
            loggedIn == DataStoreManager.TRUE
        }.mapLatest { signedIn -> readRecentlyAdded(signedIn) }
            .distinctUntilChanged()
            .map { LocalResource.Success(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LocalResource.Loading())

    private val _yourLocalPlaylist: MutableStateFlow<LocalResource<List<LocalPlaylistEntity>>> =
        MutableStateFlow(LocalResource.Loading())
    val yourLocalPlaylist: StateFlow<LocalResource<List<LocalPlaylistEntity>>> get() = _yourLocalPlaylist.asStateFlow()

    // Up to four song covers per local playlist id, for the collage on each playlist tile.
    private val _localPlaylistCovers: MutableStateFlow<Map<Long, List<String>>> = MutableStateFlow(emptyMap())
    val localPlaylistCovers: StateFlow<Map<Long, List<String>>> get() = _localPlaylistCovers.asStateFlow()

    private val _newPlaylistSources: MutableStateFlow<NewPlaylistSources> = MutableStateFlow(NewPlaylistSources())
    val newPlaylistSources: StateFlow<NewPlaylistSources> get() = _newPlaylistSources.asStateFlow()

    // The account's playlists are the one part of the Playlists list that needs the network, so
    // their loading and failing are kept apart from the list: the rows already read stay up.
    private val _youTubePlaylist: MutableStateFlow<List<PlaylistsResult>> = MutableStateFlow(emptyList())
    private val _youTubePlaylistLoading: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val youTubePlaylistLoading: StateFlow<Boolean> get() = _youTubePlaylistLoading.asStateFlow()

    /** True after a load that returned nothing: the request failed or the account has no playlists. */
    private val _youTubePlaylistMissing: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val youTubePlaylistMissing: StateFlow<Boolean> get() = _youTubePlaylistMissing.asStateFlow()

    private val _youTubeMixForYou: MutableStateFlow<LocalResource<List<PlaylistsResult>>> =
        MutableStateFlow(LocalResource.Loading())
    val youTubeMixForYou: StateFlow<LocalResource<List<PlaylistsResult>>> get() = _youTubeMixForYou.asStateFlow()

    private val _favoritePlaylist: MutableStateFlow<LocalResource<List<PlaylistType>>> =
        MutableStateFlow(LocalResource.Loading())
    val favoritePlaylist: StateFlow<LocalResource<List<PlaylistType>>> get() = _favoritePlaylist.asStateFlow()

    private val _favoritePodcasts: MutableStateFlow<LocalResource<List<PlaylistType>>> =
        MutableStateFlow(LocalResource.Loading())
    val favoritePodcasts: StateFlow<LocalResource<List<PlaylistType>>> get() = _favoritePodcasts.asStateFlow()

    private val _downloadedPlaylist: MutableStateFlow<LocalResource<List<PlaylistType>>> =
        MutableStateFlow(LocalResource.Loading())
    val downloadedPlaylist: StateFlow<LocalResource<List<PlaylistType>>> get() = _downloadedPlaylist.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val listCanvasSong: StateFlow<LocalResource<List<SongEntity>>> =
        recentChanges
            .mapLatest { songRepository.getCanvasSong(max = 5).first() }
            .distinctUntilChanged()
            .map { LocalResource.Success(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LocalResource.Loading())

    private val _accountThumbnail: MutableStateFlow<String?> = MutableStateFlow(null)
    val accountThumbnail: StateFlow<String?> get() = _accountThumbnail.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val youtubeLoggedIn = dataStoreManager.loggedIn.mapLatest { it == DataStoreManager.TRUE }

    /** Null until it has been read. */
    val signedIn: StateFlow<Boolean?> = youtubeLoggedIn.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** Gates the analytics entry point: with tracking off there is nothing for that screen to show. */
    val localTrackingEnabled = dataStoreManager.localTrackingEnabled.mapLatest { it == DataStoreManager.TRUE }
    val enableLiquidGlass = dataStoreManager.enableLiquidGlass.mapLatest { it == DataStoreManager.TRUE }

    /**
     * Every playlist the Playlists part can list, one row each, newest first. Rows with no date,
     * which are the account's playlists that are nowhere in the database, follow in the order
     * YouTube returned them.
     */
    val playlistRows: StateFlow<List<LibraryPlaylistRow>> =
        combine(
            _yourLocalPlaylist,
            _downloadedPlaylist,
            _favoritePlaylist,
            _youTubePlaylist,
            youtubeLoggedIn,
        ) { local, downloaded, saved, youTube, loggedIn ->
            mergeLibraryPlaylists(
                local = local.data.orEmpty(),
                downloaded = downloaded.data.orEmpty(),
                saved = saved.data.orEmpty(),
                youTube = if (loggedIn) youTube else emptyList(),
            )
        }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    init {
        viewModelScope.launch {
            val currentScreenJob =
                launch {
                    val tab = LibraryTab.fromStored(dataStoreManager.getString(KEY_TAB).first())
                    val filter = LibraryPlaylistFilter.fromStored(dataStoreManager.getString(KEY_PLAYLIST_FILTER).first())
                    // A value written before the page had parts names one of its old pages.
                    val old =
                        dataStoreManager.getString(KEY_OLD_SCREEN).first()?.let { LibraryChipType.fromStringValue(it) }
                    (tab ?: old?.toTab())?.let { _currentTab.value = it }
                    (filter ?: old?.toPlaylistFilter())?.let { _playlistFilter.value = it }
                }
            val cookieJob =
                launch {
                    dataStoreManager.cookie.distinctUntilChanged().collect {
                        _accountThumbnail.value = dataStoreManager.getString("AccountThumbUrl").first().takeIf { !it.isNullOrEmpty() }
                    }
                }
            currentScreenJob.join()
            cookieJob.join()
        }
    }

    init {
        getPlaylistFavorite()
        // Read again when a playlist or a download changes, and not on each visit to the page.
        viewModelScope.launch {
            commonRepository.observePlaylistChanges().collectLatest {
                delay(PLAYLIST_CHANGE_SETTLE_MILLIS)
                getLocalPlaylist()
                getDownloadedPlaylist()
            }
        }
    }

    fun setCurrentTab(tab: LibraryTab) {
        _currentTab.value = tab
        viewModelScope.launch {
            dataStoreManager.putString(KEY_TAB, tab.stored)
        }
    }

    fun setPlaylistFilter(filter: LibraryPlaylistFilter) {
        _playlistFilter.value = filter
        viewModelScope.launch {
            dataStoreManager.putString(KEY_PLAYLIST_FILTER, filter.stored)
        }
    }

    private suspend fun readRecentlyAdded(signedIn: Boolean): List<RecentlyType> {
        val temp = commonRepository.getAllRecentData().first().toMutableList()
        temp
            .find {
                it is PlaylistEntity && it.id.isRadioPlaylistId()
            }.let {
                temp.remove(it)
            }
        temp.removeIf { it is SongEntity && it.inLibrary == Config.REMOVED_SONG_DATE_TIME }
        if (signedIn) {
            temp.removeIf { it is PlaylistEntity && it.id == "LM" }
            temp.add(
                PlaylistEntity(
                    title = getString(Res.string.youtube_liked_music),
                    author = "YouTube Music",
                    id = "LM",
                    description = "PIN",
                    thumbnails = "https://www.gstatic.com/youtube/media/ytm/images/pbg/liked-songs-delhi-1200.png",
                    // A fixed date, so the pinned row compares equal from one read to the next.
                    inLibrary = Config.REMOVED_SONG_DATE_TIME,
                ),
            )
        }
        temp.reverse()
        return temp.toImmutableList()
    }

    private var youTubePlaylistJob: Job? = null

    /** Loads the account's playlists. With [onlyIfEmpty] a list already read is left alone. */
    fun getYouTubePlaylist(onlyIfEmpty: Boolean = false) {
        if (onlyIfEmpty && (_youTubePlaylist.value.isNotEmpty() || _youTubePlaylistLoading.value)) return
        youTubePlaylistJob?.cancel()
        _youTubePlaylistLoading.value = true
        youTubePlaylistJob =
            viewModelScope.launch {
                var received = false
                playlistRepository.getLibraryPlaylist().collect { data ->
                    received = true
                    // Null is a failed or an empty answer: the list read before is kept.
                    if (data != null) _youTubePlaylist.value = data
                    _youTubePlaylistMissing.value = data.isNullOrEmpty()
                    _youTubePlaylistLoading.value = false
                }
                if (!received) _youTubePlaylistMissing.value = true
                _youTubePlaylistLoading.value = false
            }
    }

    private val _playlistsRefreshing: MutableStateFlow<Boolean> = MutableStateFlow(false)
    val playlistsRefreshing: StateFlow<Boolean> get() = _playlistsRefreshing.asStateFlow()

    /** Reads every source of the Playlists list again, for a pull to refresh. */
    fun refreshPlaylists() {
        _playlistsRefreshing.value = true
        getLocalPlaylist()
        getDownloadedPlaylist()
        getPlaylistFavorite()
        if (signedIn.value == true) getYouTubePlaylist()
        viewModelScope.launch {
            // The database parts answer at once; held briefly so the indicator is seen to run.
            delay(REFRESH_SHOWN_MILLIS)
            _youTubePlaylistLoading.first { !it }
            _playlistsRefreshing.value = false
        }
    }

    fun getYouTubeMixedForYou() {
        _youTubeMixForYou.value = LocalResource.Loading()
        viewModelScope.launch {
            playlistRepository.getMixedForYou().collect { data ->
                _youTubeMixForYou.value = LocalResource.Success(data ?: emptyList())
            }
        }
    }

    private var favoritePlaylistJob: Job? = null

    /**
     * Favourited albums and playlists, as one live list.
     *
     * This used to collect the album flow and then start a SECOND collect on the playlist flow
     * inside it. Both are Room flows, which never complete, so the inner collect never returned and
     * the outer collector stayed parked on its first emission for the life of the screen. The
     * effect: favouriting an album from its detail page was written correctly and then never read
     * again, because the only collector that would have seen it was blocked.
     *
     * Two more faults came from the same shape. The accumulator was created outside the inner
     * collect, so every playlist emission appended to a list that already held the previous ones and
     * the page filled with duplicates. And each call launched another permanent collector, so
     * switching chips back and forth stacked them.
     *
     * combine fixes all three: one collector, both sources live, a fresh list per emission.
     */
    fun getPlaylistFavorite() {
        favoritePlaylistJob?.cancel()
        favoritePlaylistJob =
            viewModelScope.launch {
                combine(
                    albumRepository.getLikedAlbums(),
                    playlistRepository.getLikedPlaylists(),
                ) { albums, playlists ->
                    (albums + playlists).sortedByDescending { item ->
                        // Newest first. The original comparator was commented "descending" but
                        // compared ascending, so a just-favourited item landed at the bottom.
                        when (item) {
                            is AlbumEntity -> item.favoriteAt ?: item.inLibrary
                            is PlaylistEntity -> item.favoriteAt ?: item.inLibrary
                            else -> null
                        }
                    }
                }.collect { sorted ->
                    _favoritePlaylist.value = LocalResource.Success(sorted)
                }
            }
    }

    fun getFavoritePodcasts() {
        viewModelScope.launch {
            podcastRepository.getFavoritePodcasts().collectLatest { podcasts ->
                val sortedList = podcasts.sortedByDescending { it.favoriteTime }
                _favoritePodcasts.value = LocalResource.Success(sortedList)
            }
        }
    }

    private var localPlaylistJob: Job? = null

    // The list read before stays up while it is read again, so a reload never blanks the rows.
    fun getLocalPlaylist() {
        localPlaylistJob?.cancel()
        localPlaylistJob = viewModelScope.launch {
            localPlaylistRepository.getAllLocalPlaylists().collect { values ->
//                    _listLocalPlaylist.postValue(values)
                // Covers first, so a tile never draws its empty state before its collage.
                _localPlaylistCovers.value =
                    values.associate { playlist ->
                        playlist.id to localPlaylistRepository.getPlaylistCoverThumbnails(playlist.id, COLLAGE_COVERS)
                    }
                _yourLocalPlaylist.value = LocalResource.Success(values.reversed())
            }
        }
    }

    fun getDownloadedPlaylist() {
        viewModelScope.launch {
            playlistRepository.getAllDownloadedPlaylist().collect { values ->
                _downloadedPlaylist.value = LocalResource.Success(values)
            }
        }
    }

    /** Reads what a new playlist could start from: the current queue and the liked songs. */
    fun loadNewPlaylistSources() {
        viewModelScope.launch {
            val queue = queueSongs()
            val liked = songRepository.getLikedSongs().first()
            _newPlaylistSources.value =
                NewPlaylistSources(
                    queueCount = queue.size,
                    queueCovers = queue.previewCovers(),
                    likedCount = liked.size,
                    likedCovers = liked.previewCovers(),
                )
        }
    }

    private fun queueSongs(): List<SongEntity> =
        mediaPlayerHandler.queueData.value
            ?.data
            ?.listTracks
            .orEmpty()
            .map { it.toSongEntity() }
            .distinctBy { it.videoId }

    private fun List<SongEntity>.previewCovers(): List<String> =
        mapNotNull { it.thumbnails?.takeIf { url -> url.isNotBlank() } }.distinct().take(SOURCE_PREVIEW_COVERS)

    fun createPlaylist(
        title: String,
        source: NewPlaylistSource = NewPlaylistSource.Empty,
    ) {
        viewModelScope.launch {
            val songs: List<SongEntity> =
                when (source) {
                    NewPlaylistSource.Empty -> emptyList()
                    NewPlaylistSource.Queue -> queueSongs()
                    NewPlaylistSource.LikedSongs -> songRepository.getLikedSongs().first()
                }
            if (songs.isEmpty()) {
                val localPlaylistEntity = LocalPlaylistEntity(title = title)
                localPlaylistRepository
                    .insertLocalPlaylist(
                        localPlaylistEntity,
                        getString(Res.string.added_local_playlist),
                    ).lastOrNull()
                    ?.let {
                        log("Created playlist with id: $it")
                    }
            } else {
                val id = localPlaylistRepository.insertLocalPlaylistWithTracks(title, songs)
                log("Created playlist with id: $id and ${songs.size} songs")
            }
            getLocalPlaylist()
        }
    }

    fun deleteSong(videoId: String) {
        viewModelScope.launch {
            songRepository.setInLibrary(videoId, Config.REMOVED_SONG_DATE_TIME)
            songRepository.resetTotalPlayTime(videoId)
            recentEdits.update { it + 1 }
        }
    }

    fun clearYouTubePlaylist() {
        youTubePlaylistJob?.cancel()
        _youTubePlaylist.value = emptyList()
        _youTubePlaylistLoading.value = false
        _youTubePlaylistMissing.value = false
    }

    // What the menu of a local playlist does from the Playlists list. Each one reads the list again
    // when it is done, because the local playlists are read once and not observed.

    private fun runLocalPlaylistAction(
        message: String,
        action: () -> kotlinx.coroutines.flow.Flow<LocalResource<String>>,
    ) {
        showLoadingDialog(message)
        viewModelScope.launch {
            action().collectResource(
                onSuccess = {
                    makeToast(it)
                    hideLoadingDialog()
                    getLocalPlaylist()
                },
                onError = {
                    log("Playlist action failed: $it")
                    makeToast(getString(Res.string.error))
                    hideLoadingDialog()
                },
            )
        }
    }

    fun renameLocalPlaylist(
        id: Long,
        title: String,
    ) = runLocalPlaylistAction(getString(Res.string.updating)) {
        localPlaylistRepository.updateTitleLocalPlaylist(
            id,
            title,
            getString(Res.string.updated),
            getString(Res.string.updated_to_youtube_playlist),
            getString(Res.string.error),
        )
    }

    fun setLocalPlaylistCover(
        id: Long,
        uri: String,
    ) = runLocalPlaylistAction(getString(Res.string.updating)) {
        localPlaylistRepository.updateThumbnailLocalPlaylist(id, uri, getString(Res.string.updated))
    }

    fun deleteLocalPlaylist(id: Long) =
        runLocalPlaylistAction(getString(Res.string.delete)) {
            localPlaylistRepository.deleteLocalPlaylist(id, getString(Res.string.delete))
        }

    fun unsyncLocalPlaylist(id: Long) =
        runLocalPlaylistAction(getString(Res.string.unsyncing)) {
            localPlaylistRepository.unsyncLocalPlaylist(id, getString(Res.string.unsynced))
        }

    fun syncLocalPlaylist(id: Long) {
        showLoadingDialog(getString(Res.string.syncing))
        viewModelScope.launch {
            localPlaylistRepository
                .syncLocalPlaylistToYouTubePlaylist(id, getString(Res.string.synced), getString(Res.string.error))
                .collectResource(
                    onSuccess = {
                        makeToast(getString(Res.string.synced))
                        hideLoadingDialog()
                        getLocalPlaylist()
                    },
                    onError = {
                        log("Playlist action failed: $it")
                        makeToast(getString(Res.string.error))
                        hideLoadingDialog()
                        // A sync that stopped part way must not leave the playlist marked as syncing.
                        viewModelScope.launch {
                            localPlaylistRepository
                                .updateSyncState(id, LocalPlaylistEntity.YouTubeSyncState.NotSynced, getString(Res.string.synced))
                                .collectResource(onSuccess = { getLocalPlaylist() })
                        }
                    },
                )
        }
    }

    fun updateSyncedLocalPlaylist(id: Long) {
        showLoadingDialog(getString(Res.string.syncing))
        viewModelScope.launch {
            localPlaylistRepository.updateListTrackSynced(id).collectLatest { done ->
                if (done) {
                    makeToast(getString(Res.string.updated))
                    getLocalPlaylist()
                }
                hideLoadingDialog()
            }
        }
    }

    fun addLocalPlaylistToQueue(id: Long) {
        viewModelScope.launch {
            showLoadingDialog(getString(Res.string.add_to_queue))
            val tracks = localPlaylistRepository.getFullPlaylistTracks(id = id)
            if (tracks.isNotEmpty()) {
                mediaPlayerHandler.loadMoreCatalog(tracks.toArrayListTrack(), true)
                makeToast(getString(Res.string.added_to_queue))
            } else {
                makeToast(getString(Res.string.playlist_is_empty))
            }
            hideLoadingDialog()
        }
    }

    private companion object {
        const val COLLAGE_COVERS = 4
        const val SOURCE_PREVIEW_COVERS = 4
        const val REFRESH_SHOWN_MILLIS = 400L
        const val KEY_TAB = "library_tab"
        const val KEY_PLAYLIST_FILTER = "library_playlist_filter"
        const val KEY_OLD_SCREEN = "library_current_screen"
    }
}

/** The order a playlist that sits in several lists is named in: the most specific to the user first. */
private val PLAYLIST_LABEL_ORDER =
    listOf(
        LibraryPlaylistFilter.MINE,
        LibraryPlaylistFilter.DOWNLOADED,
        LibraryPlaylistFilter.SAVED,
        LibraryPlaylistFilter.YOUTUBE,
    )

/**
 * One playlist or album of the Library playlists list.
 *
 * [sources] holds every list it is part of and the item that list would open. [songCount] is null
 * when no source knows it, and [date] is null for an item only the account feed lists.
 */
@Immutable
data class LibraryPlaylistRow(
    val key: String,
    val sources: Map<LibraryPlaylistFilter, PlaylistType>,
    val isAlbum: Boolean,
    val downloaded: Boolean,
    val songCount: Int?,
    val date: LocalDateTime?,
) {
    /** The list this row is named after and opened from while [filter] is the one shown. */
    fun shownAs(filter: LibraryPlaylistFilter): LibraryPlaylistFilter =
        if (filter in sources) filter else PLAYLIST_LABEL_ORDER.first { it in sources }
}

// YouTube writes the same playlist id with and without this prefix.
private fun String.playlistKey(): String = removePrefix("VL")

/**
 * Joins the four playlist lists into one with no playlist twice. A YouTube playlist is one row
 * under its id wherever it comes from, and a local playlist synced to YouTube takes that id too.
 */
internal fun mergeLibraryPlaylists(
    local: List<LocalPlaylistEntity>,
    downloaded: List<PlaylistType>,
    saved: List<PlaylistType>,
    youTube: List<PlaylistsResult>,
): List<LibraryPlaylistRow> {
    val rows = LinkedHashMap<String, LibraryPlaylistRow>()

    fun add(
        key: String,
        filter: LibraryPlaylistFilter,
        item: PlaylistType,
        isDownloaded: Boolean,
        count: Int?,
        date: LocalDateTime?,
    ) {
        // A count of nothing is as likely to be unread as true, so it is not shown.
        val known = count?.takeIf { it > 0 }
        val existing = rows[key]
        rows[key] =
            if (existing == null) {
                LibraryPlaylistRow(key, mapOf(filter to item), item is AlbumEntity, isDownloaded, known, date)
            } else {
                existing.copy(
                    sources = if (filter in existing.sources) existing.sources else existing.sources + (filter to item),
                    downloaded = existing.downloaded || isDownloaded,
                    songCount = existing.songCount ?: known,
                    date = listOfNotNull(existing.date, date).maxOrNull(),
                )
            }
    }

    local.forEach { playlist ->
        val youTubeKey = playlist.youtubePlaylistId?.takeIf { it.isNotBlank() }?.playlistKey()
        // Two local playlists synced to one YouTube playlist stay two rows.
        val key = youTubeKey?.takeIf { it !in rows } ?: "local:${playlist.id}"
        val isDownloaded = playlist.downloadState == DownloadState.STATE_DOWNLOADED
        add(key, LibraryPlaylistFilter.MINE, playlist, isDownloaded, playlist.tracks?.size, playlist.inLibrary)
        if (isDownloaded) add(key, LibraryPlaylistFilter.DOWNLOADED, playlist, true, null, playlist.downloadedAt)
    }

    fun addStored(
        filter: LibraryPlaylistFilter,
        item: PlaylistType,
    ) {
        when (item) {
            is AlbumEntity ->
                add(
                    key = "album:${item.browseId}",
                    filter = filter,
                    item = item,
                    isDownloaded = item.downloadState == DownloadState.STATE_DOWNLOADED,
                    count = item.trackCount,
                    date =
                        if (filter == LibraryPlaylistFilter.DOWNLOADED) {
                            item.downloadedAt ?: item.inLibrary
                        } else {
                            item.favoriteAt ?: item.inLibrary
                        },
                )

            is PlaylistEntity ->
                add(
                    key = item.id.playlistKey(),
                    filter = filter,
                    item = item,
                    isDownloaded = item.downloadState == DownloadState.STATE_DOWNLOADED,
                    count = item.trackCount.takeIf { it > 0 } ?: item.tracks?.size,
                    date =
                        if (filter == LibraryPlaylistFilter.DOWNLOADED) {
                            item.downloadedAt ?: item.inLibrary
                        } else {
                            item.favoriteAt ?: item.inLibrary
                        },
                )

            else -> Unit
        }
    }

    downloaded.forEach { addStored(LibraryPlaylistFilter.DOWNLOADED, it) }
    saved.forEach { addStored(LibraryPlaylistFilter.SAVED, it) }
    youTube.forEach { playlist ->
        add(
            key = playlist.browseId.playlistKey(),
            filter = LibraryPlaylistFilter.YOUTUBE,
            item = playlist,
            isDownloaded = false,
            count = playlist.itemCount.trim().toIntOrNull(),
            date = null,
        )
    }

    val (dated, undated) = rows.values.partition { it.date != null }
    return dated.sortedByDescending { it.date } + undated
}

/** What a new playlist is filled with when it is created. */
enum class NewPlaylistSource {
    Empty,
    Queue,
    LikedSongs,
}

/** Counts and a few covers for each non-empty way to start a playlist. */
data class NewPlaylistSources(
    val queueCount: Int = 0,
    val queueCovers: List<String> = emptyList(),
    val likedCount: Int = 0,
    val likedCovers: List<String> = emptyList(),
)