package app.vanshajpahwa.sonora.ui.screen.library

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import app.vanshajpahwa.sonora.ui.component.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import app.vanshajpahwa.common.LibraryChipType
import app.vanshajpahwa.domain.utils.LocalResource
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.sonora.extension.barExpandedFlow
import app.vanshajpahwa.sonora.extension.copy
import app.vanshajpahwa.sonora.ui.component.AccountSettingsButton
import app.vanshajpahwa.sonora.ui.component.Chip
import app.vanshajpahwa.sonora.ui.component.EndOfPage
import app.vanshajpahwa.sonora.ui.component.GridLibraryPlaylist
import app.vanshajpahwa.sonora.ui.component.LibraryItem
import app.vanshajpahwa.sonora.ui.component.LibraryItemState
import app.vanshajpahwa.sonora.ui.component.LibraryItemType
import app.vanshajpahwa.sonora.expect.ui.rememberBackdrop
import app.vanshajpahwa.sonora.ui.component.GlassPageBody
import app.vanshajpahwa.sonora.ui.component.GlassPinnedBar
import app.vanshajpahwa.sonora.ui.component.rememberGlassTheme
import androidx.compose.runtime.snapshotFlow
import androidx.compose.foundation.layout.fillMaxSize
import app.vanshajpahwa.sonora.ui.component.LibraryShortcuts
import app.vanshajpahwa.sonora.ui.component.NewPlaylistSheet
import app.vanshajpahwa.sonora.ui.navigation.destination.library.LibraryDynamicPlaylistDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.CatalogDestination
import app.vanshajpahwa.sonora.ui.icon.AutoGraph
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.navigation.destination.home.AnalyticsDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.home.SettingsDestination
import app.vanshajpahwa.sonora.ui.component.RippleIconButton
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.LibraryViewModel
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.analytics
import app.vanshajpahwa.sonora.resources.chart
import app.vanshajpahwa.sonora.resources.downloaded_playlists
import app.vanshajpahwa.sonora.resources.favorite_playlists
import app.vanshajpahwa.sonora.resources.favorite_podcasts
import app.vanshajpahwa.sonora.resources.library
import app.vanshajpahwa.sonora.resources.mix_for_you
import app.vanshajpahwa.sonora.resources.no_YouTube_playlists
import app.vanshajpahwa.sonora.resources.no_favorite_playlists
import app.vanshajpahwa.sonora.resources.no_favorite_podcasts
import app.vanshajpahwa.sonora.resources.no_mixes_found
import app.vanshajpahwa.sonora.resources.no_playlists_added
import app.vanshajpahwa.sonora.resources.no_playlists_downloaded
import app.vanshajpahwa.sonora.resources.playlist_name_cannot_be_empty
import app.vanshajpahwa.sonora.resources.your_library
import app.vanshajpahwa.sonora.resources.your_playlists
import app.vanshajpahwa.sonora.resources.your_youtube_playlists

@OptIn(ExperimentalMaterial3Api::class, ExperimentalHazeMaterialsApi::class)
@Composable
fun LibraryScreen(
    innerPadding: PaddingValues,
    viewModel: LibraryViewModel = koinViewModel(),
    navController: NavController,
    onScrolling: (onTop: Boolean) -> Unit = {},
) {
    val density = LocalDensity.current

    val localTrackingEnabled by viewModel.localTrackingEnabled.collectAsStateWithLifecycle(initialValue = true)
    val loggedIn by viewModel.youtubeLoggedIn.collectAsStateWithLifecycle(initialValue = false)
    val nowPlaying by viewModel.nowPlayingVideoId.collectAsStateWithLifecycle()
    val youTubePlaylist by viewModel.youTubePlaylist.collectAsStateWithLifecycle()
    val youTubeMixForYou by viewModel.youTubeMixForYou.collectAsStateWithLifecycle()
    val listCanvasSong by viewModel.listCanvasSong.collectAsStateWithLifecycle()
    val yourLocalPlaylist by viewModel.yourLocalPlaylist.collectAsStateWithLifecycle()
    val localPlaylistCovers by viewModel.localPlaylistCovers.collectAsStateWithLifecycle()
    val newPlaylistSources by viewModel.newPlaylistSources.collectAsStateWithLifecycle()
    val favoritePlaylist by viewModel.favoritePlaylist.collectAsStateWithLifecycle()
    val downloadedPlaylist by viewModel.downloadedPlaylist.collectAsStateWithLifecycle()
    val favoritePodcasts by viewModel.favoritePodcasts.collectAsStateWithLifecycle()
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

    var topAppBarHeight by remember {
        mutableStateOf(0.dp)
    }
    var showAddSheet by remember { mutableStateOf(false) }

    LaunchedEffect(nowPlaying) {
        Logger.w("LibraryScreen", "Check nowPlaying: $nowPlaying")
        viewModel.getRecentlyAdded()
    }

    val chipRowState = rememberScrollState()
    val currentFilter by viewModel.currentScreen.collectAsStateWithLifecycle()

    LaunchedEffect(currentFilter) {
        when (currentFilter) {
            LibraryChipType.YOUTUBE_MUSIC_PLAYLIST -> {
                if (youTubePlaylist.data.isNullOrEmpty()) {
                    viewModel.getYouTubePlaylist()
                }
            }

            LibraryChipType.YOUTUBE_MIX_FOR_YOU -> {
                if (youTubeMixForYou.data.isNullOrEmpty()) {
                    viewModel.getYouTubeMixedForYou()
                }
            }

            LibraryChipType.YOUR_LIBRARY -> {
                viewModel.getCanvasSong()
                viewModel.getRecentlyAdded()
            }

            LibraryChipType.LOCAL_PLAYLIST -> {
                viewModel.getLocalPlaylist()
            }

            LibraryChipType.FAVORITE_PLAYLIST -> {
                viewModel.getPlaylistFavorite()
            }

            LibraryChipType.DOWNLOADED_PLAYLIST -> {
                viewModel.getDownloadedPlaylist()
            }

            LibraryChipType.FAVORITE_PODCAST -> {
                viewModel.getFavoritePodcasts()
            }

        }
    }

    GlassPageBody(libraryGlass, libraryBackdrop, Modifier.fillMaxSize()) {
        Crossfade(
            modifier = Modifier.hazeSource(hazeState),
            targetState = currentFilter,
        ) { filter ->
            when (filter) {
                LibraryChipType.YOUR_LIBRARY -> {
                    val state = rememberLazyListState()
                    LaunchedEffect(state) {
                        state.barExpandedFlow().collect { onScrolling.invoke(it) }
                    }
                    LaunchedEffect(state) {
                        snapshotFlow { state.canScrollBackward }.collect { contentUnderBar = it }
                    }
                    LazyColumn(
                        contentPadding =
                            innerPadding.copy(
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

                LibraryChipType.YOUTUBE_MUSIC_PLAYLIST -> {
                    GridLibraryPlaylist(
                        navController,
                        innerPadding.copy(top = topAppBarHeight),
                        youTubePlaylist,
                        emptyText = Res.string.no_YouTube_playlists,
                        onScrolling = onScrolling,
                        onContentUnderBar = { contentUnderBar = it },
                    ) {
                        viewModel.getYouTubePlaylist()
                    }
                }

                LibraryChipType.YOUTUBE_MIX_FOR_YOU -> {
                    GridLibraryPlaylist(
                        navController,
                        innerPadding.copy(top = topAppBarHeight),
                        youTubeMixForYou,
                        emptyText = Res.string.no_mixes_found,
                        onScrolling = onScrolling,
                        onContentUnderBar = { contentUnderBar = it },
                    ) {
                        viewModel.getYouTubeMixedForYou()
                    }
                }

                LibraryChipType.LOCAL_PLAYLIST -> {
                    GridLibraryPlaylist(
                        navController,
                        innerPadding.copy(top = topAppBarHeight),
                        yourLocalPlaylist,
                        onScrolling = onScrolling,
                        onContentUnderBar = { contentUnderBar = it },
                        emptyText = Res.string.no_playlists_added,
                        createNewPlaylist = {
                            viewModel.loadNewPlaylistSources()
                            showAddSheet = true
                        },
                        localPlaylistCovers = localPlaylistCovers,
                        glass = libraryGlass,
                    ) {
                        viewModel.getLocalPlaylist()
                    }
                }

                LibraryChipType.FAVORITE_PLAYLIST -> {
                    GridLibraryPlaylist(
                        navController,
                        innerPadding.copy(top = topAppBarHeight),
                        favoritePlaylist,
                        emptyText = Res.string.no_favorite_playlists,
                        onScrolling = onScrolling,
                        onContentUnderBar = { contentUnderBar = it },
                    ) {
                        viewModel.getPlaylistFavorite()
                    }
                }

                LibraryChipType.DOWNLOADED_PLAYLIST -> {
                    GridLibraryPlaylist(
                        navController,
                        innerPadding.copy(top = topAppBarHeight),
                        downloadedPlaylist,
                        emptyText = Res.string.no_playlists_downloaded,
                        onScrolling = onScrolling,
                        onContentUnderBar = { contentUnderBar = it },
                    ) {
                        viewModel.getDownloadedPlaylist()
                    }
                }

                LibraryChipType.FAVORITE_PODCAST -> {
                    GridLibraryPlaylist(
                        navController,
                        innerPadding.copy(top = topAppBarHeight),
                        favoritePodcasts,
                        emptyText = Res.string.no_favorite_podcasts,
                        onScrolling = onScrolling,
                        onContentUnderBar = { contentUnderBar = it },
                    ) {
                        viewModel.getFavoritePodcasts()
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
                        Modifier.hazeEffect(hazeState, style = HazeMaterials.ultraThin()) {
                            blurEnabled = true
                        }
                    },
                ).onGloballyPositioned { coordinates ->
                    topAppBarHeight = with(density) { coordinates.size.height.toDp() }
                },
        ) {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.library),
                        style = typo().titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                    ),
                actions = {
                    // Hidden while local tracking is off. Nothing is recorded in that state, so the
                    // screen behind this icon can only show zeroes, and an entry point to a guaranteed
                    // empty screen is worse than no entry point.
                    if (localTrackingEnabled) {
                        IconButton(
                            onClick = {
                                navController.navigate(AnalyticsDestination)
                            },
                        ) {
                            // The "NEW" tag that used to sit here was rendered at 5sp, less than half
                            // the smallest role in the scale and unreadable at arm's length, which is
                            // the one distance this app is designed for. A label nobody can read is not
                            // a label. Analytics is also no longer new, so the tag went rather than
                            // growing to a legible size and permanently crowding the icon.
                            Icon(SonoraIcons.AutoGraph, stringResource(Res.string.analytics), tint = MaterialTheme.colorScheme.onBackground)
                        }
                    }
                    // Rightmost, the same slot it occupies on Home and Search, so reaching Settings
                    // does not change with the tab.
                    AccountSettingsButton(avatarUrl = accountThumbnail) {
                        navController.navigate(SettingsDestination)
                    }
                },
            )
            Row(
                modifier =
                    Modifier
                        .horizontalScroll(chipRowState)
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 8.dp)
                        .background(Color.Transparent),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                LibraryChipType.entries.forEach { type ->
                    if ((type == LibraryChipType.YOUTUBE_MUSIC_PLAYLIST || type == LibraryChipType.YOUTUBE_MIX_FOR_YOU) && !loggedIn) {
                        return@forEach
                    }
                    Chip(
                        isAnimated = false,
                        isSelected = type == currentFilter,
                        text =
                            when (type) {
                                LibraryChipType.YOUR_LIBRARY -> stringResource(Res.string.your_library)
                                LibraryChipType.YOUTUBE_MUSIC_PLAYLIST -> stringResource(Res.string.your_youtube_playlists)
                                LibraryChipType.YOUTUBE_MIX_FOR_YOU -> stringResource(Res.string.mix_for_you)
                                LibraryChipType.LOCAL_PLAYLIST -> stringResource(Res.string.your_playlists)
                                LibraryChipType.FAVORITE_PLAYLIST -> stringResource(Res.string.favorite_playlists)
                                LibraryChipType.DOWNLOADED_PLAYLIST -> stringResource(Res.string.downloaded_playlists)
                                LibraryChipType.FAVORITE_PODCAST -> stringResource(Res.string.favorite_podcasts)
                            },
                    ) {
                        viewModel.setCurrentScreen(type)
                    }
                }
            }
        }
    }
}