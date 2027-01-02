package app.vanshajpahwa.sonora.ui.screen.other

import app.vanshajpahwa.domain.spotify.SpotifyLink
import app.vanshajpahwa.sonora.ui.navigation.destination.library.SpotifyImportDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.search.SearchDestination
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.animation.AnimatedContent
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import app.vanshajpahwa.sonora.ui.component.pinnedBarBackground
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import app.vanshajpahwa.common.Config
import app.vanshajpahwa.domain.data.entities.AlbumEntity
import app.vanshajpahwa.domain.data.entities.ArtistEntity
import app.vanshajpahwa.domain.data.entities.PlaylistEntity
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.data.model.searchResult.albums.AlbumsResult
import app.vanshajpahwa.domain.data.model.searchResult.artists.ArtistsResult
import app.vanshajpahwa.domain.data.model.searchResult.playlists.PlaylistsResult
import app.vanshajpahwa.domain.data.model.searchResult.songs.SongsResult
import app.vanshajpahwa.domain.data.model.searchResult.videos.VideosResult
import app.vanshajpahwa.domain.data.type.RecentlyType
import app.vanshajpahwa.domain.data.type.SearchResultType
import app.vanshajpahwa.domain.mediaservice.handler.PlaylistType
import app.vanshajpahwa.domain.mediaservice.handler.QueueData
import app.vanshajpahwa.domain.utils.connectArtists
import app.vanshajpahwa.domain.utils.toSongEntity
import app.vanshajpahwa.domain.utils.toTrack
import app.vanshajpahwa.sonora.extension.getScreenSizeInfo
import app.vanshajpahwa.sonora.ui.component.RecentEntityRow
import app.vanshajpahwa.sonora.ui.component.CenterLoadingBox
import app.vanshajpahwa.sonora.ui.component.MoodCategoryCard
import app.vanshajpahwa.sonora.extension.getStringBlocking
import app.vanshajpahwa.sonora.ui.component.ArtistFullWidthItems
import app.vanshajpahwa.sonora.ui.component.Choice
import app.vanshajpahwa.sonora.ui.component.ChoiceChipRow
import app.vanshajpahwa.sonora.ui.component.EndOfPage
import app.vanshajpahwa.sonora.ui.component.ErrorState
import app.vanshajpahwa.sonora.ui.component.NoResultsState
import app.vanshajpahwa.sonora.ui.component.OfflineCard
import app.vanshajpahwa.sonora.ui.component.rememberIsOffline
import app.vanshajpahwa.sonora.ui.component.GlassPageBody
import app.vanshajpahwa.sonora.ui.component.glassPageCardFill
import app.vanshajpahwa.sonora.ui.component.glassSearchFieldBackground
import app.vanshajpahwa.sonora.ui.component.rememberGlassTheme
import app.vanshajpahwa.sonora.expect.ui.rememberBackdrop
import app.vanshajpahwa.sonora.ui.component.NowPlayingBottomSheet
import app.vanshajpahwa.sonora.ui.component.PlaylistBottomSheet
import app.vanshajpahwa.sonora.ui.component.PlaylistFullWidthItems
import app.vanshajpahwa.sonora.ui.component.ShimmerSearchItem
import app.vanshajpahwa.sonora.ui.component.SongFullWidthItems
import app.vanshajpahwa.sonora.ui.component.ThumbnailShape
import app.vanshajpahwa.sonora.ui.component.ThumbnailSlot
import app.vanshajpahwa.sonora.ui.component.ThumbnailSlotGlyph
import app.vanshajpahwa.sonora.ui.component.RippleIconButton
import app.vanshajpahwa.sonora.ui.component.songClickable
import app.vanshajpahwa.sonora.ui.icon.MoreVert
import app.vanshajpahwa.sonora.ui.icon.ArrowBackIosNew
import app.vanshajpahwa.sonora.ui.icon.ArrowForwardIos
import app.vanshajpahwa.sonora.ui.icon.ArrowUpLeft
import app.vanshajpahwa.sonora.ui.icon.Close
import app.vanshajpahwa.sonora.ui.icon.Mic
import app.vanshajpahwa.sonora.expect.ui.rememberVoiceSearchController
import app.vanshajpahwa.sonora.ui.icon.History
import app.vanshajpahwa.sonora.ui.icon.Search
import app.vanshajpahwa.sonora.ui.icon.Settings
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.navigation.destination.home.SettingsDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.library.LibraryDynamicPlaylistDestination
import app.vanshajpahwa.sonora.ui.screen.library.LibraryDynamicPlaylistType
import app.vanshajpahwa.sonora.ui.navigation.destination.home.MoodDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.AlbumDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.ArtistDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.PlaylistDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.PodcastDestination
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.SearchScreenUIState
import app.vanshajpahwa.sonora.viewModel.SearchType
import app.vanshajpahwa.sonora.ui.component.HomeSectionHeader
import app.vanshajpahwa.sonora.resources.see_all
import app.vanshajpahwa.sonora.resources.search_top_songs
import app.vanshajpahwa.sonora.viewModel.SearchViewModel
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import app.vanshajpahwa.sonora.viewModel.UIEvent
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import app.vanshajpahwa.sonora.viewModel.toStringRes
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.albums
import app.vanshajpahwa.sonora.resources.artists
import app.vanshajpahwa.sonora.resources.clear
import app.vanshajpahwa.sonora.resources.clear_search_history
import app.vanshajpahwa.sonora.resources.recent_searches
import app.vanshajpahwa.sonora.resources.did_you_mean
import app.vanshajpahwa.sonora.resources.search_placeholder
import app.vanshajpahwa.sonora.ui.navigation.destination.home.ChartsDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.home.MoodsGenresDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.CatalogDestination
import app.vanshajpahwa.sonora.resources.in_search
import app.vanshajpahwa.sonora.resources.in_your_library
import app.vanshajpahwa.sonora.resources.playlists
import app.vanshajpahwa.sonora.resources.recently
import app.vanshajpahwa.sonora.resources.hide
import app.vanshajpahwa.sonora.resources.recently_played
import app.vanshajpahwa.sonora.resources.songs
import app.vanshajpahwa.sonora.resources.podcasts
import app.vanshajpahwa.sonora.resources.search_for
import app.vanshajpahwa.sonora.resources.navigate_back
import app.vanshajpahwa.sonora.resources.search_edit_suggestion
import app.vanshajpahwa.sonora.resources.search_voice
import app.vanshajpahwa.sonora.resources.settings
import app.vanshajpahwa.sonora.resources.song
import app.vanshajpahwa.sonora.resources.album
import app.vanshajpahwa.sonora.resources.artist
import app.vanshajpahwa.sonora.resources.playlist
import app.vanshajpahwa.sonora.resources.video
import app.vanshajpahwa.sonora.resources.videos
import app.vanshajpahwa.sonora.resources.what_do_you_want_to_listen_to
import app.vanshajpahwa.sonora.ui.component.PlainIconButton

@OptIn(ExperimentalMaterial3Api::class, ExperimentalHazeMaterialsApi::class)
@Composable
fun SearchScreen(
    searchViewModel: SearchViewModel = koinInject(),
    sharedViewModel: SharedViewModel = koinInject(),
    navController: NavController,
    onScrolling: (onTop: Boolean) -> Unit = {},
) {
    // Search never collapses the bar. Reporting it here also clears a collapsed state carried
    // over from the tab the user came from.
    LaunchedEffect(Unit) { onScrolling(true) }
    val uriHandler = LocalUriHandler.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val searchScreenState by searchViewModel.searchScreenState.collectAsStateWithLifecycle()
    val localResults by searchViewModel.localResults.collectAsStateWithLifecycle()
    val correction by searchViewModel.correction.collectAsStateWithLifecycle()
    val uiState by searchViewModel.searchScreenUIState.collectAsStateWithLifecycle()
    val searchHistory by searchViewModel.searchHistory.collectAsStateWithLifecycle()
    fun searchByType(
        type: SearchType,
        query: String,
    ) {
        if (type == SearchType.ALL) {
            SearchType.entries.forEach { searchViewModel.markSearched(it, query) }
        } else {
            searchViewModel.markSearched(type, query)
        }
        when (type) {
            SearchType.ALL -> searchViewModel.searchAll(query)
            SearchType.SONGS -> searchViewModel.searchSongs(query)
            SearchType.VIDEOS -> searchViewModel.searchVideos(query)
            SearchType.ALBUMS -> searchViewModel.searchAlbums(query)
            SearchType.ARTISTS -> searchViewModel.searchArtists(query)
            SearchType.PLAYLISTS -> searchViewModel.searchPlaylists(query)
            SearchType.FEATURED_PLAYLISTS -> searchViewModel.searchFeaturedPlaylist(query)
            SearchType.PODCASTS -> searchViewModel.searchPodcast(query)
        }
    }
    val recentlyOpened by searchViewModel.recentlyOpened.collectAsStateWithLifecycle()
    val moodAndGenres by searchViewModel.moodAndGenres.collectAsStateWithLifecycle()
    val trending by searchViewModel.trending.collectAsStateWithLifecycle()

    var searchUIType by searchViewModel.searchUITypeState
    var searchText by searchViewModel.searchTextState
    var isSearchSubmitted by searchViewModel.searchSubmittedState
    var isExpanded by searchViewModel.searchExpandedState

    // Turning the phone builds a new view model, so the page itself keeps the search on screen.
    var keptQuery by rememberSaveable { mutableStateOf("") }
    var keptType by rememberSaveable { mutableStateOf(SearchType.ALL) }
    LaunchedEffect(searchViewModel) {
        if (keptQuery.isNotEmpty() && searchText.isEmpty()) {
            searchViewModel.openWith(keptQuery, keptType, addToHistory = false)
        }
        combine(
            snapshotFlow { if (isSearchSubmitted) searchText else "" },
            searchViewModel.searchScreenState.map { it.searchType },
        ) { query, type -> query to type }.collect { (query, type) ->
            keptQuery = query
            keptType = type
        }
    }

    val focusRequester = remember { FocusRequester() }

    var isFocused by rememberSaveable { mutableStateOf(false) }

    // The Search shortcut asks for the field once. The request is cleared as it is taken, so
    // recomposing, rotating or coming back to this tab does not raise the keyboard again.
    val windowInfo = LocalWindowInfo.current
    LaunchedEffect(Unit) {
        sharedViewModel.searchFocusRequest.collect { requested ->
            if (!requested) return@collect
            sharedViewModel.searchFocusRequestHandled()
            // The keyboard is refused until the window has input focus, which a cold start only
            // gains after its first frames.
            snapshotFlow { windowInfo.isWindowFocused }.first { it }
            // Focus lands a frame after it is asked for, and asking before the field is attached
            // throws, so each attempt is guarded and checked on the next frame.
            var attempts = 0
            do {
                runCatching { focusRequester.requestFocus() }
                withFrameNanos { }
                attempts++
            } while (!isFocused && attempts < 10)
            keyboardController?.show()
        }
    }

    // The bar floats OVER the content (a Box, not a Column) so there is something behind it to
    // blur — same arrangement HomeScreen uses. Each branch owns a scroll state, hoisted here so
    // the bar can tell whether the branch currently on screen is scrolled away from the top.
    val hazeState = rememberHazeState(blurEnabled = true)
    val suggestionsState = rememberLazyListState()
    val historyState = rememberLazyListState()
    val exploreState = rememberLazyListState()
    val resultsState = rememberLazyListState()
    // Kept with the page, so coming back lays the list out under the bar from the first frame.
    var searchBarHeightPx by rememberSaveable { mutableIntStateOf(0) }
    val searchBarHeight = with(LocalDensity.current) { searchBarHeightPx.toDp() }
    val isContentAtTop by remember {
        derivedStateOf {
            when (searchUIType) {
                SearchUIType.EMPTY ->
                    exploreState.firstVisibleItemIndex == 0 && exploreState.firstVisibleItemScrollOffset == 0
                SearchUIType.SEARCH_HISTORY ->
                    historyState.firstVisibleItemIndex == 0 && historyState.firstVisibleItemScrollOffset == 0
                SearchUIType.SEARCH_SUGGESTIONS ->
                    suggestionsState.firstVisibleItemIndex == 0 && suggestionsState.firstVisibleItemScrollOffset == 0
                SearchUIType.SEARCH_RESULTS ->
                    resultsState.firstVisibleItemIndex == 0 && resultsState.firstVisibleItemScrollOffset == 0
            }
        }
    }

    val reloadDestination by sharedViewModel.reloadDestination.collectAsStateWithLifecycle()
    LaunchedEffect(reloadDestination) {
        if (reloadDestination != SearchDestination::class) return@LaunchedEffect
        when (searchUIType) {
            SearchUIType.EMPTY -> exploreState
            SearchUIType.SEARCH_HISTORY -> historyState
            SearchUIType.SEARCH_SUGGESTIONS -> suggestionsState
            SearchUIType.SEARCH_RESULTS -> resultsState
        }.animateScrollToItem(0)
        sharedViewModel.reloadDestinationDone()
    }

    var sheetSong by remember { mutableStateOf<SongEntity?>(null) }
    var showBottomSheet by remember { mutableStateOf(false) }
    var saveSong by remember { mutableStateOf<SongEntity?>(null) }
    var showVoiceSheet by remember { mutableStateOf(false) }
    val currentVideoId by searchViewModel.nowPlayingVideoId.collectAsStateWithLifecycle()
    val isPlayerPlaying by remember { sharedViewModel.controllerState.map { it.isPlaying } }.collectAsStateWithLifecycle(false)
    val artistSpotlight by searchViewModel.artistSpotlight.collectAsStateWithLifecycle()
    val useGlass = rememberGlassTheme(sharedViewModel)
    // The results and the glow behind them, sampled by the search block pinned over them.
    val pageBackdrop = rememberBackdrop(MaterialTheme.colorScheme.background)
    val pullToRefreshState = rememberPullToRefreshState()

    // A sheet opened over the keyboard sits underneath it, so anything that leaves the text field
    // for a result, a menu or a scroll closes the keyboard first.
    val hideKeyboardOnScroll =
        remember(focusManager) {
            object : NestedScrollConnection {
                override fun onPreScroll(
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    if (source == NestedScrollSource.UserInput && available.y != 0f) focusManager.clearFocus()
                    return Offset.Zero
                }
            }
        }

    var moreCollection by remember { mutableStateOf<SearchResultType?>(null) }
    moreCollection?.let { collection ->
        val album = collection as? AlbumsResult
        val playlist = collection as? PlaylistsResult
        PlaylistBottomSheet(
            onDismiss = { moreCollection = null },
            playlistId = album?.browseId ?: playlist?.browseId.orEmpty(),
            playlistName = album?.title ?: playlist?.title.orEmpty(),
            isYourYouTubePlaylist = false,
            onSaveToLocal = {},
            onAddToQueue = { searchViewModel.loadCollectionTracks(collection) { sharedViewModel.addListToQueue(ArrayList(it)) } },
        )
    }
    val onMoreClick: (SongEntity) -> Unit = { song ->
        focusManager.clearFocus()
        sheetSong = song
        showBottomSheet = true
    }

    val playFromSearch: (Track, String) -> Unit = { track, clickType ->
        focusManager.clearFocus()
        searchViewModel.setQueueData(
            QueueData.Data(
                listTracks = arrayListOf(track),
                firstPlayedTrack = track,
                playlistId = "RDAMVM${track.videoId}",
                playlistName = "\"${searchText}\" ${getStringBlocking(Res.string.in_search)}",
                playlistType = PlaylistType.RADIO,
                continuation = null,
            ),
        )
        searchViewModel.loadMediaItem(track, clickType)
    }

    val openRecent: (RecentlyType) -> Unit = { entity ->
        when (entity) {
            is ArtistEntity -> navController.navigate(ArtistDestination(entity.channelId))
            is AlbumEntity -> navController.navigate(AlbumDestination(entity.browseId))
            is PlaylistEntity -> navController.navigate(PlaylistDestination(entity.id))
            is SongEntity -> {
                val track = entity.toTrack()
                searchViewModel.setQueueData(
                    QueueData.Data(
                        listTracks = arrayListOf(track),
                        firstPlayedTrack = track,
                        playlistId = "RDAMVM${entity.videoId}",
                        playlistName = entity.title,
                        playlistType = PlaylistType.RADIO,
                        continuation = null,
                    ),
                )
                searchViewModel.loadMediaItem(track, type = Config.SONG_CLICK)
            }
            else -> Unit
        }
    }

    // Runs a search from a row that names a past query, as if it had been typed and submitted.
    val runQuery: (String) -> Unit = { query ->
        searchText = query
        focusManager.clearFocus()
        isSearchSubmitted = true
        searchViewModel.insertSearchHistory(query)
        searchByType(searchScreenState.searchType, query)
    }

    val isOffline = rememberIsOffline()
    val openDownloaded: () -> Unit = {
        focusManager.clearFocus()
        navController.navigate(
            LibraryDynamicPlaylistDestination(
                type = LibraryDynamicPlaylistType.Downloaded.toStringParams(),
            ),
        )
    }

    LaunchedEffect(searchText) {
        if (isFocused) {
            isSearchSubmitted = false
            isExpanded = true
        }
        if (searchText.isNotEmpty() && isFocused) {
            searchViewModel.suggestQuery(searchText)
        }
        // Runs on every keystroke, unlike the network search which waits for submit. Reading Room
        // is cheap and it is the only search that works with no connection.
        searchViewModel.searchLocal(searchText)
    }

    LaunchedEffect(isSearchSubmitted) {
        if (isSearchSubmitted) {
            isExpanded = false
        }
    }

    LaunchedEffect(isFocused) {
        if (isFocused) {
            isExpanded = true
        }
    }

    // isExpanded is the search session, and it is the only thing this needs to read.
    //
    // The history branch used to require isFocused as well, which tied the list to the text field's
    // keyboard focus: dismissing the keyboard, or touching the list to scroll it, dropped focus and
    // the whole screen fell through to EMPTY. The history the user was reading vanished under their
    // finger and only came back by tapping the field again.
    //
    // isExpanded already models the intent properly. It is set when the field is focused and cleared
    // when a search is submitted, so the history now survives losing focus and the user can either
    // keep typing or pick a row.
    LaunchedEffect(isExpanded, searchText) {
        searchUIType =
            if (searchText.isNotEmpty() && isExpanded) {
                SearchUIType.SEARCH_SUGGESTIONS
            } else if (isExpanded) {
                SearchUIType.SEARCH_HISTORY
            } else if (searchText.isEmpty()) {
                SearchUIType.EMPTY
            } else {
                SearchUIType.SEARCH_RESULTS
            }
    }

    if (showBottomSheet) {
        NowPlayingBottomSheet(
            onDismiss = {
                showBottomSheet = false
                sheetSong = null
            },
            navController = navController,
            song = sheetSong,
        )
    }

    // Save on the top result: the same playlist picker the song sheet offers, opened directly.
    saveSong?.let { song ->
        NowPlayingBottomSheet(
            onDismiss = { saveSong = null },
            navController = navController,
            song = song,
            startInAddToPlaylist = true,
        )
    }

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .nestedScroll(hideKeyboardOnScroll)
                .background(Color.Transparent),
    ) {
        // Content scrolls under the bar (it is the haze source), so it needs top padding
        // equal to the bar's measured height to keep its first item clear of it.
        GlassPageBody(useGlass, pageBackdrop, Modifier.fillMaxSize()) {
            Crossfade(
                targetState = searchUIType,
                modifier = Modifier.fillMaxSize().hazeSource(hazeState),
            ) {
                when (it) {
                    SearchUIType.SEARCH_SUGGESTIONS -> {
                        LazyColumn(
                            state = suggestionsState,
                            contentPadding = PaddingValues(top = searchBarHeight, bottom = 10.dp),
                        ) {
                            val typed = searchText.trim()
                            val historyMatches =
                                searchHistory
                                    .filter { it.startsWith(typed, ignoreCase = true) && !it.equals(typed, ignoreCase = true) }
                                    .take(3)
                            items(historyMatches, key = { "history_$it" }) { historyItem ->
                                SuggestQueryRow(
                                    text = historyItem,
                                    typed = typed,
                                    isHistory = true,
                                    onClick = {
                                        searchText = historyItem
                                        focusManager.clearFocus()
                                        isSearchSubmitted = true
                                        searchViewModel.insertSearchHistory(historyItem)
                                        searchByType(searchScreenState.searchType, historyItem)
                                    },
                                    onFill = {
                                        searchText = historyItem
                                        focusRequester.requestFocus()
                                    },
                                )
                            }
                            items(searchScreenState.suggestYTItems) { item ->
                                SuggestItemRow(
                                    searchResult = item,
                                    onMoreClick = {
                                        when (item) {
                                            is SongsResult -> onMoreClick(item.toTrack().toSongEntity())
                                            is VideosResult -> onMoreClick(item.toTrack().toSongEntity())
                                            else -> Unit
                                        }
                                    },
                                    onItemClick = { item ->
                                        focusManager.clearFocus()
                                        keyboardController?.hide()
                                        // Record the query here too, not only on submit.
                                        //
                                        // This branch is the one that opens a suggested song, artist,
                                        // album or playlist straight from the dropdown, and it wrote
                                        // nothing. Typing "ap dhillon" and tapping the song that appeared
                                        // therefore played the track and left no trace in history, which
                                        // is why the list held a single entry: only searches finished by
                                        // pressing enter were ever saved.
                                        if (searchText.isNotBlank()) {
                                            searchViewModel.insertSearchHistory(searchText)
                                        }
                                        when (item) {
                                            is SongsResult, is VideosResult -> {
                                                val firstTrack: Track = (item as? SongsResult)?.toTrack() ?: (item as VideosResult).toTrack()
                                                searchViewModel.setQueueData(
                                                    QueueData.Data(
                                                        listTracks = arrayListOf(firstTrack),
                                                        firstPlayedTrack = firstTrack,
                                                        playlistId = "RDAMVM${firstTrack.videoId}",
                                                        playlistName = "\"${searchText}\" ${getStringBlocking(Res.string.in_search)}",
                                                        playlistType = PlaylistType.RADIO,
                                                        continuation = null,
                                                    ),
                                                )
                                                searchViewModel.loadMediaItem(firstTrack, type = Config.SONG_CLICK)
                                            }

                                            is ArtistsResult -> {
                                                navController.navigate(
                                                    ArtistDestination(item.browseId),
                                                )
                                            }

                                            is AlbumsResult -> {
                                                navController.navigate(
                                                    AlbumDestination(item.browseId),
                                                )
                                            }

                                            is PlaylistsResult -> {
                                                navController.navigate(
                                                    PlaylistDestination(
                                                        item.browseId,
                                                    ),
                                                )
                                            }
                                        }
                                    },
                                )
                            }
                            items(
                                searchScreenState.suggestQueries.filterNot { q -> historyMatches.any { it.equals(q, ignoreCase = true) } },
                            ) { suggestion ->
                                SuggestQueryRow(
                                    text = suggestion,
                                    typed = typed,
                                    isHistory = false,
                                    onClick = {
                                        searchText = suggestion
                                        focusManager.clearFocus()
                                        isSearchSubmitted = true
                                        searchViewModel.insertSearchHistory(suggestion)
                                        searchByType(searchScreenState.searchType, suggestion)
                                    },
                                    onFill = {
                                        searchText = suggestion
                                        focusRequester.requestFocus()
                                    },
                                )
                            }
                            item {
                                EndOfPage(
                                    withoutCredit = true,
                                )
                            }
                        }
                    }

                    SearchUIType.SEARCH_HISTORY -> {
                        // Search history state
                        Column(
                            modifier =
                                Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                        ) {
                            LazyColumn(
                                state = historyState,
                                contentPadding = PaddingValues(top = searchBarHeight, bottom = 10.dp),
                            ) {
                                if (searchHistory.isNotEmpty()) {
                                    // Scrolls with the list: a pinned heading needs an opaque band
                                    // behind it, and that band blocks the page background.
                                    item(key = "history_header") {
                                        Row(
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = stringResource(Res.string.recent_searches),
                                                style = typo().titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onBackground,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f).padding(end = 12.dp),
                                            )
                                            Text(
                                                text = stringResource(Res.string.clear),
                                                style = typo().bodySmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                maxLines = 1,
                                                modifier =
                                                    Modifier
                                                        .clip(SonoraShapes.Container)
                                                        .clickable(
                                                            onClickLabel = stringResource(Res.string.clear_search_history),
                                                        ) { searchViewModel.deleteSearchHistory() }
                                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                            )
                                        }
                                    }
                                }
                                items(searchHistory) { historyItem ->
                                    SearchHistoryRow(
                                        text = historyItem,
                                        onClick = { runQuery(historyItem) },
                                        onRemove = { searchViewModel.deleteSearchHistoryItem(historyItem) },
                                    )
                                }
                                // Below the typed searches, not above them. Focusing a search box is
                                // a signal that the user wants to search, so what they typed has to come
                                // first; putting eight entity rows in front of it pushed the actual
                                // history off screen. This section is the shortcut back to a page they
                                // already opened, which is a different job from repeating a query.
                                if (recentlyOpened.isNotEmpty()) {
                                    item(key = "recent_opened_header") {
                                        Text(
                                            text = stringResource(Res.string.recently_played),
                                            style = typo().titleMedium,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            modifier = Modifier.padding(start = 8.dp, top = 4.dp, bottom = 8.dp),
                                        )
                                    }
                                    items(recentlyOpened.take(6), key = { it.hashCode() }) { entity ->
                                        when (entity) {
                                            is ArtistEntity ->
                                                RecentEntityRow(
                                                    title = entity.name,
                                                    subtitle = "",
                                                    typeLabel = stringResource(Res.string.artist),
                                                    thumbnail = entity.thumbnails,
                                                    isCircular = true,
                                                    onClick = {
                                                        navController.navigate(ArtistDestination(entity.channelId))
                                                    },
                                                )

                                            is AlbumEntity ->
                                                RecentEntityRow(
                                                    title = entity.title,
                                                    subtitle = entity.artistName?.firstOrNull().orEmpty(),
                                                    typeLabel = stringResource(Res.string.album),
                                                    thumbnail = entity.thumbnails,
                                                    isCircular = false,
                                                    onClick = {
                                                        navController.navigate(AlbumDestination(entity.browseId))
                                                    },
                                                )

                                            is PlaylistEntity ->
                                                RecentEntityRow(
                                                    title = entity.title,
                                                    subtitle = entity.author.orEmpty(),
                                                    typeLabel = stringResource(Res.string.playlist),
                                                    thumbnail = entity.thumbnails,
                                                    isCircular = false,
                                                    onClick = {
                                                        navController.navigate(PlaylistDestination(entity.id))
                                                    },
                                                )

                                            is SongEntity ->
                                                RecentEntityRow(
                                                    title = entity.title,
                                                    subtitle = entity.artistName?.firstOrNull().orEmpty(),
                                                    typeLabel = stringResource(Res.string.song),
                                                    thumbnail = entity.thumbnails,
                                                    isCircular = false,
                                                    onClick = {
                                                        val track = entity.toTrack()
                                                        searchViewModel.setQueueData(
                                                            QueueData.Data(
                                                                listTracks = arrayListOf(track),
                                                                firstPlayedTrack = track,
                                                                playlistId = "RDAMVM${entity.videoId}",
                                                                playlistName = entity.title,
                                                                playlistType = PlaylistType.RADIO,
                                                                continuation = null,
                                                            ),
                                                        )
                                                        searchViewModel.loadMediaItem(track, type = Config.SONG_CLICK)
                                                    },
                                                )

                                            else -> Unit
                                        }
                                    }
                                }
                                item {
                                    EndOfPage(
                                        withoutCredit = true,
                                    )
                                }
                            }
                        }
                    }

                    SearchUIType.EMPTY -> {
                        LaunchedEffect(Unit) {
                            searchViewModel.refreshRecentlyOpened()
                            searchViewModel.loadTrending()
                        }
                        SearchExplore(
                            state = exploreState,
                            topPadding = searchBarHeight,
                            history = searchHistory,
                            recentlyOpened = recentlyOpened,
                            mood = moodAndGenres,
                            trending = trending,
                            currentVideoId = currentVideoId,
                            onSearch = { query ->
                                searchText = query
                                focusManager.clearFocus()
                                isSearchSubmitted = true
                                searchViewModel.insertSearchHistory(query)
                                searchByType(searchScreenState.searchType, query)
                            },
                            onDeleteHistory = searchViewModel::deleteSearchHistoryItem,
                            onClearHistory = searchViewModel::deleteSearchHistory,
                            onOpenRecent = openRecent,
                            onOpenNewReleases = { navController.navigate(CatalogDestination(type = CatalogDestination.NEW_RELEASES)) },
                            onOpenCharts = { navController.navigate(ChartsDestination) },
                            onOpenMoodsGenres = { navController.navigate(MoodsGenresDestination) },
                            onOpenMood = { navController.navigate(MoodDestination(it.params)) },
                            onPlayTrending = searchViewModel::playTrending,
                            onMoreTrending = { onMoreClick(it.toSongEntity()) },
                            offline = isOffline,
                            glass = useGlass,
                            onOpenDownloaded = openDownloaded,
                        )
                    }

                    SearchUIType.SEARCH_RESULTS -> {
                        // Content area — chips now live in the blurred bar block above.
                        Column(modifier = Modifier.fillMaxSize()) {
                            PullToRefreshBox(
                                modifier = Modifier.fillMaxSize(),
                                state = pullToRefreshState,
                                onRefresh = {
                                    val query = searchText.trim()
                                    if (query.isNotEmpty()) {
                                        isSearchSubmitted = true
                                        searchViewModel.insertSearchHistory(query)
                                        searchByType(searchScreenState.searchType, query)
                                    }
                                },
                                isRefreshing = uiState is SearchScreenUIState.Loading,
                                indicator = {
                                    PullToRefreshDefaults.Indicator(
                                        state = pullToRefreshState,
                                        isRefreshing = uiState is SearchScreenUIState.Loading,
                                        // Anchored to the top of the box, which now starts under the
                                        // bar — without this offset the spinner sits behind the bar
                                        // and only its top sliver shows.
                                        modifier =
                                            Modifier
                                                .align(Alignment.TopCenter)
                                                .padding(top = searchBarHeight),
                                        containerColor = PullToRefreshDefaults.indicatorContainerColor,
                                        color = PullToRefreshDefaults.indicatorColor,
                                        maxDistance = PullToRefreshDefaults.PositionalThreshold - 5.dp,
                                    )
                                },
                            ) {
                                Crossfade(targetState = uiState) { uiState ->
                                    // Songs on this device matching the query. Shared by the results list and the
                                    // offline error, where they are the only results there are.
                                    val localSection: LazyListScope.() -> Unit = {
                                        item(key = "local_header") {
                                            Text(
                                                text = stringResource(Res.string.in_your_library),
                                                style = typo().titleMedium,
                                                color = MaterialTheme.colorScheme.onBackground,
                                                modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 4.dp),
                                            )
                                        }
                                        items(localResults, key = { "local_" + it.videoId }) { song ->
                                            val localTrack = song.toTrack()
                                            SongFullWidthItems(
                                                track = localTrack,
                                                isPlaying = song.videoId == currentVideoId,
                                                showDuration = true,
                                                thumbnailSlot = ThumbnailShape.Square,
                                                modifier = Modifier,
                                                onMoreClickListener = { onMoreClick(song) },
                                                onClickListener = {
                                                    searchViewModel.setQueueData(
                                                        QueueData.Data(
                                                            listTracks = arrayListOf(localTrack),
                                                            firstPlayedTrack = localTrack,
                                                            playlistId = "RDAMVM${song.videoId}",
                                                            playlistName = song.title,
                                                            playlistType = PlaylistType.RADIO,
                                                            continuation = null,
                                                        ),
                                                    )
                                                    searchViewModel.loadMediaItem(localTrack, Config.SONG_CLICK)
                                                },
                                                onAddToQueue = {
                                                    sharedViewModel.addListToQueue(arrayListOf(localTrack))
                                                },
                                            )
                                        }
                                    }
                                    // The offline card leads whichever list this branch shows. The inset is what
                                    // that list still needs to bring the card to the 16dp page gutter.
                                    val offlineSection: LazyListScope.(Dp) -> Unit = { inset ->
                                        if (isOffline) {
                                            item(key = "offline_card") {
                                                OfflineCard(
                                                    onOpenDownloaded = openDownloaded,
                                                    modifier = Modifier.padding(horizontal = inset, vertical = 8.dp),
                                                    glass = useGlass,
                                                )
                                            }
                                        }
                                    }
                                    // Nothing matched: the two lines that say so, then the past searches,
                                    // each one tap from running again. The query that just failed is left
                                    // out of them, since it is the one row that cannot help.
                                    val noResults: @Composable () -> Unit = {
                                        val query = searchText.trim()
                                        val earlier = searchHistory.filterNot { it.equals(query, ignoreCase = true) }
                                        LazyColumn(
                                            modifier = Modifier.fillMaxSize(),
                                            contentPadding = PaddingValues(top = searchBarHeight, bottom = 150.dp),
                                        ) {
                                            offlineSection(16.dp)
                                            item(key = "no_results") {
                                                NoResultsState(query = query, modifier = Modifier.padding(top = 24.dp))
                                            }
                                            if (earlier.isNotEmpty()) {
                                                item(key = "no_results_history_header") {
                                                    Text(
                                                        text = stringResource(Res.string.recent_searches),
                                                        style = typo().titleMedium.copy(fontWeight = FontWeight.Bold),
                                                        color = MaterialTheme.colorScheme.onBackground,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.padding(start = 28.dp, end = 28.dp, top = 8.dp, bottom = 4.dp),
                                                    )
                                                }
                                                items(earlier) { historyItem ->
                                                    SearchHistoryRow(
                                                        text = historyItem,
                                                        onClick = { runQuery(historyItem) },
                                                        onRemove = { searchViewModel.deleteSearchHistoryItem(historyItem) },
                                                        modifier = Modifier.padding(horizontal = 16.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    when (uiState) {
                                        is SearchScreenUIState.Loading -> {
                                            // Loading state — same top inset as the results list, or
                                            // the first shimmer row hides behind the bar and chips.
                                            LazyColumn(
                                                contentPadding =
                                                    PaddingValues(
                                                        top = searchBarHeight,
                                                        bottom = 10.dp,
                                                    ),
                                            ) {
                                                offlineSection(16.dp)
                                                items(10) {
                                                    ShimmerSearchItem()
                                                }
                                            }
                                        }

                                        is SearchScreenUIState.Success -> {
                                            // Success state with results
                                            Column(modifier = Modifier.fillMaxSize()) {
                                                // Search Results List
                                                val currentResults =
                                                    when (searchScreenState.searchType) {
                                                        SearchType.ALL -> searchScreenState.searchAllResult
                                                        SearchType.SONGS -> searchScreenState.searchSongsResult
                                                        SearchType.VIDEOS -> searchScreenState.searchVideosResult
                                                        SearchType.ALBUMS -> searchScreenState.searchAlbumsResult
                                                        SearchType.ARTISTS -> searchScreenState.searchArtistsResult
                                                        SearchType.PLAYLISTS -> searchScreenState.searchPlaylistsResult
                                                        SearchType.FEATURED_PLAYLISTS -> searchScreenState.searchFeaturedPlaylistsResult
                                                        SearchType.PODCASTS -> searchScreenState.searchPodcastsResult
                                                    }

                                                // Local matches alone are enough to show the list. Gating on the
                                                // remote results meant that with no connection the library section
                                                // was built and then never drawn.
                                                // A song already listed under "In your library" is not repeated in the YouTube results.
                                                val localIds = remember(localResults) { localResults.mapTo(HashSet()) { it.videoId } }
                                                val notLocal: (SearchResultType) -> Boolean = { r ->
                                                    when (r) {
                                                        is SongsResult -> r.videoId !in localIds
                                                        is VideosResult -> r.videoId !in localIds
                                                        else -> true
                                                    }
                                                }
                                                val resultRow: @Composable (SearchResultType) -> Unit = { result ->
                                                    when (result) {
                                                        is SongsResult -> {
                                                            SongFullWidthItems(
                                                                track = result.toTrack(),
                                                                isPlaying = result.videoId == currentVideoId,
                                                                showDuration = true,
                                                                thumbnailSlot = ThumbnailShape.Square,
                                                                modifier = Modifier,
                                                                onMoreClickListener = {
                                                                    onMoreClick(result.toTrack().toSongEntity())
                                                                },
                                                                onClickListener = {
                                                                    val firstTrack = result.toTrack()
                                                                    searchViewModel.setQueueData(
                                                                        QueueData.Data(
                                                                            listTracks = arrayListOf(firstTrack),
                                                                            firstPlayedTrack = firstTrack,
                                                                            playlistId = "RDAMVM${result.videoId}",
                                                                            playlistName =
                                                                                "\"${searchText}\" ${
                                                                                    getStringBlocking(
                                                                                        Res.string.in_search,
                                                                                    )
                                                                                }",
                                                                            playlistType = PlaylistType.RADIO,
                                                                            continuation = null,
                                                                        ),
                                                                    )
                                                                    searchViewModel.loadMediaItem(firstTrack, Config.SONG_CLICK)
                                                                },
                                                                onAddToQueue = {
                                                                    sharedViewModel.addListToQueue(
                                                                        arrayListOf(result.toTrack()),
                                                                    )
                                                                },
                                                            )
                                                        }

                                                        is VideosResult -> {
                                                            SongFullWidthItems(
                                                                track = result.toTrack(),
                                                                isPlaying = result.videoId == currentVideoId,
                                                                showDuration = true,
                                                                thumbnailSlot = ThumbnailShape.Video,
                                                                modifier = Modifier,
                                                                onMoreClickListener = {
                                                                    onMoreClick(result.toTrack().toSongEntity())
                                                                },
                                                                onClickListener = {
                                                                    val firstTrack = result.toTrack()
                                                                    searchViewModel.setQueueData(
                                                                        QueueData.Data(
                                                                            listTracks = arrayListOf(firstTrack),
                                                                            firstPlayedTrack = firstTrack,
                                                                            playlistId = "RDAMVM${result.videoId}",
                                                                            playlistName =
                                                                                "\"${searchText}\" ${
                                                                                    getStringBlocking(
                                                                                        Res.string.in_search,
                                                                                    )
                                                                                }",
                                                                            playlistType = PlaylistType.RADIO,
                                                                            continuation = null,
                                                                        ),
                                                                    )
                                                                    searchViewModel.loadMediaItem(firstTrack, Config.VIDEO_CLICK)
                                                                },
                                                                onAddToQueue = {
                                                                    sharedViewModel.addListToQueue(
                                                                        arrayListOf(result.toTrack()),
                                                                    )
                                                                },
                                                            )
                                                        }

                                                        is AlbumsResult -> {
                                                            PlaylistFullWidthItems(
                                                                data = result,
                                                                thumbnailSlot = ThumbnailShape.Square,
                                                                onClickListener = {
                                                                    navController.navigate(
                                                                        AlbumDestination(
                                                                            result.browseId,
                                                                        ),
                                                                    )
                                                                },
                                                            )
                                                        }

                                                        is ArtistsResult -> {
                                                            ArtistFullWidthItems(
                                                                data = result,
                                                                useThumbnailSlot = true,
                                                                onClickListener = {
                                                                    navController.navigate(
                                                                        ArtistDestination(
                                                                            result.browseId,
                                                                        ),
                                                                    )
                                                                },
                                                            )
                                                        }

                                                        is PlaylistsResult -> {
                                                            PlaylistFullWidthItems(
                                                                data = result,
                                                                thumbnailSlot = ThumbnailShape.Square,
                                                                onClickListener = {
                                                                    if (result.resultType == "Podcast") {
                                                                        navController.navigate(
                                                                            PodcastDestination(
                                                                                result.browseId,
                                                                            ),
                                                                        )
                                                                    } else {
                                                                        navController.navigate(
                                                                            PlaylistDestination(
                                                                                result.browseId,
                                                                            ),
                                                                        )
                                                                    }
                                                                },
                                                            )
                                                        }
                                                    }
                                                }
                                                val topResult =
                                                    remember(searchScreenState.searchAllResult) {
                                                        pickTopResult(
                                                            query = searchText,
                                                            songs = searchScreenState.searchSongsResult,
                                                            videos = searchScreenState.searchVideosResult,
                                                            artists = searchScreenState.searchArtistsResult,
                                                            albums = searchScreenState.searchAlbumsResult,
                                                            playlists =
                                                                searchScreenState.searchPlaylistsResult +
                                                                    searchScreenState.searchFeaturedPlaylistsResult,
                                                        )
                                                    }
                                                // What the card shows beyond the search row, each read only for the kind that won.
                                                LaunchedEffect(topResult) {
                                                    when (val top = topResult) {
                                                        is ArtistsResult -> searchViewModel.loadArtistSpotlight(top)
                                                        is AlbumsResult -> searchViewModel.loadCollectionSaved(top)
                                                        is PlaylistsResult -> searchViewModel.loadCollectionSaved(top)
                                                        else -> Unit
                                                    }
                                                    topResult?.let { searchViewModel.loadCollectionSongs(it) }
                                                    searchViewModel.watchTopSong(
                                                        when (val top = topResult) {
                                                            is SongsResult -> top.videoId
                                                            is VideosResult -> top.videoId
                                                            else -> null
                                                        },
                                                    )
                                                }
                                                val artistLocal by searchViewModel.artistLocal.collectAsStateWithLifecycle()
                                                val topSongLocal by searchViewModel.topSongLocal.collectAsStateWithLifecycle()
                                                val savedCollectionId by searchViewModel.savedCollectionId.collectAsStateWithLifecycle()
                                                val collectionSongs by searchViewModel.collectionSongs.collectAsStateWithLifecycle()
                                                val likedSongIds by searchViewModel.likedSongIds.collectAsStateWithLifecycle()
                                                // A like can change in either song sheet, so the hearts are read again when one closes.
                                                LaunchedEffect(showBottomSheet, saveSong) {
                                                    if (!showBottomSheet && saveSong == null) searchViewModel.refreshLikedSongIds()
                                                }
                                                // Library matches show while typing, and the card arrives above them
                                                // with the remote results. The list keeps its place on the rows it
                                                // was showing, which left a fresh search opened halfway down.
                                                // Later sections come in below, so only a new card moves the list.
                                                LaunchedEffect(topResult) {
                                                    if (resultsState.firstVisibleItemIndex <= 2) resultsState.scrollToItem(0)
                                                }
                                                // Songs already under the artist card as Top songs, kept out of the Songs section below.
                                                val spotlightIds =
                                                    artistSpotlight
                                                        ?.takeIf { it.channelId == (topResult as? ArtistsResult)?.browseId }
                                                        ?.topSongs
                                                        ?.map { it.videoId }
                                                        .orEmpty()
                                                        .toSet()
                                                // One titled section per type in place of a single mixed list. The
                                                // featured result is left out of its section rather than shown twice.
                                                val searchSections =
                                                    remember(searchScreenState.searchAllResult, topResult, spotlightIds) {
                                                        listOf(
                                                            SearchSection(SearchType.ARTISTS, searchScreenState.searchArtistsResult, 3),
                                                            SearchSection(SearchType.SONGS, searchScreenState.searchSongsResult, 5),
                                                            SearchSection(SearchType.VIDEOS, searchScreenState.searchVideosResult, 3),
                                                            SearchSection(SearchType.ALBUMS, searchScreenState.searchAlbumsResult, 3),
                                                            SearchSection(SearchType.PLAYLISTS, searchScreenState.searchPlaylistsResult, 3),
                                                            SearchSection(
                                                                SearchType.FEATURED_PLAYLISTS,
                                                                searchScreenState.searchFeaturedPlaylistsResult,
                                                                3,
                                                            ),
                                                            SearchSection(SearchType.PODCASTS, searchScreenState.searchPodcastsResult, 3),
                                                        ).let { sections ->
                                                            // Under an artist card, other artists are the least likely next tap,
                                                            // so they wait until after that artist's music.
                                                            if (topResult is ArtistsResult) {
                                                                val (artists, rest) = sections.partition { it.type == SearchType.ARTISTS }
                                                                rest.take(3) + artists + rest.drop(3)
                                                            } else {
                                                                sections
                                                            }
                                                        }.map { section ->
                                                            section.copy(
                                                                items =
                                                                    section.items
                                                                        .filter { it != topResult }
                                                                        .filterNot { it is SongsResult && it.videoId in spotlightIds }
                                                                        .take(section.limit),
                                                            )
                                                        }.filter { it.items.isNotEmpty() }
                                                    }
                                                Crossfade(targetState = currentResults.isNotEmpty() || localResults.isNotEmpty()) {
                                                    if (it) {
                                                        LazyColumn(
                                                            contentPadding =
                                                                PaddingValues(
                                                                    start = 4.dp,
                                                                    end = 4.dp,
                                                                    top = searchBarHeight,
                                                                    bottom = 10.dp,
                                                                ),
                                                            state = resultsState,
                                                        ) {
                                                            offlineSection(12.dp)
                                                            val corrected = correction
                                                            if (searchScreenState.searchType == SearchType.ALL && corrected != null) {
                                                                item(key = "did_you_mean") {
                                                                    Text(
                                                                        text =
                                                                            buildAnnotatedString {
                                                                                append(stringResource(Res.string.did_you_mean))
                                                                                append(" ")
                                                                                withStyle(
                                                                                    SpanStyle(
                                                                                        fontWeight = FontWeight.Bold,
                                                                                        color = MaterialTheme.colorScheme.primary,
                                                                                    ),
                                                                                ) { append(corrected) }
                                                                            },
                                                                        style = typo().bodyLarge,
                                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                        modifier =
                                                                            Modifier
                                                                                .fillMaxWidth()
                                                                                .clickable {
                                                                                    searchText = corrected
                                                                                    searchViewModel.insertSearchHistory(corrected)
                                                                                    searchByType(SearchType.ALL, corrected)
                                                                                }.padding(horizontal = 12.dp, vertical = 10.dp),
                                                                    )
                                                                }
                                                            }
                                                            val featured = topResult
                                                            if (searchScreenState.searchType == SearchType.ALL && featured != null) {
                                                                item(key = "top_result") {
                                                                    SearchTopResult(
                                                                        result = featured,
                                                                        spotlight = artistSpotlight,
                                                                        artistLocal = artistLocal,
                                                                        songLocal = topSongLocal,
                                                                        collectionSaved =
                                                                            when (featured) {
                                                                                is AlbumsResult -> savedCollectionId == featured.browseId
                                                                                is PlaylistsResult -> savedCollectionId == featured.browseId
                                                                                else -> false
                                                                            },
                                                                        collectionSongs =
                                                                            when (featured) {
                                                                                is AlbumsResult -> collectionSongs?.takeIf { it.first == featured.browseId }?.second
                                                                                is PlaylistsResult -> collectionSongs?.takeIf { it.first == featured.browseId }?.second
                                                                                else -> null
                                                                            },
                                                                        currentVideoId = currentVideoId,
                                                                        isPlaying = isPlayerPlaying,
                                                                        onPlay = playFromSearch,
                                                                        onPlayPause = { sharedViewModel.onUIEvent(UIEvent.PlayPause) },
                                                                        onPlayNext = { searchViewModel.playNext(it) },
                                                                        onToggleLike = { searchViewModel.toggleSongLike(it) },
                                                                        onSave = {
                                                                            focusManager.clearFocus()
                                                                            saveSong = it
                                                                        },
                                                                        onMoreSong = { onMoreClick(it.toSongEntity()) },
                                                                        onOpenAlbum = { navController.navigate(AlbumDestination(it)) },
                                                                        onOpenPlaylist = { navController.navigate(PlaylistDestination(it)) },
                                                                        onOpenArtist = { navController.navigate(ArtistDestination(it.browseId)) },
                                                                        onPlayTopSongs = { searchViewModel.playSpotlightSong(it, 0) },
                                                                        onShuffleArtist = { searchViewModel.shuffleArtist(it) },
                                                                        onStartRadio = { searchViewModel.startArtistRadio(it) },
                                                                        onToggleFollow = { searchViewModel.toggleArtistFollow(it) },
                                                                        onPlayRelease = { searchViewModel.playAlbum(it.browseId) },
                                                                        onPlayCollection = {
                                                                            when (it) {
                                                                                is AlbumsResult -> searchViewModel.playAlbum(it.browseId)
                                                                                is PlaylistsResult -> searchViewModel.playPlaylist(it.browseId)
                                                                                else -> Unit
                                                                            }
                                                                        },
                                                                        onShuffleCollection = {
                                                                            when (it) {
                                                                                is AlbumsResult -> searchViewModel.playAlbum(it.browseId, shuffled = true)
                                                                                is PlaylistsResult -> searchViewModel.playPlaylist(it.browseId, shuffled = true)
                                                                                else -> Unit
                                                                            }
                                                                        },
                                                                        onToggleSaveCollection = { searchViewModel.toggleCollectionSaved(it) },
                                                                        onMoreCollection = {
                                                                            focusManager.clearFocus()
                                                                            moreCollection = it
                                                                        },
                                                                        glass = useGlass,
                                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                                    )
                                                                }
                                                                // The artist's top songs, as ordinary rows under the card.
                                                                if (featured is ArtistsResult) {
                                                                    val loaded = artistSpotlight?.takeIf { it.channelId == featured.browseId }
                                                                    if (loaded == null || loaded.topSongs.isNotEmpty()) {
                                                                        item(key = "top_songs_header") {
                                                                            HomeSectionHeader(
                                                                                title = stringResource(Res.string.search_top_songs),
                                                                                actionLabel = if (loaded != null) stringResource(Res.string.see_all) else null,
                                                                                onAction = {
                                                                                    // The list the artist page's own See all opens, or the
                                                                                    // Songs filter when the page named none.
                                                                                    val songsId = loaded?.songsBrowseId
                                                                                    if (!songsId.isNullOrEmpty()) {
                                                                                        navController.navigate(PlaylistDestination(songsId))
                                                                                    } else {
                                                                                        searchViewModel.setSearchType(SearchType.SONGS)
                                                                                        val query = searchText.trim()
                                                                                        if (query.isNotEmpty() && searchViewModel.searchedQuery(SearchType.SONGS) != query) searchByType(SearchType.SONGS, query)
                                                                                    }
                                                                                },
                                                                                modifier = Modifier.padding(top = 10.dp, bottom = 4.dp),
                                                                            )
                                                                        }
                                                                    }
                                                                    if (loaded == null) {
                                                                        // The artist fetch is in flight. Rows stand in for the songs
                                                                        // so the results below do not jump when they land.
                                                                        item(key = "top_songs_loading") {
                                                                            Column { repeat(5) { ShimmerSearchItem() } }
                                                                        }
                                                                    } else {
                                                                        items(
                                                                            count = loaded.topSongs.size,
                                                                            key = { index -> "top_song_$index" },
                                                                        ) { index ->
                                                                            val track = loaded.topSongs[index]
                                                                            SongFullWidthItems(
                                                                                track = track,
                                                                                isPlaying = track.videoId == currentVideoId,
                                                                                showDuration = true,
                                                                                thumbnailSlot = ThumbnailShape.Square,
                                                                                isLiked = track.videoId in likedSongIds,
                                                                                modifier = Modifier,
                                                                                onClickListener = { searchViewModel.playSpotlightSong(loaded, index) },
                                                                                onMoreClickListener = { onMoreClick(track.toSongEntity()) },
                                                                                onAddToQueue = { sharedViewModel.addListToQueue(arrayListOf(track)) },
                                                                            )
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                            if (localResults.isNotEmpty()) localSection()
                                                            if (searchScreenState.searchType == SearchType.ALL) {
                                                                searchSections.forEach { section ->
                                                                    item(key = "section_" + section.type.name) {
                                                                        HomeSectionHeader(
                                                                            title = stringResource(section.type.toStringRes()),
                                                                            actionLabel = stringResource(Res.string.see_all),
                                                                            onAction = {
                                                                                searchViewModel.setSearchType(section.type)
                                                                                val query = searchText.trim()
                                                                                if (query.isNotEmpty() && searchViewModel.searchedQuery(section.type) != query) searchByType(section.type, query)
                                                                            },
                                                                            modifier = Modifier.padding(top = 18.dp, bottom = 4.dp),
                                                                        )
                                                                    }
                                                                    items(section.items.filter(notLocal)) { result -> resultRow(result) }
                                                                }
                                                            } else {
                                                                items(currentResults.filter(notLocal)) { result -> resultRow(result) }
                                                            }
                                                            // Space at bottom to account for bottom navigation and mini player
                                                            item { Spacer(modifier = Modifier.height(150.dp)) }
                                                        }
                                                    } else if (searchScreenState.isComplete) {
                                                        noResults()
                                                    } else {
                                                        LazyColumn(contentPadding = PaddingValues(top = searchBarHeight, bottom = 10.dp)) {
                                                            items(10) { ShimmerSearchItem() }
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        is SearchScreenUIState.Error -> {
                                            // Below the floating search bar, with any matches on the device under it.
                                            LazyColumn(
                                                modifier = Modifier.fillMaxSize(),
                                                contentPadding = PaddingValues(start = 4.dp, end = 4.dp, top = searchBarHeight, bottom = 150.dp),
                                            ) {
                                                offlineSection(12.dp)
                                                item(key = "search_failed") {
                                                    ErrorState(
                                                        onRetry = {
                                                            if (searchText.isNotEmpty()) {
                                                                searchByType(searchScreenState.searchType, searchText)
                                                            }
                                                        },
                                                        modifier = Modifier.padding(top = 24.dp),
                                                    )
                                                }
                                                if (localResults.isNotEmpty()) localSection()
                                            }
                                        }

                                        SearchScreenUIState.Empty -> {
                                            // No search has finished yet, so there is nothing to report.
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        // The measurement sits on this stable wrapper, NOT on the AnimatedContent inside it.
        //
        // Measuring the animated container fed a loop that could make the search bar vanish for good:
        // its height drives the list's top contentPadding, a mid transition measurement (zero while
        // the incoming child is still being laid out) collapsed that padding, the list shifted, its
        // firstVisibleItemIndex changed, isContentAtTop flipped, and the transition restarted. Latch
        // a zero once and the bar has no height left to come back to.
        //
        // The zero guard is the second half of the fix: a wrapper can still report zero on its very
        // first pass, and the last good height is always a better answer than none.
        Box(
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .onGloballyPositioned {
                        if (it.size.height > 0) searchBarHeightPx = it.size.height
                    },
        ) {
        AnimatedContent(
            targetState = isContentAtTop,
            transitionSpec = {
                fadeIn(tween(300)).togetherWith(fadeOut(tween(300))) using SizeTransform(clip = false)
            },
            label = "search_bar_scrim",
        ) { atTop ->
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .then(
                            if (atTop) {
                                Modifier.background(Color.Transparent)
                            } else if (useGlass) {
                                Modifier.pinnedBarBackground(pageBackdrop)
                            } else {
                                Modifier.pinnedBarBackground(null, hazeState)
                            },
                        ).padding(vertical = 10.dp),
            ) {
        val submitSearch: (String) -> Unit = { query ->
            if (SpotifyLink.find(query) != null) {
                focusManager.clearFocus()
                keyboardController?.hide()
                searchText = ""
                navController.navigate(SpotifyImportDestination(query))
            } else if (query.isNotEmpty()) {
                isSearchSubmitted = true
                focusManager.clearFocus()
                keyboardController?.hide()
                searchViewModel.insertSearchHistory(query)
                searchByType(searchScreenState.searchType, query)
            }
        }
        val voiceSearch =
            rememberVoiceSearchController { spoken ->
                showVoiceSheet = false
                searchText = spoken
                submitSearch(spoken)
            }
        if (showVoiceSheet && voiceSearch != null) {
            VoiceSearchSheet(voice = voiceSearch, onDismiss = { showVoiceSheet = false })
        }
        // Back out of a search: drop the keyboard and the query and return to the landing page.
        val leaveSearch: () -> Unit = {
            focusManager.clearFocus()
            keyboardController?.hide()
            searchText = ""
            isSearchSubmitted = false
            isExpanded = false
        }
        SearchBar(
            inputField = {
                SearchBarDefaults.InputField(
                    query = searchText,
                    onQueryChange = { newText ->
                        searchText = newText
                    },
                    onSearch = submitSearch,
                    expanded = false,
                    onExpandedChange = {},
                    // The field is the glass part while the page rests at its top. Once results
                    // scroll under it the whole block is the glass, and glass never sits on glass,
                    // so the field falls back to a plain fill. It goes on the input field and not
                    // on the bar, whose bounds also take in the status bar inset above the field.
                    modifier =
                        if (useGlass) {
                            Modifier.glassSearchFieldBackground(
                                backdrop = pageBackdrop.takeIf { atTop },
                                fallbackColor = glassPageCardFill(),
                            )
                        } else {
                            Modifier
                        },
                    enabled = true,
                    placeholder = {
                        Text(
                            text = stringResource(Res.string.search_placeholder),
                            style = typo().labelMedium,
                        )
                    },
                    leadingIcon = {
                        // Anything but the landing page needs a visible way back to it. isExpanded covers
                        // the history list, which stays up after the field loses focus.
                        if (isFocused || isExpanded || searchText.isNotEmpty()) {
                            PlainIconButton(
                                modifier = Modifier.clip(CircleShape),
                                onClick = leaveSearch,
                                contentDescription = stringResource(Res.string.navigate_back),
                            ) {
                                Icon(
                                    imageVector = SonoraIcons.ArrowBackIosNew,
                                    contentDescription = null,
                                )
                            }
                        } else {
                            Icon(
                                imageVector = SonoraIcons.Search,
                                contentDescription = null,
                            )
                        }
                    },
                    trailingIcon = {
                        // Clear while typing. The mic shows only while the field is empty, which is
                        // the only time speaking a query makes sense, and Settings sits beside it.
                        if (searchText.isNotEmpty()) {
                            PlainIconButton(
                                modifier = Modifier.clip(CircleShape),
                                onClick = {
                                    searchText = ""
                                    isSearchSubmitted = false
                                },
                                contentDescription = stringResource(Res.string.clear),
                            ) {
                                Icon(
                                    imageVector = SonoraIcons.Close,
                                    contentDescription = null,
                                )
                            }
                        } else {
                            Row {
                                if (voiceSearch != null) {
                                    PlainIconButton(
                                        modifier = Modifier.clip(CircleShape),
                                        onClick = { showVoiceSheet = true },
                                        contentDescription = stringResource(Res.string.search_voice),
                                    ) {
                                        Icon(
                                            imageVector = SonoraIcons.Mic,
                                            contentDescription = null,
                                        )
                                    }
                                }
                                PlainIconButton(
                                    modifier = Modifier.clip(CircleShape),
                                    onClick = { navController.navigate(SettingsDestination) },
                                    contentDescription = stringResource(Res.string.settings),
                                ) {
                                    Icon(
                                        imageVector = SonoraIcons.Settings,
                                        contentDescription = null,
                                    )
                                }
                            }
                        }
                    },
                )
            },
            expanded = false,
            onExpandedChange = {},
            modifier =
                Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .onFocusChanged {
                        isFocused = it.isFocused
                    }.padding(horizontal = 16.dp),
            shape = SonoraShapes.Capsule,
            // The glass is drawn by the input field, so the bar's own container must not cover it.
            colors =
                if (useGlass) {
                    SearchBarDefaults.colors().copy(containerColor = Color.Transparent)
                } else {
                    SearchBarDefaults.colors()
                },
            content = {},
        )
                // Filter chips ride along inside the blurred block instead of sitting in the
                // results branch. That way searchBarHeight covers them too, results scroll
                // underneath the whole thing, and the glass has something to blur.
                AnimatedVisibility(visible = searchUIType == SearchUIType.SEARCH_RESULTS) {
                    ChoiceChipRow(
                        choices = SearchType.entries.map { Choice(it, stringResource(it.toStringRes())) },
                        selected = searchScreenState.searchType,
                        onSelect = { id ->
                            searchViewModel.setSearchType(id)
                            val query = searchText.trim()
                            if (query.isNotEmpty() && searchViewModel.searchedQuery(id) != query) searchByType(id, query)
                        },
                        modifier = Modifier.padding(top = 3.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                    )
                }
            }
        }
        }
    }
}

@Composable
fun SuggestItemRow(
    searchResult: SearchResultType,
    onItemClick: (SearchResultType) -> Unit,
    // Songs and videos only; albums, artists and playlists have no item menu.
    onMoreClick: (() -> Unit)? = null,
) {
    val isTrack = searchResult is SongsResult || searchResult is VideosResult
    val moreClick = onMoreClick?.takeIf { isTrack }
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .songClickable(onClick = { onItemClick(searchResult) }, onLongClick = moreClick)
                // Starts on the search field's left edge. The trailing button brings 12dp of its
                // own around the glyph, hence the smaller end.
                .padding(start = 16.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val url =
            when (searchResult) {
                is SongsResult -> searchResult.thumbnails?.lastOrNull()?.url
                is AlbumsResult -> searchResult.thumbnails.lastOrNull()?.url
                is ArtistsResult -> searchResult.thumbnails.lastOrNull()?.url
                is PlaylistsResult -> searchResult.thumbnails.lastOrNull()?.url
                is VideosResult -> searchResult.thumbnails?.lastOrNull()?.url
                else -> null
            }

        ThumbnailSlot(
            url = url,
            shape =
                when (searchResult) {
                    is ArtistsResult -> ThumbnailShape.Circle
                    is VideosResult -> ThumbnailShape.Video
                    else -> ThumbnailShape.Square
                },
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            val title =
                when (searchResult) {
                    is SongsResult -> searchResult.title
                    is AlbumsResult -> searchResult.title
                    is ArtistsResult -> searchResult.artist
                    is PlaylistsResult -> searchResult.title
                    is VideosResult -> searchResult.title
                    else -> null
                } ?: "Unknown"

            Text(
                text = title,
                style = typo().titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))

            val subtitle =
                when (searchResult) {
                    is SongsResult -> typeLine(stringResource(Res.string.song), searchResult.artists?.map { it.name }?.connectArtists())
                    is AlbumsResult -> typeLine(stringResource(Res.string.album), searchResult.artists.map { it.name }.connectArtists())
                    is PlaylistsResult -> typeLine(stringResource(Res.string.playlist), searchResult.author.ifEmpty { "YouTube Music" })
                    is ArtistsResult -> stringResource(Res.string.artist)
                    is VideosResult -> typeLine(stringResource(Res.string.video), searchResult.artists?.map { it.name }?.connectArtists())
                    else -> null
                } ?: ""

            if (subtitle.isNotEmpty()) {
                Text(
                    text = subtitle,
                    style = typo().bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        when {
            moreClick != null ->
                RippleIconButton(
                    imageVector = SonoraIcons.MoreVert,
                    tint = MaterialTheme.colorScheme.onSurface,
                    onClick = moreClick,
                )

            // An artist row opens a page, so it points onward where a track row offers its menu.
            searchResult is ArtistsResult ->
                Box(modifier = Modifier.width(48.dp), contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = SonoraIcons.ArrowForwardIos,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp),
                    )
                }

            else -> Spacer(modifier = Modifier.width(12.dp))
        }
    }
}

enum class SearchUIType {
    EMPTY,
    SEARCH_HISTORY,
    SEARCH_SUGGESTIONS,
    SEARCH_RESULTS,
}

/** A row's second line: what the thing is, then who made it. "Song, Karan Aujla"; just "Artist" with no detail. */
internal fun typeLine(
    type: String,
    detail: String?,
): String = if (detail.isNullOrBlank()) type else "$type, $detail"

/**
 * One past search. Tapping the row runs it again, and the button at its end removes that one
 * query, which clearing the whole history is too blunt for.
 */
@Composable
private fun SearchHistoryRow(
    text: String,
    onClick: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = SonoraIcons.History,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.padding(horizontal = 12.dp))
        Text(
            text = text,
            style = typo().bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        PlainIconButton(onClick = onRemove, contentDescription = stringResource(Res.string.hide)) {
            Icon(
                imageVector = SonoraIcons.Close,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun SuggestQueryRow(
    text: String,
    typed: String,
    isHistory: Boolean,
    onClick: () -> Unit,
    onFill: () -> Unit,
) {
    val matched = typed.isNotEmpty() && text.startsWith(typed, ignoreCase = true)
    val label =
        buildAnnotatedString {
            if (matched) {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)) {
                    append(text.substring(0, typed.length))
                }
                append(text.substring(typed.length))
            } else {
                append(text)
            }
        }
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ThumbnailSlotGlyph(imageVector = if (isHistory) SonoraIcons.History else SonoraIcons.Search)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = typo().bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        // Points at the field because it puts the query there for editing instead of running it.
        PlainIconButton(onClick = onFill, contentDescription = stringResource(Res.string.search_edit_suggestion)) {
            Icon(
                imageVector = SonoraIcons.ArrowUpLeft,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
