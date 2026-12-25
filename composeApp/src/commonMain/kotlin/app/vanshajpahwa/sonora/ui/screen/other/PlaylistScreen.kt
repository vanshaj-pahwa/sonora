package app.vanshajpahwa.sonora.ui.screen.other

import androidx.compose.ui.layout.layout
import app.vanshajpahwa.sonora.resources.start_radio
import app.vanshajpahwa.sonora.ui.component.DetailDownloadButton
import app.vanshajpahwa.sonora.ui.component.QuietIconButton
import app.vanshajpahwa.sonora.ui.component.DetailHeaderState
import app.vanshajpahwa.sonora.ui.component.DetailHeader
import androidx.compose.ui.graphics.Brush
import androidx.compose.animation.AnimatedVisibility
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.toBitmap
import com.kmpalette.rememberPaletteState
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.utils.toSongEntity
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.sonora.ui.component.rememberHolderPainter
import app.vanshajpahwa.sonora.Platform
import app.vanshajpahwa.sonora.expect.ui.layerBackdrop
import app.vanshajpahwa.sonora.expect.ui.rememberBackdrop
import app.vanshajpahwa.sonora.expect.ui.toImageBitmap
import app.vanshajpahwa.sonora.extension.angledGradientBackground
import app.vanshajpahwa.sonora.extension.artworkScrimBrush
import app.vanshajpahwa.sonora.extension.getColorFromPalette
import app.vanshajpahwa.sonora.extension.getScreenSizeInfo
import app.vanshajpahwa.sonora.extension.getStringBlocking
import app.vanshajpahwa.sonora.extension.toImmersiveBackground
import app.vanshajpahwa.sonora.getPlatform
import app.vanshajpahwa.sonora.ui.component.CenterLoadingBox
import app.vanshajpahwa.sonora.ui.component.ArtistChip
import app.vanshajpahwa.sonora.ui.component.DescriptionView
import app.vanshajpahwa.sonora.ui.component.DetailActionRow
import app.vanshajpahwa.sonora.ui.component.DetailPageStateBox
import app.vanshajpahwa.sonora.ui.component.ErrorState
import app.vanshajpahwa.sonora.ui.component.SkeletonDetailPage
import app.vanshajpahwa.sonora.ui.component.artworkControlScrim
import app.vanshajpahwa.sonora.ui.component.EndOfPage
import app.vanshajpahwa.sonora.ui.component.HeartCheckBox
import app.vanshajpahwa.sonora.ui.component.GlassPageBody
import app.vanshajpahwa.sonora.ui.component.fadeOutBottom
import app.vanshajpahwa.sonora.ui.component.glassPanelBackground
import app.vanshajpahwa.sonora.ui.component.rememberGlassTheme
import androidx.compose.ui.graphics.RectangleShape
import app.vanshajpahwa.sonora.ui.component.LoadingDialog
import app.vanshajpahwa.sonora.ui.component.NowPlayingBottomSheet
import app.vanshajpahwa.sonora.ui.component.PlaylistBottomSheet
import app.vanshajpahwa.sonora.ui.component.RippleIconButton
import app.vanshajpahwa.sonora.ui.component.SongFullWidthItems
import app.vanshajpahwa.sonora.ui.component.rememberSelectionState
import app.vanshajpahwa.sonora.ui.component.thumbnailShape
import app.vanshajpahwa.sonora.ui.component.liquidGlass
import app.vanshajpahwa.sonora.ui.icon.ArrowBackIosNew
import app.vanshajpahwa.sonora.ui.icon.Close
import app.vanshajpahwa.sonora.ui.icon.Favorite
import app.vanshajpahwa.sonora.ui.icon.Check
import app.vanshajpahwa.sonora.ui.icon.Download
import app.vanshajpahwa.sonora.ui.icon.DownloadForOffline
import app.vanshajpahwa.sonora.ui.icon.MoreVert
import app.vanshajpahwa.sonora.ui.icon.Search
import app.vanshajpahwa.sonora.ui.icon.Sensors
import app.vanshajpahwa.sonora.ui.icon.Shuffle
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.navigation.destination.list.ArtistDestination
import app.vanshajpahwa.sonora.ui.theme.LocalIsDarkTheme
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.ListState
import app.vanshajpahwa.sonora.viewModel.PlaylistUIEvent
import app.vanshajpahwa.sonora.viewModel.PlaylistUIState
import app.vanshajpahwa.sonora.viewModel.PlaylistViewModel
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import app.vanshajpahwa.sonora.viewModel.UIEvent
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.n_song
import app.vanshajpahwa.sonora.resources.cancel
import app.vanshajpahwa.sonora.resources.close
import app.vanshajpahwa.sonora.resources.download
import app.vanshajpahwa.sonora.resources.like
import app.vanshajpahwa.sonora.resources.more
import app.vanshajpahwa.sonora.resources.n_selected
import app.vanshajpahwa.sonora.resources.select_all
import app.vanshajpahwa.sonora.resources.shuffle
import app.vanshajpahwa.sonora.resources.error
import app.vanshajpahwa.sonora.resources.playlist
import app.vanshajpahwa.sonora.resources.radio
import app.vanshajpahwa.sonora.resources.search
import app.vanshajpahwa.sonora.resources.unlimited
import app.vanshajpahwa.sonora.ui.theme.SonoraColors
import app.vanshajpahwa.sonora.ui.component.PlainIconButton
import app.vanshajpahwa.sonora.ui.component.SonoraTopBar

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalMaterial3Api::class, ExperimentalHazeMaterialsApi::class)
@Composable
fun PlaylistScreen(
    viewModel: PlaylistViewModel = koinViewModel(),
    sharedViewModel: SharedViewModel = koinInject(),
    playlistId: String,
    isYourYouTubePlaylist: Boolean,
    navController: NavController,
) {
    // Home shelves navigate with the browseEndpoint id, which is "VL" + the playlist id
    // (HomeParser reads title.runs[0].navigationEndpoint.browseEndpoint.browseId). Every radio
    // prefix check and the watch endpoint expect the bare id, so normalise once on the way in
    // rather than stripping "VL" again at each consumer.
    val id = playlistId.removePrefix("VL")
    val tag = "PlaylistScreen"

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val continuation by viewModel.continuation.collectAsStateWithLifecycle()
    val listColors by viewModel.listColors.collectAsStateWithLifecycle()
    val downloadState by viewModel.downloadState.collectAsStateWithLifecycle()
    val liked by viewModel.liked.collectAsStateWithLifecycle()
    val tracks by viewModel.tracks.collectAsStateWithLifecycle()
    val tracksListState by viewModel.tracksListState.collectAsStateWithLifecycle()

    var showSearchBar by rememberSaveable { mutableStateOf(false) }
    var searchBarHeightPx by remember { mutableStateOf(0) }

    val glassOn = rememberGlassTheme(sharedViewModel)
    // The list and the glow behind it, sampled by the bars pinned over them. The header buttons
    // keep the artwork backdrop: they sit inside this source and may not sample it.
    val pageBackdrop = rememberBackdrop(SonoraColors.Shade)
    val authorThumbnail by viewModel.authorThumbnail.collectAsStateWithLifecycle()
    // Feeds the author id to the view model so it can look the picture up locally. Without this the
    // flow never has an id and the chip silently renders the name only. Uses the uiState already
    // collected above rather than subscribing to the same flow a second time.
    LaunchedEffect(uiState) {
        (uiState as? PlaylistUIState.Success)?.data?.author?.let { viewModel.setAuthor(it.id, it.name) }
    }

    val selection = rememberSelectionState()

    val lazyState = rememberLazyListState()
    val headerState = remember(lazyState) { DetailHeaderState { lazyState.firstVisibleItemIndex > 0 } }
    val headerVisible by remember {
        derivedStateOf { headerState.playReached }
    }
    var query by rememberSaveable { mutableStateOf("") }

    val filteredTrack by remember {
        derivedStateOf {
            if (query.isEmpty() || !showSearchBar) {
                tracks
            } else {
                tracks.filter {
                    it.title.contains(query, ignoreCase = true) ||
                        it.artists?.joinToString(", ")?.contains(query, ignoreCase = true) == true
                }
            }
        }
    }

    LaunchedEffect(uiState) {
        Logger.d(tag, "uiState hash: ${uiState.hashCode()}")
        Logger.d(tag, "uiState data: ${uiState.data}")
    }

    LaunchedEffect(showSearchBar) {
        if (showSearchBar) {
            viewModel.getFullTracks {}
            lazyState.animateScrollToItem(0)
        }
    }

    val shouldStartPaginate =
        remember {
            derivedStateOf {
                tracksListState != ListState.PAGINATION_EXHAUST &&
                    (
                        lazyState.layoutInfo.visibleItemsInfo
                            .lastOrNull()
                            ?.index ?: -9
                    ) >= (lazyState.layoutInfo.totalItemsCount - 6)
            }
        }

    LaunchedEffect(key1 = shouldStartPaginate.value) {
        Logger.d(tag, "shouldStartPaginate: ${shouldStartPaginate.value}")
        Logger.d(tag, "tracksListState: $tracksListState")
        Logger.d(tag, "Continuation: $continuation")
        if (shouldStartPaginate.value && tracksListState == ListState.IDLE) {
            viewModel.getContinuationTrack(
                id,
                continuation,
            )
        }
    }

    val queueData by sharedViewModel.getQueueDataState().collectAsStateWithLifecycle()
    val playingPlaylistId by remember {
        derivedStateOf {
            queueData?.data?.playlistId
        }
    }

    // Remembered, so a recomposition of the page keeps the two collectors it already has.
    val playingTrack by remember(sharedViewModel) {
        sharedViewModel.nowPlayingState.mapLatest { it?.songEntity }
    }.collectAsState(initial = null)
    val isPlaying by remember(sharedViewModel) {
        sharedViewModel.controllerState.map { it.isPlaying }
    }.collectAsState(initial = false)

    var currentItem by remember {
        mutableStateOf<Track?>(null)
    }

    var itemBottomSheetShow by remember {
        mutableStateOf(false)
    }
    var playlistBottomSheetShow by remember {
        mutableStateOf(false)
    }

    val onPlaylistItemClick: (videoId: String) -> Unit = { videoId ->
        viewModel.onUIEvent(
            PlaylistUIEvent.ItemClick(
                videoId = videoId,
            ),
        )
    }
    val onItemMoreClick: (videoId: String) -> Unit = { videoId ->
        currentItem = tracks.firstOrNull { it.videoId == videoId }
        if (currentItem != null) {
            itemBottomSheetShow = true
        }
    }
    val onPlaylistMoreClick: () -> Unit = {
        playlistBottomSheetShow = true
    }

    LaunchedEffect(key1 = id) {
        if (id != uiState.data?.id) {
            Logger.w(tag, "new id: $id")
            viewModel.getData(id)
        }
    }
    val paletteState = rememberPaletteState()
    val hazeState =
        rememberHazeState(
            blurEnabled = true,
        )
    var bitmap by remember {
        mutableStateOf<ImageBitmap?>(null)
    }
    // Track which thumbnail URL we've already extracted a palette from.
    // Prevents palette flash when LazyColumn recycles the header item on scroll —
    // AsyncImage re-mount fires onSuccess again, but we skip the regenerate.
    var paletteGeneratedFor by remember {
        mutableStateOf<String?>(null)
    }
    val currentThumbnail = (uiState as? PlaylistUIState.Success)?.data?.thumbnail

    LaunchedEffect(bitmap) {
        val bm = bitmap
        if (bm != null && currentThumbnail != null && paletteGeneratedFor != currentThumbnail) {
            paletteState.generate(bm)
            paletteGeneratedFor = currentThumbnail
        }
    }

    LaunchedEffect(Unit) {
        snapshotFlow { paletteState.palette }
            .distinctUntilChanged()
            .collectLatest {
                viewModel.setBrush(listOf(it.getColorFromPalette(), SonoraColors.Shade))
            }
    }

    // Apple Music-inspired immersive treatment: gated to mobile portrait so tablets,
    // foldable open state, landscape orientation, and Desktop keep the existing layout.
    val screenInfo = getScreenSizeInfo()
    val isMobilePortrait = getPlatform() == Platform.Android && screenInfo.wDP < screenInfo.hDP
    val dominantColor = listColors.firstOrNull() ?: SonoraColors.Shade
    // Apple Music-style page background from the artwork's dominant tone (see UIExt.toImmersiveBackground).
    val mutedPaletteBg = paletteState.palette.toImmersiveBackground()
    val artworkSizeDp =
        if (isMobilePortrait) {
            (screenInfo.wDP * 0.85f).coerceIn(280f, 380f).toInt()
        } else {
            250
        }

    // Loading dialog
    val showLoadingDialog by viewModel.showLoadingDialog.collectAsStateWithLifecycle()
    if (showLoadingDialog.first) {
        LoadingDialog(
            true,
            showLoadingDialog.second,
        )
    }
//    Box {
    Crossfade(
        targetState = uiState,
    ) { state ->
        Logger.w(tag, "State hash: ${state.hashCode()}")
        when (state) {
            is PlaylistUIState.Success -> {
                val data = state.data
                Logger.d(tag, "data: $data")
                if (data == null) return@Crossfade
                val isThisQueue = playingPlaylistId == data.id
                val showPause = isThisQueue && isPlaying
                val onPlayPlaylist: () -> Unit = {
                    if (showPause) {
                        sharedViewModel.onUIEvent(UIEvent.PlayPause)
                    } else {
                        viewModel.onUIEvent(PlaylistUIEvent.PlayAll)
                    }
                }
                val hazeState =
                    rememberHazeState(
                        blurEnabled = true,
                    )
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
                                        else -> SonoraColors.Shade
                                    },
                                )
                                .hazeSource(hazeState),
                        state = lazyState,
                    ) {
                        if (!showSearchBar) {
                            item(contentType = "header") {
                                Box(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .wrapContentHeight()
                                            .background(Color.Transparent)
                                            .animateItem(),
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
                                                        ).angledGradientBackground(listColors, 25f),
                                            )
                                            Box(
                                                modifier =
                                                    Modifier
                                                        .fillMaxWidth()
                                                        .height(180.dp)
                                                        .align(Alignment.BottomCenter)
                                                        .background(artworkScrimBrush(SonoraColors.Shade)),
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
                                                Spacer(Modifier.weight(1f))
                                                PlainIconButton(
                                                    modifier = Modifier.artworkControlScrim(),
                                                    onClick = {
                                                        showSearchBar = !showSearchBar
                                                    },
                                                    contentDescription = stringResource(Res.string.search),
                                                ) {
                                                    Icon(SonoraIcons.Search, contentDescription = null, tint = SonoraColors.OnArtwork)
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
                                                val artworkBackdrop = rememberBackdrop(SonoraColors.Shade)
                                                Box(
                                                    modifier =
                                                        Modifier
                                                            .fillMaxWidth()
                                                            .height((screenInfo.hDP / 2).dp),
                                                ) {
                                                    // Inner Box — backdrop SOURCE (artwork + overlays only, NO glass)
                                                    Box(modifier = Modifier.fillMaxSize().layerBackdrop(artworkBackdrop)) {
                                                        AsyncImage(
                                                            model =
                                                                ImageRequest
                                                                    .Builder(LocalPlatformContext.current)
                                                                    .data(data.thumbnail)
                                                                    .diskCachePolicy(CachePolicy.ENABLED)
                                                                    .memoryCachePolicy(CachePolicy.ENABLED)
                                                                    .diskCacheKey(data.thumbnail)
                                                                    .memoryCacheKey(data.thumbnail)
                                                                    .crossfade(false)
                                                                    .build(),
                                                            placeholder = rememberHolderPainter(),
                                                            error = rememberHolderPainter(),
                                                            contentDescription = null,
                                                            contentScale = ContentScale.Crop,
                                                            onSuccess = {
                                                                bitmap = it.result.image.toImageBitmap()
                                                            },
                                                            // With glass on the artwork fades into the glow
                                                            // itself, in place of the scrim below.
                                                            modifier =
                                                                Modifier
                                                                    .fillMaxSize()
                                                                    .then(if (glassOn) Modifier.fadeOutBottom(0.3f) else Modifier),
                                                        )
                                                        // Scrim spans 70% of the artwork (not a fixed 200dp): the
                                                        // shorter the ramp, the steeper the alpha, and a steep ramp
                                                        // is what makes the fade read as an edge. See
                                                        // artworkScrimBrush for the curve itself.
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
                                                                text = data.title,
                                                                style = typo().titleLarge,
                                                                color = SonoraColors.OnArtwork,
                                                                maxLines = 2,
                                                                overflow = TextOverflow.Ellipsis,
                                                                textAlign = TextAlign.Center,
                                                            )
                                                            Spacer(modifier = Modifier.height(4.dp))
                                                            CompositionLocalProvider(
                                                                LocalMinimumInteractiveComponentSize provides Dp.Unspecified,
                                                            ) {
                                                                ArtistChip(
                                                                    name = data.author.name,
                                                                    thumbnail = authorThumbnail,
                                                                    onClick = {
                                                                        if (data.author.id.isNotEmpty()) {
                                                                            navController.navigate(ArtistDestination(data.author.id))
                                                                        }
                                                                    },
                                                                )
                                                            }
                                                            Spacer(modifier = Modifier.height(2.dp))
                                                            Text(
                                                                text = playlistDetailsLine(data.isRadio, data.year, data.trackCount),
                                                                style = typo().bodyMedium,
                                                                color = SonoraColors.OnArtworkMuted,
                                                                textAlign = TextAlign.Center,
                                                            )
                                                        }
                                                    }
                                                    // Back + Heart + Search button overlays on artwork top — liquid glass
                                                    Row(
                                                        modifier =
                                                            Modifier
                                                                .align(Alignment.TopCenter)
                                                                .fillMaxWidth()
                                                                // Keeps the clock and the buttons legible on bright artwork.
                                                                .background(
                                                                    Brush.verticalGradient(listOf(SonoraColors.Shade.copy(alpha = 0.45f), Color.Transparent)),
                                                                ).padding(horizontal = 12.dp, vertical = 4.dp)
                                                                .windowInsetsPadding(WindowInsets.statusBars),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                    ) {
                                                        Spacer(Modifier.weight(1f))
                                                        Row(
                                                            modifier =
                                                                Modifier
                                                                    .height(48.dp)
                                                                    .then(
                                                                        // Glass only when the toggle is on. With it off these
                                                                        // still rendered glass, so the setting looked broken.
                                                                        // The fallback is a scrim rather than nothing: these
                                                                        // are white glyphs sitting on album art, and on a pale
                                                                        // cover they vanish without a floor under them. Same
                                                                        // reasoning as the badge scrim on the home cards.
                                                                        if (glassOn) {
                                                                            Modifier.liquidGlass(artworkBackdrop, SonoraShapes.Capsule)
                                                                        } else {
                                                                            Modifier
                                                                                .clip(SonoraShapes.Capsule)
                                                                                .background(SonoraColors.Shade.copy(alpha = 0.35f))
                                                                        },
                                                                    ),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                        ) {
                                                            if (!data.isRadio) {
                                                                Box(
                                                                    modifier = Modifier.size(48.dp),
                                                                    contentAlignment = Alignment.Center,
                                                                ) {
                                                                    HeartCheckBox(
                                                                        size = 28,
                                                                        checked = liked,
                                                                        onStateChange = {
                                                                            viewModel.onUIEvent(PlaylistUIEvent.Favorite)
                                                                        },
                                                                    )
                                                                }
                                                            }
                                                            PlainIconButton(
                                                                onClick = {
                                                                    showSearchBar = !showSearchBar
                                                                },
                                                                contentDescription = stringResource(Res.string.search),
                                                            ) {
                                                                Icon(SonoraIcons.Search, contentDescription = null, tint = SonoraColors.OnArtwork)
                                                            }
                                                            PlainIconButton(
                                                                onClick = onPlaylistMoreClick,
                                                                contentDescription = stringResource(Res.string.more),
                                                            ) {
                                                                Icon(
                                                                    imageVector = SonoraIcons.MoreVert,
                                                                    contentDescription = null,
                                                                    tint = SonoraColors.OnArtwork,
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
                                                            .data(data.thumbnail)
                                                            .diskCachePolicy(CachePolicy.ENABLED)
                                                            .diskCacheKey(data.thumbnail)
                                                            .crossfade(true)
                                                            .build(),
                                                    placeholder = rememberHolderPainter(),
                                                    error = rememberHolderPainter(),
                                                    contentDescription = null,
                                                    contentScale = ContentScale.FillHeight,
                                                    onSuccess = {
                                                        bitmap = it.result.image.toImageBitmap()
                                                    },
                                                    modifier =
                                                        Modifier
                                                            .height(artworkSizeDp.dp)
                                                            .wrapContentWidth()
                                                            .align(Alignment.CenterHorizontally)
                                                            .clip(SonoraShapes.Media),
                                                )
                                            }
                                            Box(
                                                modifier =
                                                    Modifier
                                                        .fillMaxWidth()
                                                        .wrapContentHeight(),
                                            ) {
                                                Column(Modifier.padding(horizontal = 32.dp)) {
                                                    if (!isMobilePortrait) {
                                                        Spacer(modifier = Modifier.size(25.dp))
                                                        Text(
                                                            text = data.title,
                                                            style = typo().titleMedium,
                                                            color = SonoraColors.OnArtwork,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                        Column(
                                                            modifier = Modifier.padding(vertical = 4.dp),
                                                        ) {
                                                            CompositionLocalProvider(
                                                                LocalMinimumInteractiveComponentSize provides Dp.Unspecified,
                                                            ) {
                                                                ArtistChip(
                                                                    name = data.author.name,
                                                                    thumbnail = authorThumbnail,
                                                                    onClick = {
                                                                        if (data.author.id.isNotEmpty()) {
                                                                            navController.navigate(ArtistDestination(data.author.id))
                                                                        }
                                                                    },
                                                                )
                                                            }
                                                            Spacer(modifier = Modifier.size(4.dp))
                                                            Text(
                                                                text = playlistDetailsLine(data.isRadio, data.year, data.trackCount),
                                                                style = typo().bodyMedium,
                                                            )
                                                        }
                                                    }
                                                    DetailActionRow(
                                                        isPlaying = showPause,
                                                        onPlayPause = onPlayPlaylist,
                                                        // The column around this is inset 32dp. In portrait the
                                                        // row keeps the 16dp margin it has on the other pages.
                                                        modifier =
                                                            if (isMobilePortrait) {
                                                                Modifier.layout { measurable, constraints ->
                                                                    val outset = 16.dp.roundToPx()
                                                                    val placeable =
                                                                        measurable.measure(
                                                                            constraints.copy(maxWidth = constraints.maxWidth + 2 * outset),
                                                                        )
                                                                    layout(constraints.maxWidth, placeable.height) {
                                                                        placeable.place(-outset, 0)
                                                                    }
                                                                }
                                                            } else {
                                                                Modifier
                                                            },
                                                        playModifier = headerState.playModifier,
                                                        contentPadding = PaddingValues(vertical = 8.dp),
                                                    ) {
                                                        // A radio has no fixed order to shuffle and
                                                        // no fixed set of songs to download.
                                                        if (!data.isRadio) {
                                                            QuietIconButton(
                                                                icon = SonoraIcons.Shuffle,
                                                                contentDescription = stringResource(Res.string.shuffle),
                                                                onClick = { viewModel.onUIEvent(PlaylistUIEvent.Shuffle) },
                                                            )
                                                            DetailDownloadButton(
                                                                downloadState = downloadState,
                                                                onDownload = { viewModel.onUIEvent(PlaylistUIEvent.Download) },
                                                                onMessage = { viewModel.makeToast(it) },
                                                            )
                                                        }
                                                        // The portrait header carries these over the artwork.
                                                        if (!isMobilePortrait) {
                                                            Spacer(Modifier.weight(1f))
                                                            if (!data.isRadio) {
                                                                HeartCheckBox(
                                                                    size = 32,
                                                                    checked = liked,
                                                                    onStateChange = {
                                                                        viewModel.onUIEvent(PlaylistUIEvent.Favorite)
                                                                    },
                                                                )
                                                                QuietIconButton(
                                                                    icon = SonoraIcons.Sensors,
                                                                    contentDescription = stringResource(Res.string.start_radio),
                                                                    onClick = { viewModel.onUIEvent(PlaylistUIEvent.StartRadio) },
                                                                )
                                                            }
                                                            QuietIconButton(
                                                                icon = SonoraIcons.MoreVert,
                                                                contentDescription = stringResource(Res.string.more),
                                                                onClick = { onPlaylistMoreClick() },
                                                            )
                                                        }
                                                    }
                                                    val uriHandler = LocalUriHandler.current
                                                    // Same as the album page: an empty description gets
                                                    // no row, rather than a row saying it is empty.
                                                    val playlistDescription = state.data.description?.takeIf { it.isNotBlank() }
                                                    if (playlistDescription != null) {
                                                        DescriptionView(
                                                        modifier =
                                                            Modifier
                                                                .padding(
                                                                    top = 8.dp,
                                                                ),
                                                            text = playlistDescription,
                                                        limitLine = 3,
                                                        onTimeClicked = {},
                                                        onURLClicked = { url ->
                                                            uriHandler.openUri(url)
                                                        },
                                                    )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            item {
                                val density = LocalDensity.current
                                Spacer(
                                    Modifier.height(
                                        with(density) { searchBarHeightPx.toDp() },
                                    ),
                                )
                            }
                        }
                        items(count = filteredTrack.size, key = { index ->
                            val item = filteredTrack.getOrNull(index)
                            (item?.videoId ?: "") + "item_$index"
                        }, contentType = { "song" }) { index ->
                            val item = filteredTrack.getOrNull(index)
                            if (item != null) {
                                Column(modifier = Modifier.animateItem()) {
                                    if (playingTrack?.videoId == item.videoId && isPlaying) {
                                        SongFullWidthItems(
                                            forceDark = true,
                                            isPlaying = true,
                                            track = item,
                                            showDuration = true,
                                            thumbnailSlot = item.thumbnailShape(),
                                            onMoreClickListener = { onItemMoreClick(it) },
                                            onClickListener = {
                                                Logger.w("PlaylistScreen", "index: $index")
                                                onPlaylistItemClick(it)
                                            },
                                            onAddToQueue = {
                                                sharedViewModel.addListToQueue(
                                                    arrayListOf(item),
                                                )
                                            },
                                            selectionActive = selection.isActive,
                                            selected = selection.isSelected(item.videoId),
                                            onLongClick = { selection.toggle(it) },
                                            modifier = Modifier,
                                        )
                                    } else {
                                        SongFullWidthItems(
                                            forceDark = true,
                                            isPlaying = false,
                                            track = item,
                                            showDuration = true,
                                            thumbnailSlot = item.thumbnailShape(),
                                            onMoreClickListener = { onItemMoreClick(it) },
                                            onClickListener = {
                                                Logger.w("PlaylistScreen", "index: $index")
                                                onPlaylistItemClick(it)
                                            },
                                            onAddToQueue = {
                                                sharedViewModel.addListToQueue(
                                                    arrayListOf(item),
                                                )
                                            },
                                            selectionActive = selection.isActive,
                                            selected = selection.isSelected(item.videoId),
                                            onLongClick = { selection.toggle(it) },
                                            modifier = Modifier,
                                        )
                                    }
                                    if (isMobilePortrait && index < filteredTrack.size - 1) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(start = 72.dp, end = 16.dp),
                                            thickness = 0.5.dp,
                                            color = SonoraColors.OnArtwork.copy(alpha = 0.12f),
                                        )
                                    }
                                }
                            }
                        }
                        when (tracksListState) {
                            ListState.IDLE -> {
                                // DO NOTHING
                                item {
                                    EndOfPage()
                                }
                            }

                            ListState.LOADING, ListState.PAGINATING -> {
                                item {
                                    Box(
                                        modifier =
                                            Modifier
                                                .fillMaxWidth(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        CenterLoadingBox(
                                            modifier = Modifier.size(80.dp),
                                        )
                                    }
                                }
                                item {
                                    EndOfPage()
                                }
                            }

                            ListState.ERROR -> {
                                item {
                                    Box(
                                        modifier =
                                            Modifier
                                                .fillMaxWidth()
                                                .height(64.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = stringResource(Res.string.error),
                                            style = typo().bodyMedium,
                                        )
                                    }
                                }
                                item {
                                    EndOfPage()
                                }
                            }

                            ListState.PAGINATION_EXHAUST -> {
                                item {
                                    EndOfPage()
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = showSearchBar,
                    enter = fadeIn() + slideInVertically(),
                    exit = fadeOut() + slideOutVertically(),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned { searchBarHeightPx = it.size.height }
                            .then(
                                if (glassOn) {
                                    Modifier.glassPanelBackground(pageBackdrop, RectangleShape, SonoraColors.Shade)
                                } else if (isMobilePortrait) {
                                    Modifier.hazeEffect(hazeState) {
                                        blurEnabled = true
                                        blurRadius = 24.dp
                                        backgroundColor = mutedPaletteBg
                                        tints = listOf(HazeTint(mutedPaletteBg.copy(alpha = 0.55f)))
                                    }
                                } else {
                                    Modifier.background(SonoraColors.Shade)
                                },
                            ),
                    ) {
                        Row(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                                    .windowInsetsPadding(WindowInsets.statusBars),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RippleIconButton(
                                imageVector = SonoraIcons.ArrowBackIosNew,
                            ) {
                                navController.navigateUp()
                            }
                            SearchBar(
                                modifier =
                                    Modifier
                                        .height(50.dp)
                                        .padding(horizontal = 12.dp)
                                        .weight(1f),
                                colors =
                                    SearchBarDefaults.colors().copy(
                                        containerColor = Color.Transparent,
                                    ),
                                inputField = {
                                    CompositionLocalProvider(LocalTextStyle provides typo().bodySmall) {
                                        SearchBarDefaults.InputField(
                                            query = query,
                                            onQueryChange = { query = it },
                                            onSearch = { showSearchBar = false },
                                            expanded = showSearchBar,
                                            onExpandedChange = { showSearchBar = it },
                                            placeholder = {
                                                Text(
                                                    stringResource(Res.string.search),
                                                    style = typo().bodyMedium,
                                                )
                                            },
                                        )
                                    }
                                },
                                expanded = false,
                                onExpandedChange = {},
                                windowInsets = WindowInsets(0, 0, 0, 0),
                            ) {
                            }
                            PlainIconButton(
                                onClick = {
                                    showSearchBar = !showSearchBar
                                },
                                contentDescription = stringResource(Res.string.close),
                            ) {
                                Icon(SonoraIcons.Close, contentDescription = null, tint = SonoraColors.OnArtwork)
                            }
                        }
                    }
                }

                if (itemBottomSheetShow && currentItem != null) {
                    val track = currentItem?.toSongEntity() ?: return@Crossfade
                    NowPlayingBottomSheet(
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
                    val addToQueue = {
                        viewModel.getFullTracks { track ->
                            sharedViewModel.addListToQueue(
                                track.toCollection(arrayListOf()),
                            )
                        }
                    }
                    PlaylistBottomSheet(
                        onDismiss = { playlistBottomSheetShow = false },
                        playlistId = data.id,
                        playlistName = data.title,
                        isYourYouTubePlaylist = isYourYouTubePlaylist && !data.isRadio,
                        onSaveToLocal = {
                            viewModel.getFullTracks { track ->
                                viewModel.saveToLocal(track)
                            }
                        },
                        onEditTitle = { newTitle ->
                            viewModel.updatePlaylistTitle(newTitle, data.id)
                        },
                        onAddToQueue = if (data.isRadio) null else addToQueue,
                    )
                }
                // The search bar takes the place of the header while it is open.
                if (!showSearchBar) {
                    DetailHeader(
                        title = data.title,
                        state = headerState,
                        visible = { headerVisible && !selection.isActive },
                        isPlaying = showPause,
                        onPlay = onPlayPlaylist,
                        onBack = { navController.navigateUp() },
                        color = if (isMobilePortrait) mutedPaletteBg else dominantColor,
                        pictureUrl = data.thumbnail,
                        backdrop = pageBackdrop.takeIf { glassOn },
                    )
                }

                // Contextual bar for multi select. Sits above the normal top bar rather than
                // replacing it conditionally, so the two never fight over the same slot and the
                // count is always the topmost thing while the mode is on.
                AnimatedVisibility(
                    visible = selection.isActive,
                    enter = fadeIn() + slideInVertically(),
                    exit = fadeOut() + slideOutVertically(),
                ) {
                    SonoraTopBar(
                        title = {
                            Text(
                                text = stringResource(Res.string.n_selected, selection.count),
                                style = typo().titleMedium,
                                maxLines = 1,
                            )
                        },
                        modifier = Modifier.background(mutedPaletteBg),
                        navigation = {
                            PlainIconButton(
                                onClick = { selection.clear() },
                                contentDescription = stringResource(Res.string.cancel),
                            ) {
                                Icon(imageVector = SonoraIcons.Close, contentDescription = null)
                            }
                        },
                        contentColor = SonoraColors.OnArtwork,
                        actions = {
                            PlainIconButton(
                                onClick = { selection.selectAll(filteredTrack.map { it.videoId }) },
                                contentDescription = stringResource(Res.string.select_all),
                            ) {
                                Icon(imageVector = SonoraIcons.Check, contentDescription = null)
                            }
                            PlainIconButton(
                                onClick = {
                                    viewModel.onUIEvent(
                                        PlaylistUIEvent.DownloadTracks(selection.selected.toList()),
                                    )
                                    selection.clear()
                                },
                                contentDescription = stringResource(Res.string.download),
                            ) {
                                Icon(imageVector = SonoraIcons.DownloadForOffline, contentDescription = null)
                            }
                            PlainIconButton(
                                onClick = {
                                    viewModel.onUIEvent(
                                        PlaylistUIEvent.LikeTracks(selection.selected.toList()),
                                    )
                                    selection.clear()
                                },
                                contentDescription = stringResource(Res.string.like),
                            ) {
                                Icon(imageVector = SonoraIcons.Favorite, contentDescription = null)
                            }
                        },
                    )
                }
            }

            is PlaylistUIState.Loading -> {
                DetailPageStateBox(glass = glassOn, onBack = { navController.navigateUp() }) {
                    SkeletonDetailPage(artModifier = Modifier.fillMaxWidth().height((screenInfo.hDP / 2).dp))
                }
            }

            is PlaylistUIState.Error -> {
                DetailPageStateBox(glass = glassOn, onBack = { navController.navigateUp() }) {
                    ErrorState(
                        onRetry = { viewModel.getData(id) },
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
            }
        }
    }
}

/** The details under a playlist title on one line: its kind, its year when known, then its size. */
@Composable
private fun playlistDetailsLine(
    isRadio: Boolean,
    year: String,
    trackCount: Int,
): String =
    listOf(
        stringResource(if (isRadio) Res.string.radio else Res.string.playlist),
        year,
        if (isRadio) {
            stringResource(Res.string.unlimited)
        } else {
            pluralStringResource(Res.plurals.n_song, trackCount, trackCount)
        },
    ).filter { it.isNotBlank() }.joinToString(", ")
