package app.vanshajpahwa.sonora.ui.screen.library

import app.vanshajpahwa.sonora.ui.navigation.destination.library.SpotifyImportDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.library.LibraryDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.library.LibrarySearchDestination
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.Icon
import app.vanshajpahwa.sonora.ui.component.pinnedBarBackground
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import coil3.request.crossfade
import app.vanshajpahwa.common.LibraryPlaylistFilter
import app.vanshajpahwa.common.LibraryTab
import app.vanshajpahwa.domain.data.entities.AlbumEntity
import app.vanshajpahwa.domain.data.entities.LocalPlaylistEntity
import app.vanshajpahwa.domain.data.entities.PlaylistEntity
import app.vanshajpahwa.domain.data.model.searchResult.playlists.PlaylistsResult
import app.vanshajpahwa.domain.data.type.PlaylistType
import app.vanshajpahwa.domain.utils.LocalResource
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.sonora.extension.barExpandedFlow
import app.vanshajpahwa.sonora.extension.copy
import app.vanshajpahwa.sonora.ui.component.AccountSettingsButton
import app.vanshajpahwa.sonora.ui.component.CenterLoadingBox
import app.vanshajpahwa.sonora.ui.component.Choice
import app.vanshajpahwa.sonora.ui.component.ChoiceChipRow
import app.vanshajpahwa.sonora.ui.component.EndOfPage
import app.vanshajpahwa.sonora.ui.component.LibraryPlaylistActions
import app.vanshajpahwa.sonora.ui.component.LibraryPlaylistListRow
import app.vanshajpahwa.sonora.ui.component.LibraryPlaylistsNotice
import app.vanshajpahwa.sonora.ui.component.LoadingDialog
import app.vanshajpahwa.sonora.ui.component.LocalPlaylistBottomSheet
import app.vanshajpahwa.sonora.ui.component.SignInCard
import app.vanshajpahwa.sonora.ui.component.SignInIntro
import app.vanshajpahwa.sonora.ui.component.SwitchBar
import app.vanshajpahwa.sonora.ui.component.GridLibraryPlaylist
import app.vanshajpahwa.sonora.ui.component.LibraryItem
import app.vanshajpahwa.sonora.ui.component.LibraryItemState
import app.vanshajpahwa.sonora.ui.component.LibraryItemType
import app.vanshajpahwa.sonora.expect.ui.rememberBackdrop
import app.vanshajpahwa.sonora.ui.component.GlassPageBody
import app.vanshajpahwa.sonora.ui.component.LocalSideBarInset
import app.vanshajpahwa.sonora.ui.component.underSideBar
import app.vanshajpahwa.sonora.ui.component.GlassPinnedBar
import app.vanshajpahwa.sonora.ui.component.rememberGlassTheme
import androidx.compose.runtime.snapshotFlow
import androidx.compose.foundation.layout.fillMaxSize
import app.vanshajpahwa.sonora.ui.component.LibraryShortcuts
import app.vanshajpahwa.sonora.ui.component.NewPlaylistSheet
import app.vanshajpahwa.sonora.ui.navigation.destination.library.LibraryDynamicPlaylistDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.CatalogDestination
import app.vanshajpahwa.sonora.ui.icon.AutoGraph
import app.vanshajpahwa.sonora.ui.icon.Search
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.navigation.destination.list.AlbumDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.LocalPlaylistDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.PlaylistDestination
import app.vanshajpahwa.domain.manager.YouTubeSession
import app.vanshajpahwa.sonora.ui.navigation.destination.home.AnalyticsDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.home.SettingsDestination
import app.vanshajpahwa.sonora.ui.component.RippleIconButton
import app.vanshajpahwa.sonora.viewModel.LibraryViewModel
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.rememberHazeState
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.compose.koinInject
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.library_search
import app.vanshajpahwa.sonora.resources.all
import app.vanshajpahwa.sonora.resources.analytics
import app.vanshajpahwa.sonora.resources.downloaded
import app.vanshajpahwa.sonora.resources.go_to_log_in_page
import app.vanshajpahwa.sonora.resources.sign_in_again
import app.vanshajpahwa.sonora.resources.sign_in_expired
import app.vanshajpahwa.sonora.resources.sign_in_offer_text
import app.vanshajpahwa.sonora.resources.sign_in_offer_title
import app.vanshajpahwa.sonora.resources.library_playlists_mine
import app.vanshajpahwa.sonora.resources.library_playlists_youtube
import app.vanshajpahwa.sonora.resources.library_tab_mixes
import app.vanshajpahwa.sonora.resources.library_youtube_playlists_missing
import app.vanshajpahwa.sonora.resources.playlists
import app.vanshajpahwa.sonora.resources.saved
import app.vanshajpahwa.sonora.resources.state_error_retry
import app.vanshajpahwa.sonora.resources.sync_playlist_warning
import app.vanshajpahwa.sonora.resources.unsync_playlist_warning
import app.vanshajpahwa.sonora.resources.warning
import app.vanshajpahwa.sonora.resources.chart
import app.vanshajpahwa.sonora.resources.library
import app.vanshajpahwa.sonora.resources.no_mixes_found
import app.vanshajpahwa.sonora.resources.playlist_name_cannot_be_empty
import app.vanshajpahwa.sonora.ui.component.ConfirmDialog
import app.vanshajpahwa.sonora.ui.component.SonoraTopBar
import app.vanshajpahwa.sonora.ui.component.PlainIconButton
import app.vanshajpahwa.sonora.resources.sync
import app.vanshajpahwa.sonora.resources.unsync_playlist

@OptIn(ExperimentalMaterial3Api::class, ExperimentalHazeMaterialsApi::class)
@Composable
fun LibraryScreen(
    innerPadding: PaddingValues,
    viewModel: LibraryViewModel = koinViewModel(),
    sharedViewModel: SharedViewModel = koinInject(),
    navController: NavController,
    onScrolling: (onTop: Boolean) -> Unit = {},
) {
    val density = LocalDensity.current

    val localTrackingEnabled by viewModel.localTrackingEnabled.collectAsStateWithLifecycle(initialValue = true)
    // Null until it has been read, and nothing for a signed-out account is shown before then.
    val signedIn by viewModel.signedIn.collectAsStateWithLifecycle()
    val loggedIn = signedIn == true
    val signInExpired by YouTubeSession.expired.collectAsStateWithLifecycle()
    val expired = loggedIn && signInExpired
    val nowPlaying by viewModel.nowPlayingVideoId.collectAsStateWithLifecycle()
    val youTubeMixForYou by viewModel.youTubeMixForYou.collectAsStateWithLifecycle()
    val listCanvasSong by viewModel.listCanvasSong.collectAsStateWithLifecycle()
    val localPlaylistCovers by viewModel.localPlaylistCovers.collectAsStateWithLifecycle()
    val newPlaylistSources by viewModel.newPlaylistSources.collectAsStateWithLifecycle()
    val recentlyAdded by viewModel.recentlyAdded.collectAsStateWithLifecycle()
    val accountThumbnail by viewModel.accountThumbnail.collectAsStateWithLifecycle()
    val downloadedShortcut by viewModel.downloadedShortcut.collectAsStateWithLifecycle()
    val mostPlayedShortcut by viewModel.mostPlayedShortcut.collectAsStateWithLifecycle()
    val favoriteCount by viewModel.favoriteCount.collectAsStateWithLifecycle()
    val followedCount by viewModel.followedCount.collectAsStateWithLifecycle()

    // Library gets its own backdrop rather than reusing the app level one, for the same reason Home
    // does: the nav graph is already wrapped in a layerBackdrop, so glass drawn inside it would be
    // sampling the layer it is drawing into and take the RuntimeShader down. The source is the page
    // body, and the pinned header that samples it is a sibling of the body, never inside it.
    val libraryGlass = rememberGlassTheme()
    val libraryBackdrop = rememberBackdrop(MaterialTheme.colorScheme.background)
    // Whether the open tab has scrolled content under the pinned header.
    var contentUnderBar by remember { mutableStateOf(false) }
    val hazeState =
        rememberHazeState(
            blurEnabled = true,
        )

    // Kept with the page, so coming back lays the list out under the header from the first frame.
    var topAppBarHeightPx by rememberSaveable { mutableIntStateOf(0) }
    val topAppBarHeight = with(density) { topAppBarHeightPx.toDp() }
    val reloadDestination by sharedViewModel.reloadDestination.collectAsStateWithLifecycle()
    val scrollToTop: suspend (ScrollableState, suspend () -> Unit) -> Unit = { state, scroll ->
        if (reloadDestination == LibraryDestination::class) {
            if (state.canScrollBackward) scroll()
            sharedViewModel.reloadDestinationDone()
        }
    }
    var showAddSheet by remember { mutableStateOf(false) }

    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val chosenFilter by viewModel.playlistFilter.collectAsStateWithLifecycle()
    val playlistRows by viewModel.playlistRows.collectAsStateWithLifecycle()
    val youTubeLoading by viewModel.youTubePlaylistLoading.collectAsStateWithLifecycle()
    val youTubeMissing by viewModel.youTubePlaylistMissing.collectAsStateWithLifecycle()
    val playlistsRefreshing by viewModel.playlistsRefreshing.collectAsStateWithLifecycle()

    // All is always there. YouTube needs an account, and shows while its list is still being read
    // so a remembered choice of it is not replaced by All for the length of a request.
    val availableFilters =
        remember(playlistRows, loggedIn, youTubeLoading) {
            LibraryPlaylistFilter.entries.filter { filter ->
                when (filter) {
                    LibraryPlaylistFilter.ALL -> true
                    LibraryPlaylistFilter.YOUTUBE ->
                        loggedIn && (youTubeLoading || playlistRows.any { filter in it.sources })
                    else -> playlistRows.any { filter in it.sources }
                }
            }
        }
    val shownFilter = chosenFilter.takeIf { it in availableFilters } ?: LibraryPlaylistFilter.ALL
    val shownRows =
        remember(playlistRows, shownFilter) {
            if (shownFilter == LibraryPlaylistFilter.ALL) playlistRows else playlistRows.filter { shownFilter in it.sources }
        }

    var menuPlaylistId by remember { mutableStateOf<Long?>(null) }

    // What is on the device keeps itself up to date in the view model. Only the lists that come from
    // the account are asked for here, and only while there is nothing to show for them.
    // Not asked again while YouTube refuses the sign-in. A new sign-in clears that, and this runs
    // once more.
    LaunchedEffect(currentTab, signedIn, signInExpired) {
        if (signedIn == null || signInExpired) return@LaunchedEffect
        when (currentTab) {
            LibraryTab.LIBRARY -> Unit

            LibraryTab.PLAYLISTS -> {
                if (loggedIn) viewModel.getYouTubePlaylist(onlyIfEmpty = true) else viewModel.clearYouTubePlaylist()
            }

            LibraryTab.MIXES -> {
                if (loggedIn && youTubeMixForYou.data.isNullOrEmpty()) {
                    viewModel.getYouTubeMixedForYou()
                }
            }
        }
    }

    GlassPageBody(libraryGlass, libraryBackdrop, Modifier.fillMaxSize()) {
        Crossfade(
            modifier = Modifier.hazeSource(hazeState),
            targetState = currentTab,
        ) { tab ->
            when (tab) {
                LibraryTab.LIBRARY -> {
                    val state = rememberLazyListState()
                    LaunchedEffect(reloadDestination) { scrollToTop(state) { state.animateScrollToItem(0) } }
                    LaunchedEffect(state) {
                        state.barExpandedFlow().collect { onScrolling.invoke(it) }
                    }
                    LaunchedEffect(state) {
                        snapshotFlow { state.canScrollBackward }.collect { contentUnderBar = it }
                    }
                    LazyColumn(
                        modifier = Modifier.underSideBar(),
                        contentPadding =
                            innerPadding.copy(
                                start = LocalSideBarInset.current,
                                top = topAppBarHeight,
                            ),
                        state = state,
                    ) {
                        item {
                            Box {
                                // A gentle ramp behind the shortcuts. With glass on the glow
                                // behind the page is the one wash, so this is not drawn.
                                if (!libraryGlass) {
                                    Box(
                                        modifier =
                                            Modifier
                                                .matchParentSize()
                                                .underSideBar()
                                                .background(
                                                    Brush.verticalGradient(
                                                        listOf(
                                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                                            MaterialTheme.colorScheme.background,
                                                        ),
                                                    ),
                                                ),
                                    )
                                }
                            LibraryShortcuts(
                                downloaded = downloadedShortcut,
                                mostPlayed = mostPlayedShortcut,
                                favoriteCount = favoriteCount,
                                followedCount = followedCount,
                                onDownloaded = {
                                    navController.navigate(
                                        LibraryDynamicPlaylistDestination(
                                            type = LibraryDynamicPlaylistType.Downloaded.toStringParams(),
                                        ),
                                    )
                                },
                                onMostPlayed = {
                                    navController.navigate(
                                        LibraryDynamicPlaylistDestination(
                                            type = LibraryDynamicPlaylistType.MostPlayed.toStringParams(),
                                        ),
                                    )
                                },
                                onFavorite = {
                                    navController.navigate(
                                        LibraryDynamicPlaylistDestination(
                                            type = LibraryDynamicPlaylistType.Favorite.toStringParams(),
                                        ),
                                    )
                                },
                                onFollowed = {
                                    navController.navigate(
                                        LibraryDynamicPlaylistDestination(
                                            type = LibraryDynamicPlaylistType.Followed.toStringParams(),
                                        ),
                                    )
                                },
                                onAlbums = {
                                    navController.navigate(CatalogDestination(type = CatalogDestination.ALBUMS))
                                },
                                onPodcasts = {
                                    navController.navigate(CatalogDestination(type = CatalogDestination.PODCASTS))
                                },
                                translucent = libraryGlass,
                            )
                            }
                            Spacer(Modifier.height(6.dp))
                        }

                        if (!listCanvasSong.data.isNullOrEmpty()) {
                            item {
                                LibraryItem(
                                    state =
                                        LibraryItemState(
                                            type = LibraryItemType.CanvasSong,
                                            data = listCanvasSong.data ?: emptyList(),
                                            isLoading = listCanvasSong is LocalResource.Loading,
                                        ),
                                    navController = navController,
                                )
                            }
                        }

                        item {
                            LibraryItem(
                                state =
                                    LibraryItemState(
                                        type =
                                            LibraryItemType.RecentlyAdded(
                                                playingVideoId = nowPlaying,
                                            ),
                                        data = recentlyAdded.data ?: emptyList(),
                                        isLoading = recentlyAdded is LocalResource.Loading,
                                    ),
                                navController = navController,
                            )
                        }
                        item {
                            EndOfPage()
                        }
                    }
                }

                LibraryTab.PLAYLISTS -> {
                    val state = rememberLazyListState()
                    LaunchedEffect(reloadDestination) { scrollToTop(state) { state.animateScrollToItem(0) } }
                    LaunchedEffect(state) {
                        state.barExpandedFlow().collect { onScrolling.invoke(it) }
                    }
                    LaunchedEffect(state) {
                        snapshotFlow { state.canScrollBackward }.collect { contentUnderBar = it }
                    }
                    // Another chip is another list, so it starts from its top.
                    var listedFilter by rememberSaveable { mutableStateOf(shownFilter) }
                    LaunchedEffect(shownFilter) {
                        if (listedFilter == shownFilter) return@LaunchedEffect
                        listedFilter = shownFilter
                        state.scrollToItem(0)
                    }
                    val showExpired =
                        expired && !youTubeLoading &&
                            (shownFilter == LibraryPlaylistFilter.ALL || shownFilter == LibraryPlaylistFilter.YOUTUBE)
                    // The list keeps its first visible row in place, so a card added above that row
                    // would sit out of sight under the bar.
                    LaunchedEffect(showExpired) {
                        if (showExpired && state.firstVisibleItemIndex <= 1) state.scrollToItem(0)
                    }
                    val listPadding = innerPadding.copy(top = topAppBarHeight)
                    val pullToRefreshState = rememberPullToRefreshState()
                    PullToRefreshBox(
                        modifier = Modifier.fillMaxSize(),
                        state = pullToRefreshState,
                        onRefresh = { viewModel.refreshPlaylists() },
                        isRefreshing = playlistsRefreshing,
                        indicator = {
                            PullToRefreshDefaults.Indicator(
                                state = pullToRefreshState,
                                isRefreshing = playlistsRefreshing,
                                modifier =
                                    Modifier
                                        .align(Alignment.TopCenter)
                                        .padding(top = listPadding.calculateTopPadding()),
                                containerColor = PullToRefreshDefaults.indicatorContainerColor,
                                color = PullToRefreshDefaults.indicatorColor,
                                maxDistance = PullToRefreshDefaults.PositionalThreshold,
                            )
                        },
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = listPadding,
                            state = state,
                        ) {
                            if (showExpired) {
                                item(key = "sign_in_expired") {
                                    SignInCard(
                                        title = stringResource(Res.string.sign_in_expired),
                                        actionLabel = stringResource(Res.string.sign_in_again),
                                        onAction = { SignInIntro.open() },
                                        glass = libraryGlass,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    )
                                }
                            }
                            // Only the lists a new playlist would join offer to make one.
                            if (shownFilter == LibraryPlaylistFilter.ALL || shownFilter == LibraryPlaylistFilter.MINE) {
                                item(key = "new_playlist") {
                                    LibraryPlaylistActions(
                                        onNewPlaylist = {
                                            viewModel.loadNewPlaylistSources()
                                            showAddSheet = true
                                        },
                                        onImport = { navController.navigate(SpotifyImportDestination()) { launchSingleTop = true } },
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    )
                                }
                            }
                            items(shownRows, key = { it.key }) { row ->
                                val shownItem = row.sources[row.shownAs(shownFilter)]
                                LibraryPlaylistListRow(
                                    row = row,
                                    filter = shownFilter,
                                    collageCovers =
                                        (shownItem as? LocalPlaylistEntity)?.let { localPlaylistCovers[it.id] }.orEmpty(),
                                    onClick = { item -> openLibraryPlaylist(navController, item) },
                                    // The menu of a playlist kept on this device. The other kinds
                                    // have theirs on their own page, where their songs are loaded.
                                    onMenu =
                                        if (shownItem is LocalPlaylistEntity) {
                                            { item -> menuPlaylistId = (item as? LocalPlaylistEntity)?.id }
                                        } else {
                                            null
                                        },
                                )
                            }
                            if (loggedIn && youTubeLoading && shownRows.isEmpty() && shownFilter == LibraryPlaylistFilter.YOUTUBE) {
                                item(key = "youtube_loading") {
                                    CenterLoadingBox(Modifier.fillMaxWidth().height(160.dp))
                                }
                            }
                            if (loggedIn && !expired && youTubeMissing && !youTubeLoading && shownFilter == LibraryPlaylistFilter.ALL) {
                                item(key = "youtube_missing") {
                                    LibraryPlaylistsNotice(
                                        message = stringResource(Res.string.library_youtube_playlists_missing),
                                        actionLabel = stringResource(Res.string.state_error_retry),
                                        onAction = { viewModel.getYouTubePlaylist() },
                                    )
                                }
                            }
                            item(key = "end_of_page") {
                                EndOfPage()
                            }
                        }
                    }
                }

                LibraryTab.MIXES -> {
                    if (loggedIn && !expired) {
                        GridLibraryPlaylist(
                            navController,
                            innerPadding.copy(top = topAppBarHeight),
                            youTubeMixForYou,
                            emptyText = Res.string.no_mixes_found,
                            onScrolling = onScrolling,
                            onContentUnderBar = { contentUnderBar = it },
                            onState = { state ->
                                LaunchedEffect(reloadDestination) { scrollToTop(state) { state.animateScrollToItem(0) } }
                            },
                        ) {
                            viewModel.getYouTubeMixedForYou()
                        }
                    } else if (expired || signedIn == false) {
                        // Mixes are built by YouTube for an account, so without a working one
                        // there is nothing to list and the page says how to get them.
                        LaunchedEffect(Unit) {
                            contentUnderBar = false
                            onScrolling.invoke(true)
                        }
                        Box(
                            modifier = Modifier.fillMaxSize().padding(innerPadding.copy(top = topAppBarHeight)),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (expired) {
                                SignInCard(
                                    title = stringResource(Res.string.sign_in_expired),
                                    actionLabel = stringResource(Res.string.sign_in_again),
                                    onAction = { SignInIntro.open() },
                                    glass = libraryGlass,
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                )
                            } else {
                                SignInCard(
                                    title = stringResource(Res.string.sign_in_offer_title),
                                    text = stringResource(Res.string.sign_in_offer_text),
                                    actionLabel = stringResource(Res.string.go_to_log_in_page),
                                    onAction = { SignInIntro.open() },
                                    glass = libraryGlass,
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    if (showAddSheet) {
        NewPlaylistSheet(
            sources = newPlaylistSources,
            onDismiss = { showAddSheet = false },
            onCreate = { name, source -> viewModel.createPlaylist(name, source) },
        )
    }
    LibraryPlaylistMenu(viewModel, menuPlaylistId, onDismiss = { menuPlaylistId = null })
    Box {
        GlassPinnedBar(
            backdrop = libraryBackdrop.takeIf { libraryGlass },
            visible = { contentUnderBar },
            modifier = Modifier.matchParentSize(),
        )
        Column(
            Modifier
                .background(Color.Transparent)
                .then(
                    if (libraryGlass) {
                        Modifier
                    } else {
                        Modifier.pinnedBarBackground(null, hazeState)
                    },
                ).onGloballyPositioned { coordinates ->
                    topAppBarHeightPx = coordinates.size.height
                },
        ) {
            SonoraTopBar(
                title = stringResource(Res.string.library),
                actions = {
                    // Hidden while local tracking is off. Nothing is recorded in that state, so the
                    // screen behind this icon can only show zeroes, and an entry point to a guaranteed
                    // empty screen is worse than no entry point.
                    if (localTrackingEnabled) {
                        PlainIconButton(
                            onClick = {
                                navController.navigate(AnalyticsDestination)
                            },
                            contentDescription = stringResource(Res.string.analytics),
                        ) {
                            // The "NEW" tag that used to sit here was rendered at 5sp, less than half
                            // the smallest role in the scale and unreadable at arm's length, which is
                            // the one distance this app is designed for. A label nobody can read is not
                            // a label. Analytics is also no longer new, so the tag went rather than
                            // growing to a legible size and permanently crowding the icon.
                            Icon(SonoraIcons.AutoGraph, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground)
                        }
                    }
                    PlainIconButton(
                        onClick = { navController.navigate(LibrarySearchDestination) { launchSingleTop = true } },
                        contentDescription = stringResource(Res.string.library_search),
                    ) {
                        Icon(SonoraIcons.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground)
                    }
                    // Rightmost, the same slot it occupies on Home and Search, so reaching Settings
                    // does not change with the tab.
                    AccountSettingsButton(avatarUrl = accountThumbnail) {
                        navController.navigate(SettingsDestination)
                    }
                },
            )
            // No backdrop: the bar sits on the pinned header, which is glass once the page has
            // scrolled under it, and a second glass layer is never drawn on the first.
            SwitchBar(
                choices =
                    listOf(
                        Choice(LibraryTab.LIBRARY, stringResource(Res.string.library)),
                        Choice(LibraryTab.PLAYLISTS, stringResource(Res.string.playlists)),
                        Choice(LibraryTab.MIXES, stringResource(Res.string.library_tab_mixes)),
                    ),
                selected = currentTab,
                onSelect = { viewModel.setCurrentTab(it) },
                modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 8.dp),
            )
            if (currentTab == LibraryTab.PLAYLISTS) {
                ChoiceChipRow(
                    choices =
                        availableFilters.map { filter ->
                            Choice(
                                filter,
                                when (filter) {
                                    LibraryPlaylistFilter.ALL -> stringResource(Res.string.all)
                                    LibraryPlaylistFilter.MINE -> stringResource(Res.string.library_playlists_mine)
                                    LibraryPlaylistFilter.YOUTUBE -> stringResource(Res.string.library_playlists_youtube)
                                    LibraryPlaylistFilter.SAVED -> stringResource(Res.string.saved)
                                    LibraryPlaylistFilter.DOWNLOADED -> stringResource(Res.string.downloaded)
                                },
                            )
                        },
                    selected = shownFilter,
                    onSelect = { viewModel.setPlaylistFilter(it) },
                    contentPadding = PaddingValues(horizontal = 16.dp),
                )
            }
        }
    }
}

/** The menu of a local playlist with everything it can ask or show. Closed while [playlistId] is null. */
@Composable
internal fun LibraryPlaylistMenu(
    viewModel: LibraryViewModel,
    playlistId: Long?,
    onDismiss: () -> Unit,
) {
    val yourLocalPlaylist by viewModel.yourLocalPlaylist.collectAsStateWithLifecycle()
    // The local playlist id a sync or unsync is being confirmed for, and which of the two it is.
    var confirmSync by remember { mutableStateOf<Pair<Long, Boolean>?>(null) }
    val menuPlaylist = playlistId?.let { id -> yourLocalPlaylist.data?.firstOrNull { it.id == id } }
    if (menuPlaylist != null) {
        LocalPlaylistBottomSheet(
            isBottomSheetVisible = true,
            onDismiss = onDismiss,
            title = menuPlaylist.title,
            ytPlaylistId = menuPlaylist.youtubePlaylistId,
            onEditTitle = { newTitle -> viewModel.renameLocalPlaylist(menuPlaylist.id, newTitle) },
            onEditThumbnail = { uri -> viewModel.setLocalPlaylistCover(menuPlaylist.id, uri) },
            onAddToQueue = { viewModel.addLocalPlaylistToQueue(menuPlaylist.id) },
            onSync = {
                confirmSync =
                    menuPlaylist.id to (menuPlaylist.syncState == LocalPlaylistEntity.YouTubeSyncState.Synced)
            },
            onUpdatePlaylist = { viewModel.updateSyncedLocalPlaylist(menuPlaylist.id) },
            onDelete = { viewModel.deleteLocalPlaylist(menuPlaylist.id) },
        )
    }
    confirmSync?.let { (id, isSynced) ->
        ConfirmDialog(
            title = stringResource(Res.string.warning),
            text =
                stringResource(
                    if (isSynced) Res.string.unsync_playlist_warning else Res.string.sync_playlist_warning,
                ),
            confirmText = stringResource(if (isSynced) Res.string.unsync_playlist else Res.string.sync),
            onConfirm = {
                if (isSynced) viewModel.unsyncLocalPlaylist(id) else viewModel.syncLocalPlaylist(id)
                confirmSync = null
            },
            onDismiss = { confirmSync = null },
        )
    }
    val loadingDialog by viewModel.showLoadingDialog.collectAsStateWithLifecycle()
    if (loadingDialog.first) {
        LoadingDialog(true, loadingDialog.second)
    }
}

/** Opens the page of a playlist list item, by the kind of item it is. */
internal fun openLibraryPlaylist(
    navController: NavController,
    item: PlaylistType,
) {
    when (item) {
        is LocalPlaylistEntity -> navController.navigate(LocalPlaylistDestination(item.id))
        is PlaylistsResult -> navController.navigate(PlaylistDestination(item.browseId, isYourYouTubePlaylist = true))
        is AlbumEntity -> navController.navigate(AlbumDestination(item.browseId))
        is PlaylistEntity -> navController.navigate(PlaylistDestination(item.id))
        else -> Unit
    }
}
