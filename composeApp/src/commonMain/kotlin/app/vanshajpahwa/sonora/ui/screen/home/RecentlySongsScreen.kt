package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.text.style.TextOverflow
import app.vanshajpahwa.sonora.ui.icon.Shuffle
import app.vanshajpahwa.sonora.resources.shuffle
import app.vanshajpahwa.sonora.viewModel.UIEvent
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.derivedStateOf
import app.vanshajpahwa.sonora.ui.component.QuietIconButton
import app.vanshajpahwa.sonora.ui.component.DetailActionRow
import app.vanshajpahwa.sonora.ui.component.DetailHeaderState
import app.vanshajpahwa.sonora.ui.component.DetailHeader
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import app.vanshajpahwa.common.Config
import app.vanshajpahwa.domain.data.entities.AlbumEntity
import app.vanshajpahwa.domain.data.entities.ArtistEntity
import app.vanshajpahwa.domain.data.entities.PlaylistEntity
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.mediaservice.handler.PlaylistType
import app.vanshajpahwa.domain.mediaservice.handler.QueueData
import app.vanshajpahwa.domain.utils.toTrack
import app.vanshajpahwa.sonora.expect.ui.rememberBackdrop
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.sonora.ui.component.ArtistFullWidthItems
import app.vanshajpahwa.sonora.ui.component.CenterLoadingBox
import app.vanshajpahwa.sonora.ui.component.EndOfPage
import app.vanshajpahwa.sonora.ui.component.ErrorState
import app.vanshajpahwa.sonora.ui.component.GlassPageBody
import app.vanshajpahwa.sonora.ui.component.rememberGlassTheme
import app.vanshajpahwa.sonora.resources.empty_recently_added
import app.vanshajpahwa.sonora.ui.component.LibraryEmptyState
import app.vanshajpahwa.sonora.ui.component.PlaylistFullWidthItems
import app.vanshajpahwa.sonora.ui.component.SongFullWidthItems
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.navigation.destination.list.AlbumDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.ArtistDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.PlaylistDestination
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.RecentlySongsViewModel
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.error
import app.vanshajpahwa.sonora.resources.recently_played
import app.vanshajpahwa.sonora.ui.component.NowPlayingBottomSheet
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable

@OptIn(ExperimentalMaterial3Api::class, ExperimentalHazeMaterialsApi::class)
@Composable
fun RecentlySongsScreen(
    innerPadding: PaddingValues,
    navController: NavController,
    viewModel: RecentlySongsViewModel = koinViewModel(),
    sharedViewModel: SharedViewModel = koinInject(),
) {
    val hazeState = rememberHazeState()
    val glassTheme = rememberGlassTheme(sharedViewModel)
    val pageBackdrop = rememberBackdrop(MaterialTheme.colorScheme.background)
    val listState = rememberLazyListState()

    val recentlyItems = viewModel.recentlySongs.collectAsLazyPagingItems()
    // Remembered, so a recomposition of the page keeps the two collectors it already has.
    val playingTrack by remember(sharedViewModel) { sharedViewModel.nowPlayingState.map { it?.songEntity } }.collectAsState(initial = null)
    // The rows had no kebab because this screen had no sheet to open. Recently added is a list of
    // songs like any other, so it gets the same actions the album and playlist lists have.
    var showBottomSheet by rememberSaveable { mutableStateOf(false) }
    var chosenSong: SongEntity? by remember { mutableStateOf(null) }
    val isPlaying by remember(sharedViewModel) { sharedViewModel.controllerState.map { it.isPlaying } }.collectAsState(initial = false)

    val pageTitle = stringResource(Res.string.recently_played)
    val headerState = remember(listState) { DetailHeaderState { listState.firstVisibleItemIndex > 1 } }
    // The big Play is in the second item of the list, after the spacer.
    val headerVisible by remember {
        derivedStateOf { headerState.playReached }
    }
    // The songs of the pages loaded so far. Albums, playlists and artists in the list are not played.
    val hasSongs = recentlyItems.itemSnapshotList.items.any { it is SongEntity }
    val queueData by sharedViewModel.getQueueDataState().collectAsStateWithLifecycle()
    // A row started on its own carries an id. The queue of the whole page has none.
    val isThisQueue = queueData?.data?.playlistName == pageTitle && queueData?.data?.playlistId == null
    val showPause = isThisQueue && isPlaying
    val playSongs: (Boolean) -> Unit = { shuffled ->
        val songs = recentlyItems.itemSnapshotList.items.filterIsInstance<SongEntity>()
        val tracks = (if (shuffled) songs.shuffled() else songs).map { it.toTrack() }
        val first = tracks.firstOrNull()
        if (first != null) {
            viewModel.setQueueData(
                QueueData.Data(
                    listTracks = ArrayList(tracks),
                    firstPlayedTrack = first,
                    playlistId = null,
                    playlistName = pageTitle,
                    playlistType = PlaylistType.RADIO,
                    continuation = null,
                ),
            )
            viewModel.loadMediaItem(first, Config.PLAYLIST_CLICK, 0)
        }
    }
    val onPlayPage: () -> Unit = {
        if (isThisQueue) sharedViewModel.onUIEvent(UIEvent.PlayPause) else playSongs(false)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GlassPageBody(glassTheme, pageBackdrop, Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier =
                    Modifier
                        .fillMaxSize()
                        .hazeSource(state = hazeState),
            ) {
                item {
                    Spacer(
                        Modifier.size(
                            innerPadding.calculateTopPadding() + 56.dp,
                        ),
                    )
                }
                item(key = "page_top") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = pageTitle,
                            style = typo().titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
                        )
                        // No download here: the list mixes songs with albums, playlists and
                        // artists, and has no download of its own.
                        DetailActionRow(
                            isPlaying = showPause,
                            onPlayPause = onPlayPage,
                            playModifier = headerState.playModifier,
                            playEnabled = hasSongs,
                        ) {
                            QuietIconButton(
                                icon = SonoraIcons.Shuffle,
                                contentDescription = stringResource(Res.string.shuffle),
                                onClick = { playSongs(true) },
                                enabled = hasSongs,
                            )
                        }
                    }
                }

                // itemCount is 0 both before the first page loads and when there is genuinely nothing.
                // Gating on loadState keeps a spinner-less blank from being labelled "empty" while the
                // first page is still in flight.
                if (recentlyItems.itemCount == 0 &&
                    recentlyItems.loadState.refresh !is androidx.paging.LoadState.Loading
                ) {
                    item {
                        LibraryEmptyState(
                            message = stringResource(Res.string.empty_recently_added),
                        )
                    }
                }
                items(
                    count = recentlyItems.itemCount,
                    key = { index ->
                        // peek, not get: the list asks for keys well beyond the rows on screen, and
                        // get would tell paging each of those rows had been reached.
                        val item = recentlyItems.peek(index)
                        when (item) {
                            is SongEntity -> "song_${item.videoId}_$index"
                            is AlbumEntity -> "album_${item.browseId}_$index"
                            is PlaylistEntity -> "playlist_${item.id}_$index"
                            is ArtistEntity -> "artist_${item.channelId}_$index"
                            else -> index.toString()
                        }
                    },
                ) { index ->
                    val item = recentlyItems[index]
                    when (item) {
                        is SongEntity -> {
                            val recentlyAddedString = stringResource(Res.string.recently_played)
                            SongFullWidthItems(
                                songEntity = item,
                                showDuration = true,
                                onMoreClickListener = {
                                    chosenSong = item
                                    showBottomSheet = true
                                },
                                isPlaying = playingTrack?.videoId == item.videoId && isPlaying,
                                onClickListener = { videoId ->
                                    val firstQueue = item.toTrack()
                                    viewModel.setQueueData(
                                        QueueData.Data(
                                            listTracks = arrayListOf(firstQueue),
                                            firstPlayedTrack = firstQueue,
                                            playlistId = "RDAMVM$videoId",
                                            playlistName = recentlyAddedString,
                                            playlistType = PlaylistType.RADIO,
                                            continuation = null,
                                        ),
                                    )
                                    viewModel.loadMediaItem(
                                        firstQueue,
                                        Config.SONG_CLICK,
                                        0,
                                    )
                                },
                                onAddToQueue = {
                                    sharedViewModel.addListToQueue(
                                        arrayListOf(item.toTrack()),
                                    )
                                },
                                modifier = Modifier.animateItem(),
                            )
                        }

                        is AlbumEntity -> {
                            PlaylistFullWidthItems(
                                data = item,
                                onClickListener = {
                                    navController.navigate(
                                        AlbumDestination(
                                            item.browseId,
                                        ),
                                    )
                                },
                                modifier = Modifier.animateItem(),
                            )
                        }

                        is PlaylistEntity -> {
                            PlaylistFullWidthItems(
                                data = item,
                                onClickListener = {
                                    navController.navigate(
                                        PlaylistDestination(
                                            item.id,
                                        ),
                                    )
                                },
                                modifier = Modifier.animateItem(),
                            )
                        }

                        is ArtistEntity -> {
                            ArtistFullWidthItems(
                                data = item,
                                onClickListener = {
                                    navController.navigate(
                                        ArtistDestination(
                                            item.channelId,
                                        ),
                                    )
                                },
                                modifier = Modifier.animateItem(),
                            )
                        }
                    }
                }

                // Loading state
                recentlyItems.apply {
                    when {
                        loadState.refresh is LoadState.Loading || loadState.append is LoadState.Loading -> {
                            item {
                                CenterLoadingBox(
                                    modifier =
                                        Modifier
                                            .fillMaxSize()
                                            .padding(16.dp),
                                )
                            }
                        }

                        loadState.refresh is LoadState.Error || loadState.append is LoadState.Error -> {
                            item {
                                val error =
                                    (loadState.refresh as? LoadState.Error)?.error?.message
                                        ?: (loadState.append as? LoadState.Error)?.error?.message
                                        ?: stringResource(Res.string.error)
                                LaunchedEffect(error) {
                                    Logger.w("RecentlySongsScreen", "Recently played failed to load: $error")
                                }
                                ErrorState(onRetry = { recentlyItems.retry() })
                            }
                        }
                    }
                }

                item {
                    EndOfPage()
                }
            }
        }

        DetailHeader(
            title = pageTitle,
            state = headerState,
            visible = { headerVisible },
            isPlaying = showPause,
            onPlay = onPlayPage,
            onBack = { navController.navigateUp() },
            color = Color.Unspecified,
            modifier = Modifier.align(Alignment.TopCenter),
            backdrop = pageBackdrop.takeIf { glassTheme },
            overPhoto = false,
            playEnabled = hasSongs,
        )
    }

    if (showBottomSheet) {
        NowPlayingBottomSheet(
            onDismiss = { showBottomSheet = false },
            navController = navController,
            song = chosenSong,
        )
    }
}