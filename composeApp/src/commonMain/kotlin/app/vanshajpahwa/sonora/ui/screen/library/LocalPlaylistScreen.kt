package app.vanshajpahwa.sonora.ui.screen.library

import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import app.vanshajpahwa.sonora.ui.component.titleMarquee
import androidx.compose.foundation.focusable
import androidx.compose.foundation.MarqueeAnimationMode
import app.vanshajpahwa.sonora.resources.songs
import app.vanshajpahwa.sonora.ui.component.SortCapsule
import app.vanshajpahwa.sonora.resources.duration_minutes
import app.vanshajpahwa.sonora.resources.duration_hours_minutes
import app.vanshajpahwa.sonora.resources.add_songs
import app.vanshajpahwa.sonora.resources.no_songs_yet
import app.vanshajpahwa.sonora.resources.playlist_show_different_songs
import app.vanshajpahwa.sonora.resources.playlist_suggested
import app.vanshajpahwa.sonora.resources.playlist_suggested_from_history
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.sonora.ui.icon.Sync
import androidx.compose.material3.MaterialTheme
import app.vanshajpahwa.sonora.ui.icon.Add
import app.vanshajpahwa.sonora.ui.icon.QueueMusic
import app.vanshajpahwa.sonora.ui.component.DetailCircleButton
import app.vanshajpahwa.sonora.ui.component.PlaylistCollageArtwork
import app.vanshajpahwa.sonora.ui.component.artworkControlScrim
import app.vanshajpahwa.sonora.ui.component.DetailActionRow
import app.vanshajpahwa.sonora.ui.navigation.destination.search.SearchDestination
import androidx.compose.animation.AnimatedVisibility
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import app.vanshajpahwa.sonora.ui.component.ElevatedButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import app.vanshajpahwa.sonora.ui.component.IconButton
import androidx.compose.material3.Text
import app.vanshajpahwa.sonora.ui.component.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.toBitmap
import com.kmpalette.rememberPaletteState
import app.vanshajpahwa.common.LOCAL_PLAYLIST_ID
import app.vanshajpahwa.domain.data.entities.DownloadState
import app.vanshajpahwa.domain.data.entities.LocalPlaylistEntity
import app.vanshajpahwa.domain.data.entities.PairSongLocalPlaylist
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.utils.FilterState
import app.vanshajpahwa.domain.utils.toTrack
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.sonora.Platform
import app.vanshajpahwa.sonora.expect.ui.layerBackdrop
import app.vanshajpahwa.sonora.expect.ui.rememberBackdrop
import app.vanshajpahwa.sonora.expect.ui.toImageBitmap
import app.vanshajpahwa.sonora.extension.angledGradientBackground
import app.vanshajpahwa.sonora.extension.artworkScrimBrush
import app.vanshajpahwa.sonora.extension.displayNameRes
import app.vanshajpahwa.sonora.extension.getColorFromPalette
import app.vanshajpahwa.sonora.extension.getScreenSizeInfo
import app.vanshajpahwa.sonora.extension.toImmersiveBackground
import app.vanshajpahwa.sonora.getPlatform
import app.vanshajpahwa.sonora.ui.component.CenterLoadingBox
import app.vanshajpahwa.sonora.ui.component.rememberSurfaceDarkColors
import app.vanshajpahwa.sonora.ui.component.DraggableItem
import app.vanshajpahwa.sonora.ui.component.EndOfPage
import app.vanshajpahwa.sonora.ui.component.GlassPageBody
import app.vanshajpahwa.sonora.ui.component.LiquidGlassIconButton
import app.vanshajpahwa.sonora.ui.component.fadeOutBottom
import app.vanshajpahwa.sonora.ui.component.glassPanelBackground
import app.vanshajpahwa.sonora.ui.component.rememberGlassTheme
import androidx.compose.ui.graphics.RectangleShape
import app.vanshajpahwa.sonora.ui.component.LoadingDialog
import app.vanshajpahwa.sonora.ui.component.LocalPlaylistBottomSheet
import app.vanshajpahwa.sonora.ui.component.NowPlayingBottomSheet
import app.vanshajpahwa.sonora.ui.component.RippleIconButton
import app.vanshajpahwa.sonora.ui.component.SongFullWidthItems
import app.vanshajpahwa.sonora.ui.component.SortPlaylistBottomSheet
import app.vanshajpahwa.sonora.ui.component.SuggestItems
import app.vanshajpahwa.sonora.ui.component.liquidGlass
import app.vanshajpahwa.sonora.ui.component.painterPlaylistThumbnail
import app.vanshajpahwa.sonora.ui.component.rememberDragDropState
import app.vanshajpahwa.sonora.ui.component.thumbnailShape
import app.vanshajpahwa.sonora.ui.icon.ArrowBackIosNew
import app.vanshajpahwa.sonora.ui.icon.Download
import app.vanshajpahwa.sonora.ui.icon.MoreVert
import app.vanshajpahwa.sonora.ui.icon.Pause
import app.vanshajpahwa.sonora.ui.icon.PauseCircle
import app.vanshajpahwa.sonora.ui.icon.PlayArrow
import app.vanshajpahwa.sonora.ui.icon.PlayCircle
import app.vanshajpahwa.sonora.ui.icon.Shuffle
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.icon.Sort
import app.vanshajpahwa.sonora.ui.icon.TipsAndUpdates
import app.vanshajpahwa.sonora.ui.theme.LocalIsDarkTheme
import app.vanshajpahwa.sonora.ui.theme.seed
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.LocalPlaylistUIEvent
import app.vanshajpahwa.sonora.viewModel.LocalPlaylistViewModel
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import app.vanshajpahwa.sonora.viewModel.UIEvent
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.rememberHazeState
import io.github.alexzhirkevich.compottie.Compottie
import io.github.alexzhirkevich.compottie.LottieCompositionSpec
import io.github.alexzhirkevich.compottie.rememberLottieComposition
import io.github.alexzhirkevich.compottie.rememberLottiePainter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.format
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.char
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.n_song
import app.vanshajpahwa.sonora.resources.cancel
import app.vanshajpahwa.sonora.resources.created_at
import app.vanshajpahwa.sonora.resources.download
import app.vanshajpahwa.sonora.resources.downloaded
import app.vanshajpahwa.sonora.resources.more
import app.vanshajpahwa.sonora.resources.navigate_back
import app.vanshajpahwa.sonora.resources.pause
import app.vanshajpahwa.sonora.resources.play
import app.vanshajpahwa.sonora.resources.shuffle
import app.vanshajpahwa.sonora.resources.downloading
import app.vanshajpahwa.sonora.resources.reload
import app.vanshajpahwa.sonora.resources.sort_by
import app.vanshajpahwa.sonora.resources.suggest
import app.vanshajpahwa.sonora.resources.sync_playlist_warning
import app.vanshajpahwa.sonora.resources.synced_playlist_cannot_change_order
import app.vanshajpahwa.sonora.resources.unsync_playlist_warning
import app.vanshajpahwa.sonora.resources.warning
import app.vanshajpahwa.sonora.resources.yes
import app.vanshajpahwa.sonora.resources.your_playlist

private const val TAG = "LocalPlaylistScreen"

@ExperimentalFoundationApi
@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalCoroutinesApi::class,
    ExperimentalHazeMaterialsApi::class,
)
@Composable
fun LocalPlaylistScreen(
    id: Long,
    sharedViewModel: SharedViewModel = koinInject(),
    viewModel: LocalPlaylistViewModel = koinViewModel(),
    navController: NavController,
) {
    val composition by rememberLottieComposition {
        LottieCompositionSpec.JsonString(
            Res.readBytes("files/downloading_animation.json").decodeToString(),
        )
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val aiPainter = rememberVectorPainter(SonoraIcons.TipsAndUpdates)
    val limit = 1.5f
    val transition = rememberInfiniteTransition(label = "shimmer")
    val progressAnimated by transition.animateFloat(
        initialValue = -limit,
        targetValue = limit,
        animationSpec =
            infiniteRepeatable(
                animation = tween(5000, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse,
            ),
        label = "shimmer",
    )

    val lazyState = rememberLazyListState()
    // The header counts as visible only while the title above its action row is still clear of
    // where the top bar sits. Waiting for the whole header to leave let the title and buttons slide
    // under the clock first.
    val density = LocalDensity.current
    val topBarPx = WindowInsets.statusBars.getTop(density) + with(density) { 112.dp.toPx() }
    var actionsTopPx by remember { mutableFloatStateOf(Float.MAX_VALUE) }
    val firstItemVisible by remember(topBarPx) {
        derivedStateOf { lazyState.firstVisibleItemIndex == 0 && actionsTopPx > topBarPx }
    }
    // The mapped flows are remembered: this page recomposes on every uiState change, and an
    // unremembered flow would be collected afresh each time.
    val downloadState by remember(viewModel) { viewModel.uiState.map { it.downloadState } }.collectAsState(
        initial = DownloadState.STATE_NOT_DOWNLOADED,
    )
    var shouldHideTopBar by rememberSaveable { mutableStateOf(false) }
    var shouldShowSuggestions by rememberSaveable { mutableStateOf(false) }
    var shouldShowSuggestButton by rememberSaveable { mutableStateOf(false) }
    val glassOn = rememberGlassTheme(sharedViewModel)
    // The list and the glow behind it, sampled by the bar pinned over them. The header buttons
    // keep the artwork backdrop: they sit inside this source and may not sample it.
    val pageBackdrop = rememberBackdrop(Color.Black)

    val playingTrack by remember(sharedViewModel) {
        sharedViewModel.nowPlayingState.mapLatest { it?.songEntity }
    }.collectAsState(initial = null)
    val isPlaying by remember(sharedViewModel) {
        sharedViewModel.controllerState.map { it.isPlaying }
    }.collectAsState(initial = false)

    val queueData by sharedViewModel.getQueueDataState().collectAsStateWithLifecycle()
    val playingPlaylistId by remember {
        derivedStateOf {
            queueData?.data?.playlistId
        }
    }

    val suggestedTracks by remember(viewModel) {
        viewModel.uiState.map { it.suggestions?.songs ?: emptyList() }
    }.collectAsState(initial = emptyList())
    val suggestLabel = stringResource(Res.string.suggest)
    val suggestionsLoading by viewModel.loading.collectAsStateWithLifecycle()
    var showSyncAlertDialog by rememberSaveable { mutableStateOf(false) }
    var showUnsyncAlertDialog by rememberSaveable { mutableStateOf(false) }
    var firstTimeGetLocalPlaylist by rememberSaveable {
        mutableStateOf(false)
    }

    var currentItem by remember {
        mutableStateOf<SongEntity?>(null)
    }

    var itemBottomSheetShow by remember {
        mutableStateOf(false)
    }
    var playlistBottomSheetShow by remember {
        mutableStateOf(false)
    }

    var sortBottomSheetShow by remember {
        mutableStateOf(false)
    }

    var changingOrder by remember {
        mutableStateOf(false)
    }

    val trackPagingItems: LazyPagingItems<Pair<SongEntity, PairSongLocalPlaylist>> = viewModel.tracksPagingState.collectAsLazyPagingItems()
    LaunchedEffect(Unit) {
        snapshotFlow {
            trackPagingItems.loadState
        }.collectLatest {
            Logger.d("PlaylistScreen", "loadState: ${trackPagingItems.loadState}")
            viewModel.setLazyTrackPagingItems(trackPagingItems)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            firstTimeGetLocalPlaylist = true
        }
    }

    val onPlaylistItemClick: (videoId: String) -> Unit = { videoId ->
        viewModel.onUIEvent(
            LocalPlaylistUIEvent.ItemClick(
                videoId = videoId,
            ),
        )
    }
    val onItemMoreClick: (videoId: String) -> Unit = { videoId ->
        currentItem = trackPagingItems.itemSnapshotList.findLast { it?.first?.videoId == videoId }?.first
        if (currentItem != null) {
            itemBottomSheetShow = true
        }
    }
    val onPlaylistMoreClick: () -> Unit = {
        playlistBottomSheetShow = true
    }

    LaunchedEffect(key1 = shouldShowSuggestions) {
        if (suggestedTracks.isEmpty() && uiState.syncState != LocalPlaylistEntity.YouTubeSyncState.NotSynced) {
            viewModel.getSuggestions(uiState.id)
        }
    }

    LaunchedEffect(key1 = id) {
        if (id != uiState.id) {
            Logger.w("PlaylistScreen", "new id: $id")
            viewModel.setOffset(0)
            viewModel.removeListSuggestion()
            viewModel.updatePlaylistState(id, true)
            delay(100)
            firstTimeGetLocalPlaylist = true
        }
    }
    LaunchedEffect(key1 = uiState) {
        shouldShowSuggestButton =
            !uiState.ytPlaylistId.isNullOrEmpty() &&
            uiState.syncState == LocalPlaylistEntity.YouTubeSyncState.Synced
    }
    LaunchedEffect(key1 = firstItemVisible) {
        shouldHideTopBar = !firstItemVisible
    }
    val paletteState = rememberPaletteState()
    val hazeState = rememberHazeState(blurEnabled = true)
    var bitmap by remember {
        mutableStateOf<ImageBitmap?>(null)
    }
    // Track which thumbnail we've already extracted a palette from.
    // Prevents palette flash when LazyColumn recycles the header item on scroll —
    // AsyncImage re-mount fires onSuccess again, but we skip the regenerate.
    var paletteGeneratedFor by remember {
        mutableStateOf<String?>(null)
    }
    val currentThumbnail = uiState.thumbnail ?: uiState.coverThumbnails.firstOrNull()

    LaunchedEffect(bitmap) {
        val bm = bitmap
        if (bm != null && paletteGeneratedFor != currentThumbnail) {
            paletteState.generate(bm)
            paletteGeneratedFor = currentThumbnail
        }
    }

    LaunchedEffect(Unit) {
        snapshotFlow { paletteState.palette }
            .distinctUntilChanged()
            .collectLatest {
                viewModel.setBrush(listOf(it.getColorFromPalette(), Color.Black))
            }
    }

    // Apple Music-inspired immersive treatment: gated to mobile portrait so tablets,
    // landscape orientation, and Desktop keep the existing layout.
    val screenInfo = getScreenSizeInfo()
    val isMobilePortrait = getPlatform() == Platform.Android && screenInfo.wDP < screenInfo.hDP
    // Same as the album page: a tone from the artwork's palette, or black when there is none.
    val mutedPaletteBg = paletteState.palette.toImmersiveBackground()
    // uiState.id matches once this playlist has loaded, so a fresh page does not flash empty.
    val isEmptyPlaylist = uiState.id == id && uiState.trackCount == 0
    // Songs to start an empty playlist with. Once shown the section stays for the visit, so adding
    // the first song does not take the rest of them away.
    var showStarterSuggestions by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(isEmptyPlaylist) {
        if (isEmptyPlaylist) {
            showStarterSuggestions = true
            viewModel.getStarterSuggestions()
        }
    }

    // Loading dialog
    val showLoadingDialog by viewModel.showLoadingDialog.collectAsStateWithLifecycle()
    if (showLoadingDialog.first) {
        LoadingDialog(
            true,
            showLoadingDialog.second,
        )
    }
    val coroutineScope = rememberCoroutineScope()
    val dragDropState =
        rememberDragDropState(lazyState) { from, to ->
            coroutineScope.launch {
                Logger.d(TAG, "onMove from $from to $to")
                viewModel.changeLocalPlaylistItemPosition(from - 1, to - 1)
                trackPagingItems.refresh()
            }
        }
    var overscrollJob by remember { mutableStateOf<Job?>(null) }
    // With glass on the glow is the page background, so the list paints none of its own.
    GlassPageBody(glassOn, pageBackdrop, Modifier.fillMaxSize()) {
        LazyColumn(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(
                        when {
                            glassOn -> Color.Transparent
                            isMobilePortrait -> mutedPaletteBg
                            else -> Color.Black
                        },
                    )
                    .hazeSource(hazeState)
                    .pointerInput(changingOrder) {
                        if (!changingOrder) return@pointerInput
                        val onDrag: (change: androidx.compose.ui.input.pointer.PointerInputChange, offset: Offset) -> Unit =
                            { change, offset ->
                                Logger.d(TAG, "onDrag $offset")
                                change.consume()
                                dragDropState.onDrag(offset = offset)

                                if (overscrollJob?.isActive != true) {
                                    dragDropState
                                        .checkForOverScroll()
                                        .takeIf { it != 0f }
                                        ?.let {
                                            overscrollJob =
                                                coroutineScope.launch {
                                                    dragDropState.state.animateScrollBy(
                                                        it * 1.3f,
                                                        tween(easing = FastOutLinearInEasing),
                                                    )
                                                }
                                        }
                                        ?: run { overscrollJob?.cancel() }
                                }
                            }
                        val onDragStart: (Offset) -> Unit = { offset ->
                            Logger.d(TAG, "onDragStart $offset")
                            dragDropState.onDragStart(offset)
                        }
                        val onDragEnd: () -> Unit = {
                            Logger.d(TAG, "onDragEnd")
                            dragDropState.onDragInterrupted(true)
                            overscrollJob?.cancel()
                        }
                        val onDragCancel: () -> Unit = {
                            Logger.d(TAG, "onDragCancel")
                            dragDropState.onDragInterrupted()
                            overscrollJob?.cancel()
                        }
                        if (getPlatform() == Platform.Desktop) {
                            // Desktop: normal drag (click-and-drag), no long press needed
                            detectDragGestures(
                                onDrag = onDrag,
                                onDragStart = onDragStart,
                                onDragEnd = onDragEnd,
                                onDragCancel = onDragCancel,
                            )
                        } else {
                            // Android: long press then drag (touch-friendly)
                            detectDragGesturesAfterLongPress(
                                onDrag = onDrag,
                                onDragStart = onDragStart,
                                onDragEnd = onDragEnd,
                                onDragCancel = onDragCancel,
                            )
                        }
                    },
            state = lazyState,
        ) {
            item(contentType = "header") {
                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight()
                            .background(Color.Transparent),
                ) {
                    if (!isMobilePortrait) {
                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth(),
                        ) {
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(260.dp)
                                        .clip(
                                            SonoraShapes.Container,
                                        ).angledGradientBackground(uiState.colors, 25f),
                            )
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .align(Alignment.BottomCenter)
                                        .background(artworkScrimBrush(Color.Black)),
                            )
                        }
                    }
                    Column(
                        Modifier
                            .background(Color.Transparent),
                    ) {
                        if (!isMobilePortrait) {
                            Row(
                                modifier =
                                    Modifier
                                        .wrapContentWidth()
                                        .padding(16.dp)
                                        .windowInsetsPadding(WindowInsets.statusBars),
                            ) {
                                RippleIconButton(
                                    imageVector = SonoraIcons.ArrowBackIosNew,
                                    modifier = Modifier.artworkControlScrim(),
                                ) {
                                    navController.navigateUp()
                                }
                            }
                        }
                        Column(
                            horizontalAlignment = Alignment.Start,
                        ) {
                            if (isMobilePortrait) {
                                // Apple Music-style: edge-to-edge artwork + liquid glass buttons.
                                // Glass buttons MUST be siblings of the backdrop source (not children)
                                // to avoid render feedback loop / RuntimeShader crash.
                                val artworkBackdrop = rememberBackdrop(Color.Black)
                                Box(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .then(
                                                if (isEmptyPlaylist) {
                                                    Modifier.wrapContentHeight()
                                                } else {
                                                    Modifier.height((screenInfo.hDP / 2).dp)
                                                },
                                            ),
                                ) {
                                    if (isEmptyPlaylist) {
                                        EmptyPlaylistHeader(
                                            title = uiState.title,
                                            onAddSongs = {
                                                navController.navigate(SearchDestination) {
                                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                                    launchSingleTop = true
                                                    restoreState = true
                                                }
                                            },
                                        )
                                    } else {
                                    // Inner Box — backdrop SOURCE (artwork + overlays only, NO glass)
                                    Box(modifier = Modifier.fillMaxSize().layerBackdrop(artworkBackdrop)) {
                                        PlaylistCollageArtwork(
                                            customCover = uiState.thumbnail,
                                            covers = uiState.coverThumbnails,
                                            onArtworkLoaded = { bitmap = it },
                                            // With glass on the artwork fades into the glow itself,
                                            // in place of the scrim below.
                                            modifier =
                                                Modifier
                                                    .fillMaxSize()
                                                    .then(if (glassOn) Modifier.fadeOutBottom(0.3f) else Modifier),
                                        )
                                        // Scrim spans 70% of the artwork (not a fixed 200dp): the shorter the
                                        // ramp, the steeper the alpha, and a steep ramp is what makes the fade
                                        // read as an edge. See artworkScrimBrush for the curve itself.
                                        Box(
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .height((screenInfo.hDP * 0.35f).dp)
                                                    .align(Alignment.BottomCenter)
                                                    .then(if (glassOn) Modifier else Modifier.background(artworkScrimBrush(mutedPaletteBg))),
                                        )
                                        Column(
                                            modifier =
                                                Modifier
                                                    .align(Alignment.BottomCenter)
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp)
                                                    .padding(bottom = 16.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                        ) {
                                            Text(
                                                text = uiState.title,
                                                style = typo().titleLarge,
                                                color = Color.White,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center,
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = playlistSummary(uiState.trackCount, uiState.totalSeconds),
                                                style = typo().bodyMedium,
                                                color = Color(0xC4FFFFFF),
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                    }
                                    }
                                    // Back button + right pill (More only) overlays — liquid glass, siblings of source
                                    Row(
                                        modifier =
                                            Modifier
                                                .align(Alignment.TopCenter)
                                                .fillMaxWidth()
                                                // A scrim under the clock and the buttons keeps both legible on bright
                                                // artwork, glass or not.
                                                .background(
                                                    Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.45f), Color.Transparent)),
                                                ).padding(horizontal = 12.dp, vertical = 4.dp)
                                                .windowInsetsPadding(WindowInsets.statusBars),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        if (glassOn && !isEmptyPlaylist) {
                                            LiquidGlassIconButton(
                                                backdrop = artworkBackdrop,
                                                imageVector = SonoraIcons.ArrowBackIosNew,
                                                modifier =
                                                    Modifier
                                                        .size(48.dp),
                                            ) {
                                                navController.navigateUp()
                                            }
                                        } else {
                                            IconButton(
                                                onClick = { navController.navigateUp() },
                                                modifier = Modifier.size(48.dp).artworkControlScrim(),
                                            ) {
                                                Icon(
                                                    imageVector = SonoraIcons.ArrowBackIosNew,
                                                    contentDescription = stringResource(Res.string.navigate_back),
                                                    tint = Color.White,
                                                    modifier = Modifier.size(20.dp),
                                                )
                                            }
                                        }
                                        Spacer(Modifier.weight(1f))
                                        Row(
                                            modifier =
                                                Modifier
                                                    .height(48.dp)
                                                    .then(
                                                        if (glassOn && !isEmptyPlaylist) {
                                                            Modifier.liquidGlass(artworkBackdrop, SonoraShapes.Capsule)
                                                        } else {
                                                            Modifier.artworkControlScrim(SonoraShapes.Capsule)
                                                        },
                                                    ),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            // AI Suggest — only when synced with YouTube
                                            if (shouldShowSuggestButton) {
                                                IconButton(
                                                    onClick = {
                                                        shouldShowSuggestions = !shouldShowSuggestions
                                                    },
                                                    modifier = Modifier.semantics { contentDescription = suggestLabel },
                                                ) {
                                                    Box(
                                                        modifier =
                                                            Modifier
                                                                .size(24.dp)
                                                                .graphicsLayer {
                                                                    compositingStrategy = CompositingStrategy.Offscreen
                                                                }.drawWithContent {
                                                                    val width = size.width
                                                                    val height = size.height
                                                                    val offsetDraw = width * progressAnimated
                                                                    val brush =
                                                                        Brush.linearGradient(
                                                                            colors =
                                                                                listOf(
                                                                                    seed,
                                                                                    Color(0xFFD96570),
                                                                                ),
                                                                            start = Offset(offsetDraw, 0f),
                                                                            end =
                                                                                Offset(
                                                                                    offsetDraw + width,
                                                                                    height,
                                                                                ),
                                                                        )
                                                                    with(aiPainter) {
                                                                        draw(size = Size(width, height))
                                                                    }
                                                                    drawRect(
                                                                        brush = brush,
                                                                        blendMode = BlendMode.SrcIn,
                                                                    )
                                                                },
                                                    )
                                                }
                                            }
                                            IconButton(
                                                onClick = onPlaylistMoreClick,
                                            ) {
                                                Icon(
                                                    imageVector = SonoraIcons.MoreVert,
                                                    contentDescription = stringResource(Res.string.more),
                                                    tint = Color.White,
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                AsyncImage(
                                    model =
                                        ImageRequest
                                            .Builder(LocalPlatformContext.current)
                                            .data(uiState.thumbnail)
                                            .diskCachePolicy(CachePolicy.ENABLED)
                                            .diskCacheKey(uiState.thumbnail)
                                            .crossfade(550)
                                            .build(),
                                    placeholder = painterPlaylistThumbnail(uiState.title, style = typo().labelMedium, 250.dp to 250.dp),
                                    error = painterPlaylistThumbnail(uiState.title, style = typo().labelMedium, 250.dp to 250.dp),
                                    fallback = painterPlaylistThumbnail(uiState.title, style = typo().labelMedium, 250.dp to 250.dp),
                                    contentDescription = null,
                                    contentScale = ContentScale.FillHeight,
                                    onSuccess = {
                                        bitmap = it.result.image.toImageBitmap()
                                    },
                                    modifier =
                                        Modifier
                                            .height(250.dp)
                                            .wrapContentWidth()
                                            .align(Alignment.CenterHorizontally)
                                            .clip(
                                                SonoraShapes.Container,
                                            ),
                                )
                            }
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .wrapContentHeight(),
                            ) {
                                Column(Modifier.padding(horizontal = if (isMobilePortrait) 16.dp else 32.dp)) {
                                    if (!isMobilePortrait) {
                                        Spacer(modifier = Modifier.size(25.dp))
                                        Text(
                                            text = uiState.title,
                                            style = typo().titleMedium,
                                            color = Color.White,
                                        )
                                        Column(
                                            modifier = Modifier.padding(vertical = 8.dp),
                                        ) {
                                            Text(
                                                text = stringResource(Res.string.your_playlist),
                                                style = typo().titleSmall,
                                                color = Color.White,
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text(
                                                text =
                                                    stringResource(
                                                        Res.string.created_at,
                                                        uiState.inLibrary?.format(
                                                            LocalDateTime.Format {
                                                                hour()
                                                                char(':')
                                                                minute()
                                                                chars(" - ")
                                                                day()
                                                                char(' ')
                                                                monthName(
                                                                    MonthNames.ENGLISH_FULL,
                                                                )
                                                                char(' ')
                                                                year()
                                                            },
                                                        ) ?: "",
                                                    ),
                                                style = typo().bodyMedium,
                                                color = Color(0xC4FFFFFF),
                                            )
                                        }
                                    }
                                    if (isMobilePortrait) {
                                        if (!isEmptyPlaylist) {
                                        // The album page's action row, so the detail pages share one control.
                                        val isThisPlaying =
                                            isPlaying && playingPlaylistId == LOCAL_PLAYLIST_ID + uiState.id
                                        DetailActionRow(
                                            modifier = Modifier.onGloballyPositioned { actionsTopPx = it.boundsInWindow().top },
                                            isPlaying = isThisPlaying,
                                            playLabel = stringResource(if (isThisPlaying) Res.string.pause else Res.string.play),
                                            onPlayPause = {
                                                if (isThisPlaying) {
                                                    sharedViewModel.onUIEvent(UIEvent.PlayPause)
                                                } else {
                                                    viewModel.onUIEvent(LocalPlaylistUIEvent.PlayClick)
                                                }
                                            },
                                            leading = {
                                                DetailCircleButton(
                                                    icon = SonoraIcons.Shuffle,
                                                    contentDescription = stringResource(Res.string.shuffle),
                                                    onClick = { viewModel.onUIEvent(LocalPlaylistUIEvent.ShuffleClick) },
                                                )
                                            },
                                            trailing = {
                                            Box(
                                                modifier =
                                                    Modifier
                                                        .size(48.dp)
                                                        .clip(CircleShape)
                                                        .background(Color.White.copy(alpha = 0.12f)),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Crossfade(targetState = downloadState) { state ->
                                                    when (state) {
                                                        DownloadState.STATE_DOWNLOADED -> {
                                                            Box(
                                                                modifier =
                                                                    Modifier
                                                                        .fillMaxSize()
                                                                        .clickable {
                                                                            viewModel.makeToast(
                                                                                runBlocking { getString(Res.string.downloaded) },
                                                                            )
                                                                        },
                                                                contentAlignment = Alignment.Center,
                                                            ) {
                                                                Icon(
                                                                    imageVector = SonoraIcons.Download,
                                                                    tint = MaterialTheme.colorScheme.primary,
                                                                    contentDescription = stringResource(Res.string.downloaded),
                                                                    modifier = Modifier.size(22.dp),
                                                                )
                                                            }
                                                        }

                                                        DownloadState.STATE_DOWNLOADING -> {
                                                            Box(
                                                                modifier =
                                                                    Modifier
                                                                        .fillMaxSize()
                                                                        .clickable {
                                                                            viewModel.makeToast(
                                                                                runBlocking { getString(Res.string.downloading) },
                                                                            )
                                                                        },
                                                                contentAlignment = Alignment.Center,
                                                            ) {
                                                                Image(
                                                                    painter =
                                                                        rememberLottiePainter(
                                                                            composition = composition,
                                                                            iterations = Compottie.IterateForever,
                                                                        ),
                                                                    contentDescription = stringResource(Res.string.downloading),
                                                                    modifier = Modifier.size(28.dp),
                                                                )
                                                            }
                                                        }

                                                        else -> {
                                                            Box(
                                                                modifier =
                                                                    Modifier
                                                                        .fillMaxSize()
                                                                        .clickable {
                                                                            Logger.w("PlaylistScreen", "downloadState: $downloadState")
                                                                            viewModel.downloadFullPlaylist()
                                                                        },
                                                                contentAlignment = Alignment.Center,
                                                            ) {
                                                                Icon(
                                                                    imageVector = SonoraIcons.Download,
                                                                    tint = Color.White,
                                                                    contentDescription = stringResource(Res.string.download),
                                                                    modifier = Modifier.size(22.dp),
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            },
                                        )
                                        }
                                    } else {
                                        Row(
                                            modifier =
                                                Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Crossfade(isPlaying && playingPlaylistId == LOCAL_PLAYLIST_ID + uiState.id) { isThisPlaying ->
                                                if (isThisPlaying) {
                                                    RippleIconButton(
                                                        imageVector = SonoraIcons.PauseCircle,
                                                        fillMaxSize = true,
                                                        tint = seed,
                                                        modifier = Modifier.size(48.dp),
                                                    ) {
                                                        sharedViewModel.onUIEvent(UIEvent.PlayPause)
                                                    }
                                                } else {
                                                    RippleIconButton(
                                                        imageVector = SonoraIcons.PlayCircle,
                                                        fillMaxSize = true,
                                                        tint = seed,
                                                        modifier = Modifier.size(48.dp),
                                                    ) {
                                                        viewModel.onUIEvent(LocalPlaylistUIEvent.PlayClick)
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.size(5.dp))
                                            Crossfade(targetState = downloadState) {
                                                when (it) {
                                                    DownloadState.STATE_DOWNLOADED -> {
                                                        Box(
                                                            modifier =
                                                                Modifier
                                                                    .size(36.dp)
                                                                    .clip(
                                                                        CircleShape,
                                                                    ).clickable {
                                                                        viewModel.makeToast(runBlocking { getString(Res.string.downloaded) })
                                                                    },
                                                        ) {
                                                            Icon(
                                                                imageVector = SonoraIcons.Download,
                                                                tint = MaterialTheme.colorScheme.primary,
                                                                contentDescription = stringResource(Res.string.downloaded),
                                                                modifier =
                                                                    Modifier
                                                                        .size(36.dp)
                                                                        .padding(2.dp),
                                                            )
                                                        }
                                                    }

                                                    DownloadState.STATE_DOWNLOADING -> {
                                                        Box(
                                                            modifier =
                                                                Modifier
                                                                    .size(36.dp)
                                                                    .clip(
                                                                        CircleShape,
                                                                    ).clickable {
                                                                        viewModel.makeToast(runBlocking { getString(Res.string.downloading) })
                                                                    },
                                                        ) {
                                                            Image(
                                                                painter =
                                                                    rememberLottiePainter(
                                                                        composition = composition,
                                                                        iterations = Compottie.IterateForever,
                                                                    ),
                                                                contentDescription = stringResource(Res.string.downloading),
                                                                modifier = Modifier.fillMaxSize(),
                                                            )
                                                        }
                                                    }

                                                    else -> {
                                                        RippleIconButton(
                                                            fillMaxSize = true,
                                                            imageVector = SonoraIcons.Download,
                                                            contentDescription = stringResource(Res.string.download),
                                                            modifier = Modifier.size(36.dp),
                                                        ) {
                                                            Logger.w("PlaylistScreen", "downloadState: $downloadState")
                                                            viewModel.downloadFullPlaylist()
                                                        }
                                                    }
                                                }
                                            }
                                            Spacer(Modifier.weight(1f))
                                            Spacer(Modifier.size(5.dp))
                                            AnimatedVisibility(visible = shouldShowSuggestButton) {
                                                Box(
                                                    modifier =
                                                        Modifier
                                                            .size(36.dp)
                                                            .clip(CircleShape)
                                                            .clickable {
                                                                shouldShowSuggestions = !shouldShowSuggestions
                                                            }.semantics { contentDescription = suggestLabel }
                                                            .graphicsLayer {
                                                                compositingStrategy =
                                                                    CompositingStrategy.Offscreen
                                                            }.drawWithContent {
                                                                val width = size.width
                                                                val height = size.height
                                                                val offsetDraw = width * progressAnimated
                                                                val gradientColors =
                                                                    listOf(
                                                                        seed,
                                                                        Color(0xFFD96570),
                                                                    )
                                                                val brush =
                                                                    Brush.linearGradient(
                                                                        colors = gradientColors,
                                                                        start = Offset(offsetDraw, 0f),
                                                                        end =
                                                                            Offset(
                                                                                offsetDraw + width,
                                                                                height,
                                                                            ),
                                                                    )
                                                                // Destination
                                                                with(aiPainter) {
                                                                    translate(
                                                                        left = (size.width - width / 1.5f) / 2,
                                                                        top = (size.height - width / 1.5f) / 2,
                                                                    ) {
                                                                        draw(
                                                                            size = Size(width / 1.5f, width / 1.5f),
                                                                        )
                                                                    }
                                                                }
                                                                // Source
                                                                drawRect(
                                                                    brush = brush,
                                                                    blendMode = BlendMode.SrcIn,
                                                                )
                                                            },
                                                )
                                            }
                                            RippleIconButton(
                                                modifier =
                                                    Modifier.size(36.dp),
                                                imageVector = SonoraIcons.Shuffle,
                                                fillMaxSize = true,
                                            ) {
                                                viewModel.onUIEvent(LocalPlaylistUIEvent.ShuffleClick)
                                            }
                                            Spacer(Modifier.size(5.dp))
                                            RippleIconButton(
                                                modifier =
                                                    Modifier.size(36.dp),
                                                imageVector = SonoraIcons.MoreVert,
                                                fillMaxSize = true,
                                            ) {
                                                onPlaylistMoreClick()
                                            }
                                        }
                                    }
                                    if (!isMobilePortrait) Text(
                                        text = playlistSummary(uiState.trackCount, uiState.totalSeconds),
                                        color = Color.White,
                                        style = typo().bodyMedium,
                                        modifier = Modifier.padding(vertical = 8.dp),
                                    )
                                    AnimatedVisibility(visible = shouldShowSuggestions) {
                                        Column(
                                            modifier = Modifier.animateContentSize(),
                                        ) {
                                            Spacer(modifier = Modifier.size(8.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(
                                                    text =
                                                        stringResource(
                                                            Res.string.suggest,
                                                        ),
                                                    color = Color.White,
                                                    modifier =
                                                        Modifier
                                                            .padding(vertical = 8.dp)
                                                            .weight(1f),
                                                )
                                                TextButton(
                                                    onClick = { viewModel.reloadSuggestion() },
                                                    modifier =
                                                        Modifier
                                                            .padding(horizontal = 8.dp),
                                                ) {
                                                    Text(
                                                        text = stringResource(Res.string.reload),
                                                        color = Color.White,
                                                        modifier =
                                                            Modifier.align(
                                                                Alignment.CenterVertically,
                                                            ),
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.size(8.dp))
                                            Crossfade(targetState = suggestionsLoading) {
                                                if (it) {
                                                    CenterLoadingBox(
                                                        modifier =
                                                            Modifier
                                                                .fillMaxWidth()
                                                                .height(200.dp)
                                                                .align(Alignment.CenterHorizontally),
                                                    )
                                                } else {
                                                    Column {
                                                        suggestedTracks.forEachIndexed { index, track ->
                                                            SuggestItems(
                                                                forceDark = true,
                                                                track = track,
                                                                isPlaying = playingTrack?.videoId == track.videoId,
                                                                onAddClickListener = {
                                                                    viewModel.addSuggestTrackToListTrack(
                                                                        track,
                                                                    )
                                                                },
                                                                onClickListener = {
                                                                    viewModel.onUIEvent(LocalPlaylistUIEvent.SuggestionsItemClick(track.videoId))
                                                                },
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            Spacer(modifier = Modifier.size(12.dp))
                                            HorizontalDivider(
                                                color = Color.Gray,
                                                thickness = 0.5.dp,
                                            )
                                            Spacer(modifier = Modifier.size(8.dp))
                                        }
                                    }
                                    if (showStarterSuggestions && !shouldShowSuggestions && suggestedTracks.isNotEmpty()) {
                                        StarterSuggestions(
                                            tracks = suggestedTracks,
                                            fromHistory = uiState.suggestions?.reloadParams?.isEmpty() == true,
                                            canShowDifferent = uiState.suggestions?.canShowDifferent == true,
                                            playingVideoId = playingTrack?.videoId,
                                            onAdd = { viewModel.addSuggestTrackToListTrack(it) },
                                            onPlay = {
                                                viewModel.onUIEvent(LocalPlaylistUIEvent.SuggestionsItemClick(it.videoId))
                                            },
                                            onShowDifferent = { viewModel.showDifferentSuggestions() },
                                        )
                                    }
                                    if (isMobilePortrait) {
                                        if (!isEmptyPlaylist) {
                                            PlaylistSongsHeader(
                                                filterState = uiState.filterState,
                                                showSort = uiState.trackCount >= 2,
                                                changingOrder = changingOrder,
                                                onChangeOrder = { changingOrder = !changingOrder },
                                                onSortChange = { viewModel.onUIEvent(LocalPlaylistUIEvent.ChangeFilter(it)) },
                                            )
                                        }
                                    } else Column {
                                        Row(horizontalArrangement = Arrangement.SpaceBetween) {
                                            if (isMobilePortrait) {
                                                // Match the Apple Music action buttons: flat white@12% pill, white content.
                                                Row(
                                                    modifier =
                                                        Modifier
                                                            .clip(CircleShape)
                                                            .background(Color.White.copy(alpha = 0.12f))
                                                            .clickable {
                                                                sortBottomSheetShow = true
                                                            }.padding(vertical = 8.dp, horizontal = 14.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Icon(
                                                        imageVector = SonoraIcons.Sort,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(20.dp),
                                                    )
                                                    Spacer(modifier = Modifier.size(6.dp))
                                                    Text(
                                                        text =
                                                            stringResource(Res.string.sort_by) + ": " +
                                                                stringResource(
                                                                    uiState.filterState.displayNameRes(),
                                                                ),
                                                        style = typo().bodySmall,
                                                        color = Color.White,
                                                    )
                                                }
                                            } else {
                                                ElevatedButton(
                                                    contentPadding = PaddingValues(vertical = 4.dp, horizontal = 8.dp),
                                                    modifier =
                                                        Modifier
                                                            .defaultMinSize(minWidth = 1.dp, minHeight = 1.dp),
                                                    onClick = {
                                                        sortBottomSheetShow = true
                                                    },
                                                ) {
                                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                                        Icon(
                                                            imageVector = SonoraIcons.Sort,
                                                            contentDescription = null,
                                                            tint = Color.White,
                                                            modifier = Modifier.size(24.dp),
                                                        )
                                                        Spacer(modifier = Modifier.size(4.dp))
                                                        Text(
                                                            text =
                                                                stringResource(Res.string.sort_by) + ": " +
                                                                    stringResource(
                                                                        uiState.filterState.displayNameRes(),
                                                                    ),
                                                            style = typo().bodySmall,
                                                            color = Color.Gray,
                                                        )
                                                    }
                                                }
                                            }
                                            Spacer(Modifier.weight(1f))
                                            AnimatedVisibility(
                                                visible =
                                                    uiState.filterState == FilterState.CustomOrder,
                                                enter = fadeIn(),
                                                exit = fadeOut(),
                                            ) {
                                                TextButton(
                                                    onClick = {
                                                        changingOrder = !changingOrder
                                                    },
                                                ) {
                                                    Text(
                                                        text =
                                                            if (changingOrder) {
                                                                "Done"
                                                            } else {
                                                                "Change order"
                                                            },
                                                        style = typo().bodySmall,
                                                        color = if (isMobilePortrait) Color.White else Color.Gray,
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
            }
            items(count = trackPagingItems.itemCount, key = { index ->
                // peek, not get: the list asks for keys well beyond the rows on screen, and get
                // would tell paging each of those rows had been reached.
                val item = trackPagingItems.peek(index)
                (item?.first?.videoId ?: "") + "item_$index" + item?.second?.inPlaylist + item?.second?.position
            }, contentType = { "song" }) { index ->
                val item = trackPagingItems[index]?.first
                if (item != null) {
                    // Through toTrack, so a song gets the shape here that it gets in the queue.
                    val rowShape = remember(item.thumbnails) { item.toTrack().thumbnailShape() }
                    val content = @Composable { mod: Modifier ->
                        if (playingTrack?.videoId == item.videoId && isPlaying) {
                            SongFullWidthItems(
                                forceDark = true,
                                isPlaying = true,
                                showDuration = true,
                                shouldShowDragHandle = changingOrder,
                                longPressOpensMenu = !changingOrder,
                                songEntity = item,
                                thumbnailSlot = rowShape,
                                onMoreClickListener = { onItemMoreClick(it) },
                                onClickListener = {
                                    Logger.w("PlaylistScreen", "index: $index")
                                    onPlaylistItemClick(it)
                                },
                                onAddToQueue = {
                                    sharedViewModel.addListToQueue(
                                        arrayListOf(item.toTrack()),
                                    )
                                },
                                modifier = mod,
                            )
                        } else {
                            SongFullWidthItems(
                                forceDark = true,
                                isPlaying = false,
                                showDuration = true,
                                shouldShowDragHandle = changingOrder,
                                longPressOpensMenu = !changingOrder,
                                songEntity = item,
                                thumbnailSlot = rowShape,
                                onMoreClickListener = { onItemMoreClick(it) },
                                onClickListener = {
                                    Logger.w("PlaylistScreen", "index: $index")
                                    onPlaylistItemClick(it)
                                },
                                onAddToQueue = {
                                    sharedViewModel.addListToQueue(
                                        arrayListOf(item.toTrack()),
                                    )
                                },
                                modifier = mod,
                            )
                        }
                    }
                    if (changingOrder) {
                        DraggableItem(
                            dragDropState,
                            index + 1,
                            Modifier.animateItem(),
                        ) {
                            content(Modifier)
                        }
                    } else {
                        Column(modifier = Modifier.animateItem()) {
                            content(Modifier)
                            if (isMobilePortrait && index < trackPagingItems.itemCount - 1) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(start = 72.dp, end = 16.dp),
                                    thickness = 0.5.dp,
                                    color = Color.White.copy(alpha = 0.12f),
                                )
                            }
                        }
                    }
                }
            }
            trackPagingItems.apply {
                item {
                    AnimatedVisibility(loadState.refresh is LoadState.Loading || loadState.append is LoadState.Loading) {
                        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                            Spacer(modifier = Modifier.height(15.dp))
                            CenterLoadingBox(modifier = Modifier.size(80.dp))
                            Spacer(modifier = Modifier.height(15.dp))
                        }
                    }
                }
            }
            item {
                EndOfPage()
            }
        }
    }
    if (itemBottomSheetShow && currentItem != null) {
        val track = currentItem ?: return
        NowPlayingBottomSheet(
            onDelete = { viewModel.deleteItem(uiState.id, track) },
            onDismiss = {
                itemBottomSheetShow = false
                currentItem = null
            },
            navController = navController,
            song = track,
        )
    }
    if (playlistBottomSheetShow) {
        Logger.w("PlaylistScreen", "PlaylistBottomSheet")
        LocalPlaylistBottomSheet(
            isBottomSheetVisible = playlistBottomSheetShow,
            onDismiss = { playlistBottomSheetShow = false },
            title = uiState.title,
            ytPlaylistId = uiState.ytPlaylistId,
            onEditTitle =
                { newTitle ->
                    viewModel.updatePlaylistTitle(newTitle, uiState.id)
                },
            onEditThumbnail =
                { thumbUri ->
                    viewModel.updatePlaylistThumbnail(thumbUri, uiState.id)
                },
            onAddToQueue = {
                viewModel.addAllToQueue()
            },
            onSync = {
                if (uiState.syncState == LocalPlaylistEntity.YouTubeSyncState.Synced) {
                    showUnsyncAlertDialog = true
                } else {
                    showSyncAlertDialog = true
                }
            },
            onUpdatePlaylist = {
                viewModel.updateListTrackSynced(uiState.id)
            },
            onDelete = {
                viewModel.deletePlaylist(uiState.id)
                navController.navigateUp()
            },
        )
    }
    if (showSyncAlertDialog) {
        AlertDialog(
            containerColor = rememberSurfaceDarkColors().container,
            titleContentColor = rememberSurfaceDarkColors().content,
            textContentColor = rememberSurfaceDarkColors().content,
            title = { Text(text = stringResource(Res.string.warning)) },
            text = { Text(text = stringResource(Res.string.sync_playlist_warning)) },
            onDismissRequest = { showSyncAlertDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.syncPlaylistWithYouTubePlaylist(uiState.id)
                    showSyncAlertDialog = false
                }) {
                    Text(text = stringResource(Res.string.yes))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showSyncAlertDialog = false
                }) {
                    Text(text = stringResource(Res.string.cancel))
                }
            },
        )
    }
    if (showUnsyncAlertDialog) {
        AlertDialog(
            containerColor = rememberSurfaceDarkColors().container,
            titleContentColor = rememberSurfaceDarkColors().content,
            textContentColor = rememberSurfaceDarkColors().content,
            title = { Text(text = stringResource(Res.string.warning)) },
            text = { Text(text = stringResource(Res.string.unsync_playlist_warning)) },
            onDismissRequest = { showUnsyncAlertDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.unsyncPlaylistWithYouTubePlaylist(uiState.id)
                    showUnsyncAlertDialog = false
                }) {
                    Text(text = stringResource(Res.string.yes))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showUnsyncAlertDialog = false
                }) {
                    Text(text = stringResource(Res.string.cancel))
                }
            },
        )
    }
    if (sortBottomSheetShow) {
        SortPlaylistBottomSheet(
            selectedState = uiState.filterState,
            onDismiss = { sortBottomSheetShow = false },
            onSortChanged = {
                viewModel.onUIEvent(LocalPlaylistUIEvent.ChangeFilter(it))
                sortBottomSheetShow = false
            },
        )
    }
    AnimatedVisibility(
        visible = shouldHideTopBar,
        enter = fadeIn() + slideInVertically(),
        exit = fadeOut() + slideOutVertically(),
    ) {
        TopAppBar(
            windowInsets =
                TopAppBarDefaults.windowInsets.exclude(
                    TopAppBarDefaults.windowInsets.only(WindowInsetsSides.Start),
                ),
            title = {
                Text(
                    text = uiState.title,
                    style = typo().titleMedium,
                    maxLines = 1,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .wrapContentHeight(align = Alignment.CenterVertically)
                            .titleMarquee(
                                iterations = Int.MAX_VALUE,
                                animationMode = MarqueeAnimationMode.Immediately,
                            ).focusable(),
                )
            },
            navigationIcon = {
                Box(Modifier.padding(horizontal = 5.dp)) {
                    RippleIconButton(
                        SonoraIcons.ArrowBackIosNew,
                        Modifier
                            .size(32.dp)
                            .artworkControlScrim(),
                        true,
                    ) {
                        navController.navigateUp()
                    }
                }
            },
            colors =
                TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                ),
            modifier =
                if (glassOn) {
                    Modifier.glassPanelBackground(pageBackdrop, RectangleShape, Color.Black)
                } else if (isMobilePortrait) {
                    Modifier.hazeEffect(hazeState) {
                        blurEnabled = true
                        blurRadius = 24.dp
                        backgroundColor = mutedPaletteBg
                        tints = listOf(HazeTint(mutedPaletteBg.copy(alpha = 0.55f)))
                    }
                } else {
                    Modifier.angledGradientBackground(uiState.colors, 90f)
                },
        )
    }
}
/** Songs offered to start a playlist with, each with its own add button. */
@Composable
private fun StarterSuggestions(
    tracks: List<Track>,
    fromHistory: Boolean,
    canShowDifferent: Boolean,
    playingVideoId: String?,
    onAdd: (Track) -> Unit,
    onPlay: (Track) -> Unit,
    onShowDifferent: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
        Text(
            text = stringResource(Res.string.playlist_suggested),
            style = typo().labelMedium,
            color = Color.White,
        )
        if (fromHistory) {
            Text(
                text = stringResource(Res.string.playlist_suggested_from_history),
                style = typo().bodySmall,
                color = Color(0xC4FFFFFF),
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        tracks.forEach { track ->
            SuggestItems(
                forceDark = true,
                track = track,
                isPlaying = playingVideoId == track.videoId,
                onAddClickListener = { onAdd(track) },
                onClickListener = { onPlay(track) },
            )
        }
        if (canShowDifferent) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Row(
                    modifier =
                        Modifier
                            .clip(SonoraShapes.Capsule)
                            .background(Color.White.copy(alpha = 0.12f))
                            .clickable { onShowDifferent() }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = SonoraIcons.Sync,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(Res.string.playlist_show_different_songs),
                        style = typo().labelLarge,
                        color = Color.White,
                    )
                }
            }
        }
    }
}

/** A short header for a playlist with no songs, pointing at the one useful next step. */
@Composable
private fun EmptyPlaylistHeader(
    title: String,
    onAddSongs: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 56.dp, bottom = 24.dp, start = 16.dp, end = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier =
                Modifier
                    .size(120.dp)
                    .clip(SonoraShapes.Container)
                    .background(Color.White.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = SonoraIcons.QueueMusic,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.size(40.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            text = title,
            style = typo().titleLarge,
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(Res.string.no_songs_yet),
            style = typo().bodyMedium,
            color = Color(0xC4FFFFFF),
        )
        Spacer(Modifier.height(16.dp))
        Box(
            modifier =
                Modifier
                    .height(48.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable { onAddSongs() }
                    .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = SonoraIcons.Add,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = stringResource(Res.string.add_songs),
                    color = Color.Black,
                    style = typo().labelLarge,
                )
            }
        }
    }
}

/** "4 songs, 15 min", or "1 song, 3 min"; the length is left off until it is known. */
@Composable
private fun playlistSummary(
    trackCount: Int,
    totalSeconds: Int,
): String {
    val count = pluralStringResource(Res.plurals.n_song, trackCount, trackCount)
    if (totalSeconds <= 0) return count
    val totalMinutes = (totalSeconds + 30) / 60
    val length =
        if (totalMinutes >= 60) {
            stringResource(Res.string.duration_hours_minutes, totalMinutes / 60, totalMinutes % 60)
        } else {
            stringResource(Res.string.duration_minutes, totalMinutes.coerceAtLeast(1))
        }
    return "$count, $length"
}

/** "Songs" on the left, the sort capsule on the right, both on the page gutter. */
@Composable
private fun PlaylistSongsHeader(
    filterState: FilterState,
    showSort: Boolean,
    changingOrder: Boolean,
    onChangeOrder: () -> Unit,
    onSortChange: (FilterState) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.songs),
            style = typo().titleMedium,
            color = Color.White,
            modifier = Modifier.weight(1f),
        )
        if (showSort) {
            if (filterState == FilterState.CustomOrder) {
                TextButton(onClick = onChangeOrder) {
                    Text(
                        text = if (changingOrder) "Done" else "Change order",
                        style = typo().bodySmall,
                        color = Color.White,
                    )
                }
            }
            SortCapsule(
                selected = filterState,
                options =
                    listOf(
                        FilterState.OlderFirst,
                        FilterState.NewerFirst,
                        FilterState.Title,
                        FilterState.CustomOrder,
                    ).map { it to stringResource(it.displayNameRes()) },
                onSelect = onSortChange,
                contentColor = Color.White,
                containerColor = Color.White.copy(alpha = 0.12f),
            )
        }
    }
}
