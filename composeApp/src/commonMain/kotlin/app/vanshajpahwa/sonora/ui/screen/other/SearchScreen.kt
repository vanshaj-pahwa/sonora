package app.vanshajpahwa.sonora.ui.screen.other

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import app.vanshajpahwa.domain.manager.DataStoreManager
import androidx.compose.animation.AnimatedContent
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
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
import app.vanshajpahwa.domain.data.type.SearchResultType
import app.vanshajpahwa.domain.mediaservice.handler.PlaylistType
import app.vanshajpahwa.domain.mediaservice.handler.QueueData
import app.vanshajpahwa.domain.utils.connectArtists
import app.vanshajpahwa.domain.utils.toSongEntity
import app.vanshajpahwa.domain.utils.toTrack
import app.vanshajpahwa.sonora.Platform
import app.vanshajpahwa.sonora.extension.getScreenSizeInfo
import app.vanshajpahwa.sonora.getPlatform
import app.vanshajpahwa.sonora.ui.component.RecentEntityRow
import app.vanshajpahwa.sonora.ui.component.CenterLoadingBox
import app.vanshajpahwa.sonora.ui.component.MoodCategoryCard
import app.vanshajpahwa.sonora.ui.component.rememberHolderPainter
import app.vanshajpahwa.sonora.extension.getStringBlocking
import app.vanshajpahwa.sonora.ui.component.ArtistFullWidthItems
import app.vanshajpahwa.sonora.ui.component.Chip
import app.vanshajpahwa.sonora.ui.component.EndOfPage
import app.vanshajpahwa.sonora.ui.component.NowPlayingBottomSheet
import app.vanshajpahwa.sonora.ui.component.PlaylistFullWidthItems
import app.vanshajpahwa.sonora.ui.component.ShimmerSearchItem
import app.vanshajpahwa.sonora.ui.component.SongFullWidthItems
import app.vanshajpahwa.sonora.ui.component.RippleIconButton
import app.vanshajpahwa.sonora.ui.component.songClickable
import app.vanshajpahwa.sonora.ui.icon.MoreVert
import app.vanshajpahwa.sonora.ui.icon.ArrowOutward
import app.vanshajpahwa.sonora.ui.icon.Close
import app.vanshajpahwa.sonora.ui.icon.Mic
import app.vanshajpahwa.sonora.expect.ui.rememberVoiceSearchController
import app.vanshajpahwa.sonora.ui.icon.History
import app.vanshajpahwa.sonora.ui.icon.Search
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.navigation.destination.home.SettingsDestination
import app.vanshajpahwa.sonora.ui.icon.Settings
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
import app.vanshajpahwa.sonora.viewModel.SearchViewModel
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import app.vanshajpahwa.sonora.viewModel.UIEvent
import kotlinx.coroutines.flow.map
import app.vanshajpahwa.sonora.viewModel.toStringRes
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.albums
import app.vanshajpahwa.sonora.resources.artists
import app.vanshajpahwa.sonora.resources.clear_search_history
import app.vanshajpahwa.sonora.resources.search_failed
import app.vanshajpahwa.sonora.resources.did_you_mean
import app.vanshajpahwa.sonora.resources.everything_you_need
import app.vanshajpahwa.sonora.resources.in_search
import app.vanshajpahwa.sonora.resources.in_your_library
import app.vanshajpahwa.sonora.resources.no_results_found
import app.vanshajpahwa.sonora.resources.playlists
import app.vanshajpahwa.sonora.resources.recently
import app.vanshajpahwa.sonora.resources.hide
import app.vanshajpahwa.sonora.resources.recently_played
import app.vanshajpahwa.sonora.resources.songs
import app.vanshajpahwa.sonora.resources.podcasts
import app.vanshajpahwa.sonora.resources.retry
import app.vanshajpahwa.sonora.resources.search_for
import app.vanshajpahwa.sonora.resources.search_for_songs_artists_albums_playlists_and_more
import app.vanshajpahwa.sonora.resources.song
import app.vanshajpahwa.sonora.resources.album
import app.vanshajpahwa.sonora.resources.artist
import app.vanshajpahwa.sonora.resources.playlist
import app.vanshajpahwa.sonora.resources.video
import app.vanshajpahwa.sonora.resources.videos
import app.vanshajpahwa.sonora.resources.what_do_you_want_to_listen_to

@OptIn(ExperimentalMaterial3Api::class, ExperimentalHazeMaterialsApi::class)
@Composable
fun SearchScreen(
    searchViewModel: SearchViewModel = koinInject(),
    sharedViewModel: SharedViewModel = koinInject(),
    navController: NavController,
) {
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
    val moodArtwork by searchViewModel.moodArtwork.collectAsStateWithLifecycle()

    var searchUIType by searchViewModel.searchUITypeState
    var searchText by searchViewModel.searchTextState
    var isSearchSubmitted by searchViewModel.searchSubmittedState
    var isExpanded by searchViewModel.searchExpandedState

    val focusRequester = remember { FocusRequester() }

    var isFocused by rememberSaveable { mutableStateOf(false) }

    // The bar floats OVER the content (a Box, not a Column) so there is something behind it to
    // blur — same arrangement HomeScreen uses. Each branch owns a scroll state, hoisted here so
    // the bar can tell whether the branch currently on screen is scrolled away from the top.
    // Two columns only on a phone held upright. Anywhere wider — tablet, landscape, desktop — two
    // columns stretch each tile to half the window, and since the tile keeps a 2:1 ratio it grows
    // absurdly tall with it.
    val screenInfo = getScreenSizeInfo()
    val isMobilePortrait = getPlatform() == Platform.Android && screenInfo.wDP < screenInfo.hDP
    val moodGridColumns = if (isMobilePortrait) 2 else 4

    val hazeState = rememberHazeState(blurEnabled = true)
    val suggestionsState = rememberLazyListState()
    val historyState = rememberLazyListState()
    val moodGridState = rememberLazyGridState()
    val resultsState = rememberLazyListState()
    var searchBarHeightPx by remember { mutableIntStateOf(0) }
    val searchBarHeight = with(LocalDensity.current) { searchBarHeightPx.toDp() }
    val isContentAtTop by remember {
        derivedStateOf {
            when (searchUIType) {
                SearchUIType.EMPTY ->
                    moodGridState.firstVisibleItemIndex == 0 && moodGridState.firstVisibleItemScrollOffset == 0
                SearchUIType.SEARCH_HISTORY ->
                    historyState.firstVisibleItemIndex == 0 && historyState.firstVisibleItemScrollOffset == 0
                SearchUIType.SEARCH_SUGGESTIONS ->
                    suggestionsState.firstVisibleItemIndex == 0 && suggestionsState.firstVisibleItemScrollOffset == 0
                SearchUIType.SEARCH_RESULTS ->
                    resultsState.firstVisibleItemIndex == 0 && resultsState.firstVisibleItemScrollOffset == 0
            }
        }
    }

    val searchForString = stringResource(Res.string.search_for)
    val songString = stringResource(Res.string.song).lowercase()
    val artistString = stringResource(Res.string.artists).lowercase()
    val albumString = stringResource(Res.string.albums).lowercase()
    val playlistString = stringResource(Res.string.playlists).lowercase()
    val videoString = stringResource(Res.string.videos).lowercase()
    val podcastString = stringResource(Res.string.podcasts).lowercase()

    // Animated Placeholder
    val placeholderTexts =
        remember {
            listOf(
                "$searchForString $songString...",
                "$searchForString $artistString...",
                "$searchForString $albumString...",
                "$searchForString $playlistString...",
                "$searchForString $videoString...",
                "$searchForString $podcastString...",
            )
        }

    var currentPlaceholderIndex by remember { mutableIntStateOf(0) }

    // Animate placeholder - pause when focused
    LaunchedEffect(isFocused) {
        while (!isFocused) {
            delay(3000) // Change every 3 seconds
            currentPlaceholderIndex = (currentPlaceholderIndex + 1) % placeholderTexts.size
        }
    }

    var sheetSong by remember { mutableStateOf<SongEntity?>(null) }
    var showBottomSheet by remember { mutableStateOf(false) }
    var saveSong by remember { mutableStateOf<SongEntity?>(null) }
    var showVoiceSheet by remember { mutableStateOf(false) }
    val currentVideoId by searchViewModel.nowPlayingVideoId.collectAsStateWithLifecycle()
    val isPlayerPlaying by remember { sharedViewModel.controllerState.map { it.isPlaying } }.collectAsStateWithLifecycle(false)
    val artistSpotlight by searchViewModel.artistSpotlight.collectAsStateWithLifecycle()
    val liquidGlassSetting by sharedViewModel.getEnableLiquidGlass().collectAsStateWithLifecycle(DataStoreManager.FALSE)
    val useGlass = liquidGlassSetting == DataStoreManager.TRUE && getPlatform() == Platform.Android
    val chipRowState = rememberScrollState()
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
        Crossfade(
            targetState = searchUIType,
            modifier = Modifier.fillMaxSize().hazeSource(hazeState),
        ) {
            when (it) {
                SearchUIType.SEARCH_SUGGESTIONS -> {
                    LazyColumn(
                        Modifier.padding(horizontal = 16.dp),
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
                            stickyHeader {
                                Crossfade(
                                    targetState = searchHistory.isNotEmpty(),
                                ) {
                                    if (it) {
                                        Row(
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .background(MaterialTheme.colorScheme.background),
                                        ) {
                                            TextButton(
                                                onClick = { searchViewModel.deleteSearchHistory() },
                                            ) {
                                                Text(
                                                    text = stringResource(Res.string.clear_search_history),
                                                    color = MaterialTheme.colorScheme.onBackground,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            items(searchHistory) { historyItem ->
                                Row(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                searchText = historyItem
                                                focusManager.clearFocus()
                                                isSearchSubmitted = true
                                                searchViewModel.insertSearchHistory(historyItem)
                                                searchByType(searchScreenState.searchType, historyItem)
                                            }.padding(horizontal = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = SonoraIcons.History,
                                        contentDescription = "Search history",
                                        modifier = Modifier.size(24.dp),
                                    )
                                    Spacer(modifier = Modifier.padding(horizontal = 12.dp))
                                    Text(
                                        text = historyItem,
                                        style = typo().bodyMedium,
                                    )
                                    Spacer(modifier = Modifier.weight(1f))
                                    // Removes this one query rather than filling it into the field.
                                    //
                                    // The arrow here used to copy the text up into the input, which
                                    // duplicated what tapping the row already does: the row runs the
                                    // search, so the only thing missing from this list was a way to
                                    // prune it. Clearing everything was the sole option before, and
                                    // that is far too blunt for removing one mistyped query.
                                    IconButton(
                                        onClick = { searchViewModel.deleteSearchHistoryItem(historyItem) },
                                    ) {
                                        Icon(
                                            imageVector = SonoraIcons.Close,
                                            contentDescription = stringResource(Res.string.hide),
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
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
                    val mood = moodAndGenres
                    if (mood == null) {
                        // First run only: the repository serves its cached copy before hitting the
                        // network, so this spinner is never seen again after the first fetch.
                        CenterLoadingBox(Modifier.fillMaxSize())
                    } else {
                        // Capped and centred: on a wide desktop window the grid would otherwise
                        // span the whole width, stretching four tiles into long bars. 1100.dp
                        // keeps a tile near 250.dp, which is its natural size.
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(moodGridColumns),
                            modifier =
                                Modifier
                                    .fillMaxHeight()
                                    .widthIn(max = 1100.dp)
                                    .padding(horizontal = 16.dp),
                            state = moodGridState,
                            contentPadding = PaddingValues(top = searchBarHeight),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Column(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            // Breathing room on both sides of this block: above it
                                            // sits the floating search bar, below it the tile grid.
                                            .padding(top = 36.dp, bottom = 20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = stringResource(Res.string.everything_you_need),
                                        style = typo().titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = stringResource(Res.string.search_for_songs_artists_albums_playlists_and_more),
                                        style = typo().bodyMedium,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                            mood.sections.forEachIndexed { index, section ->
                                // First section runs straight on from the header block above it,
                                // so its own heading would just be a second title in a row.
                                if (index > 0) {
                                    item(span = { GridItemSpan(maxLineSpan) }) {
                                        Text(
                                            // Section titles come from YouTube already localised,
                                            // so there is no string resource to pick here.
                                            text = section.title,
                                            style = typo().titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            modifier = Modifier.padding(top = 8.dp),
                                        )
                                    }
                                }
                                // Key must include the section: every section lives in this ONE
                                // grid, and "For you" repeats categories that also appear under
                                // Moods or Genres, so params alone collides.
                                itemsIndexed(
                                    section.items,
                                    key = { _, it -> "${section.title}/${it.params}" },
                                ) { itemIndex, item ->
                                    // LazyVerticalGrid only composes tiles inside the viewport, so
                                    // putting the request here IS the laziness — a category the
                                    // user never scrolls to never costs a browse.
                                    LaunchedEffect(item.params) {
                                        searchViewModel.loadMoodArtwork(item.params)
                                    }
                                    MoodCategoryCard(
                                        title = item.title,
                                        artworkUrl = moodArtwork[item.params],
                                        // Offset per section so the second section does not restart
                                        // on the same hue the first one opened with.
                                        colorIndex = index * 5 + itemIndex,
                                    ) {
                                        navController.navigate(MoodDestination(item.params))
                                    }
                                }
                            }
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                EndOfPage()
                            }
                        }
                        }
                    }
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
                                                    )
                                                }
                                            LaunchedEffect(topResult) {
                                                (topResult as? ArtistsResult)?.let { searchViewModel.loadArtistSpotlight(it.browseId) }
                                            }
                                            // Library matches show while typing, and the card arrives above them
                                            // with the remote results. The list keeps its place on the rows it
                                            // was showing, which left a fresh search opened halfway down.
                                            LaunchedEffect(searchScreenState.searchAllResult) {
                                                resultsState.scrollToItem(0)
                                            }
                                            // Songs already inside the artist card, kept out of the Songs section below.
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
                                                                    currentVideoId = currentVideoId,
                                                                    onPlay = playFromSearch,
                                                                    isPlaying = isPlayerPlaying,
                                                                    onPlayPause = { sharedViewModel.onUIEvent(UIEvent.PlayPause) },
                                                                    onSave = {
                                                                        focusManager.clearFocus()
                                                                        saveSong = it
                                                                    },
                                                                    onStartRadio = { searchViewModel.startArtistRadio(it) },
                                                                    onShuffle = { searchViewModel.shuffleArtist(it) },
                                                                    onPlaySpotlightSong = { spotlight, index ->
                                                                        searchViewModel.playSpotlightSong(spotlight, index)
                                                                    },
                                                                    onMoreSong = { onMoreClick(it.toSongEntity()) },
                                                                    glass = useGlass,
                                                                    onOpenArtist = { navController.navigate(ArtistDestination(it.browseId)) },
                                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                                )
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
                                                } else {
                                                    Box(
                                                        modifier = Modifier.fillMaxSize(),
                                                        contentAlignment = Alignment.Center,
                                                    ) {
                                                        Text(
                                                            text = stringResource(Res.string.no_results_found),
                                                            style = typo().titleMedium,
                                                            textAlign = TextAlign.Center,
                                                            modifier = Modifier.fillMaxWidth(),
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    is SearchScreenUIState.Error -> {
                                        // Below the floating search bar, with any matches on the device under it.
                                        LazyColumn(
                                            modifier = Modifier.fillMaxSize(),
                                            contentPadding = PaddingValues(start = 4.dp, end = 4.dp, top = searchBarHeight + 24.dp, bottom = 150.dp),
                                        ) {
                                            item(key = "search_failed") {
                                                Column(
                                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                ) {
                                                    Text(
                                                        text = stringResource(Res.string.search_failed),
                                                        style = typo().titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier.fillMaxWidth(),
                                                    )
                                                    Spacer(modifier = Modifier.height(12.dp))
                                                    Button(onClick = {
                                                        if (searchText.isNotEmpty()) {
                                                            searchByType(searchScreenState.searchType, searchText)
                                                        }
                                                    }) {
                                                        Text(text = stringResource(Res.string.retry), color = MaterialTheme.colorScheme.onPrimary)
                                                    }
                                                }
                                            }
                                            if (localResults.isNotEmpty()) localSection()
                                        }
                                    }

                                    SearchScreenUIState.Empty -> {
                                        // Empty state
                                        Box(
                                            modifier = Modifier.fillMaxSize(),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = stringResource(Res.string.no_results_found),
                                                style = typo().titleMedium,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth(),
                                            )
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
                fadeIn(tween(300)).togetherWith(fadeOut(tween(300)))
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
                            } else {
                                Modifier.hazeEffect(hazeState, style = HazeMaterials.ultraThin()) {
                                    blurEnabled = true
                                }
                            },
                        ).padding(vertical = 10.dp),
            ) {
        val submitSearch: (String) -> Unit = { query ->
            if (query.isNotEmpty()) {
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
        // Search Bar with Animated Placeholder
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
                    enabled = true,
                    placeholder = {
                        // Animated placeholder text
                        AnimatedContent(
                            targetState = currentPlaceholderIndex,
                            transitionSpec = {
                                (
                                    fadeIn(animationSpec = tween(500)) +
                                        slideInVertically { height -> height }
                                ).togetherWith(
                                    fadeOut(animationSpec = tween(500)) +
                                        slideOutVertically { height -> -height },
                                )
                            },
                            label = "placeholder_animation",
                        ) { index ->
                            Text(
                                text = placeholderTexts[index],
                                style = typo().labelMedium,
                            )
                        }
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = SonoraIcons.Search,
                            contentDescription = "Search",
                        )
                    },
                    trailingIcon = {
                        // Clear while typing, Settings otherwise. Settings is global but only
                        // reachable from Home, so getting to it from here meant a trip through an
                        // unrelated tab. This is the top right corner of the screen, the same
                        // corner it occupies on Home, and putting it in the slot the clear button
                        // already uses costs the field no width. The mic sits beside it only while
                        // the field is empty, which is the only time speaking a query makes sense.
                        if (searchText.isNotEmpty()) {
                            IconButton(
                                modifier = Modifier.clip(CircleShape),
                                onClick = {
                                    searchText = ""
                                    isSearchSubmitted = false
                                },
                            ) {
                                Icon(
                                    imageVector = SonoraIcons.Close,
                                    contentDescription = "Clear search",
                                )
                            }
                        } else {
                            Row {
                                if (voiceSearch != null) {
                                    IconButton(
                                        modifier = Modifier.clip(CircleShape),
                                        onClick = { showVoiceSheet = true },
                                    ) {
                                        Icon(
                                            imageVector = SonoraIcons.Mic,
                                            contentDescription = "Voice search",
                                        )
                                    }
                                }
                                IconButton(
                                    modifier = Modifier.clip(CircleShape),
                                    onClick = { navController.navigate(SettingsDestination) },
                                ) {
                                    Icon(
                                        imageVector = SonoraIcons.Settings,
                                        contentDescription = "Settings",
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
            content = {},
        )
                // Filter chips ride along inside the blurred block instead of sitting in the
                // results branch. That way searchBarHeight covers them too, results scroll
                // underneath the whole thing, and the glass has something to blur.
                AnimatedVisibility(visible = searchUIType == SearchUIType.SEARCH_RESULTS) {
                    Row(
                        modifier =
                            Modifier
                                .horizontalScroll(chipRowState)
                                .padding(top = 10.dp)
                                .padding(horizontal = 12.dp),
                    ) {
                        SearchType.entries.forEach { id ->
                            val isSelected = id == searchScreenState.searchType
                            Spacer(modifier = Modifier.width(4.dp))
                            Chip(
                                isAnimated = uiState is SearchScreenUIState.Loading,
                                isSelected = isSelected,
                                text = stringResource(id.toStringRes()),
                            ) {
                                searchViewModel.setSearchType(id)
                                val query = searchText.trim()
                                if (query.isNotEmpty() && searchViewModel.searchedQuery(id) != query) searchByType(id, query)
                            }
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                    }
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
                .padding(vertical = 8.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val url =
            when (searchResult) {
                is SongsResult -> {
                    searchResult.thumbnails?.lastOrNull()?.url
                }

                is AlbumsResult -> {
                    searchResult.thumbnails.lastOrNull()?.url
                }

                is ArtistsResult -> {
                    searchResult.thumbnails.lastOrNull()?.url
                }

                is PlaylistsResult -> {
                    searchResult.thumbnails.lastOrNull()?.url
                }

                is VideosResult -> {
                    searchResult.thumbnails?.lastOrNull()?.url
                }

                else -> {
                    null
                }
            }

        Box(
            modifier =
                Modifier
                    .size(40.dp)
                    .clip(SonoraShapes.Media),
        ) {
            AsyncImage(
                model =
                    ImageRequest
                        .Builder(LocalPlatformContext.current)
                        .data(url)
                        .diskCachePolicy(CachePolicy.ENABLED)
                        .diskCacheKey(url)
                        .crossfade(true)
                        .build(),
                placeholder = rememberHolderPainter(),
                error = rememberHolderPainter(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier =
                    Modifier
                        .size(40.dp)
                        .clip(
                            if (searchResult is ArtistsResult) {
                                CircleShape
                            } else {
                                SonoraShapes.Container
                            },
                        ),
            )
        }

        Spacer(modifier = Modifier.padding(horizontal = 12.dp))

        Column(modifier = Modifier.weight(1f)) {
            val title =
                when (searchResult) {
                    is SongsResult -> {
                        searchResult.title
                    }

                    is AlbumsResult -> {
                        searchResult.title
                    }

                    is ArtistsResult -> {
                        searchResult.artist
                    }

                    is PlaylistsResult -> {
                        searchResult.title
                    }

                    is VideosResult -> {
                        searchResult.title
                    }

                    else -> {
                        null
                    }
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
                    is SongsResult -> typed(stringResource(Res.string.song), searchResult.artists?.map { it.name }?.connectArtists())
                    is AlbumsResult -> typed(stringResource(Res.string.album), searchResult.artists.map { it.name }.connectArtists())
                    is PlaylistsResult -> typed(stringResource(Res.string.playlist), searchResult.author.ifEmpty { "YouTube Music" })
                    is ArtistsResult -> stringResource(Res.string.artist)
                    is VideosResult -> typed(stringResource(Res.string.video), searchResult.artists?.map { it.name }?.connectArtists())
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
        if (moreClick != null) {
            RippleIconButton(
                imageVector = SonoraIcons.MoreVert,
                tint = MaterialTheme.colorScheme.onSurface,
                onClick = moreClick,
            )
        }
    }
}

enum class SearchUIType {
    EMPTY,
    SEARCH_HISTORY,
    SEARCH_SUGGESTIONS,
    SEARCH_RESULTS,
}
private fun typed(
    type: String,
    detail: String?,
): String = if (detail.isNullOrBlank()) type else "$type \u2022 $detail"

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
                .clip(SonoraShapes.Container)
                .clickable(onClick = onClick)
                .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = if (isHistory) SonoraIcons.History else SonoraIcons.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            style = typo().bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onFill) {
            Icon(
                imageVector = SonoraIcons.ArrowOutward,
                contentDescription = "Search suggestion",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
