package app.vanshajpahwa.sonora.ui.screen.other

import androidx.compose.foundation.layout.PaddingValues
import app.vanshajpahwa.sonora.ui.component.LocalSideBarInset
import app.vanshajpahwa.sonora.ui.component.underSideBar
import app.vanshajpahwa.sonora.ui.component.DETAIL_FADE_SHARE
import app.vanshajpahwa.sonora.ui.component.detailHeaderHeight
import app.vanshajpahwa.sonora.ui.component.rowKeys
import kotlinx.coroutines.flow.map
import androidx.compose.runtime.collectAsState
import app.vanshajpahwa.sonora.ui.component.DetailDownloadButton
import app.vanshajpahwa.sonora.ui.component.QuietIconButton
import app.vanshajpahwa.sonora.ui.component.DetailHeaderState
import app.vanshajpahwa.sonora.ui.component.DetailHeader
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.utils.toSongEntity
import app.vanshajpahwa.sonora.Platform
import app.vanshajpahwa.sonora.expect.ui.layerBackdrop
import app.vanshajpahwa.sonora.expect.ui.rememberBackdrop
import app.vanshajpahwa.sonora.expect.ui.toImageBitmap
import app.vanshajpahwa.sonora.extension.angledGradientBackground
import app.vanshajpahwa.sonora.extension.artworkScrimBrush
import app.vanshajpahwa.sonora.extension.getColorFromPalette
import app.vanshajpahwa.sonora.extension.getScreenSizeInfo
import app.vanshajpahwa.sonora.extension.toImmersiveBackground
import app.vanshajpahwa.sonora.getPlatform
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.album
import app.vanshajpahwa.sonora.resources.close
import app.vanshajpahwa.sonora.resources.more
import app.vanshajpahwa.sonora.resources.shuffle
import app.vanshajpahwa.sonora.resources.n_song
import app.vanshajpahwa.sonora.resources.search
import app.vanshajpahwa.sonora.resources.you_might_also_like
import app.vanshajpahwa.sonora.ui.component.ArtistChip
import app.vanshajpahwa.sonora.ui.component.DescriptionView
import app.vanshajpahwa.sonora.ui.component.DetailActionRow
import app.vanshajpahwa.sonora.ui.component.DetailPageStateBox
import app.vanshajpahwa.sonora.ui.component.artworkControlScrim
import app.vanshajpahwa.sonora.ui.component.EndOfPage
import app.vanshajpahwa.sonora.ui.component.ErrorState
import app.vanshajpahwa.sonora.ui.component.SkeletonDetailPage
import app.vanshajpahwa.sonora.ui.component.HeartCheckBox
import app.vanshajpahwa.sonora.ui.component.HomeItemContentPlaylist
import app.vanshajpahwa.sonora.ui.component.GlassPageBody
import app.vanshajpahwa.sonora.ui.component.fadeOutBottom
import app.vanshajpahwa.sonora.ui.component.glassPanelBackground
import app.vanshajpahwa.sonora.ui.component.rememberGlassTheme
import androidx.compose.ui.graphics.RectangleShape
import app.vanshajpahwa.sonora.ui.component.NowPlayingBottomSheet
import app.vanshajpahwa.sonora.ui.component.PlaylistBottomSheet
import app.vanshajpahwa.sonora.ui.component.RippleIconButton
import app.vanshajpahwa.sonora.ui.component.SongFullWidthItems
import app.vanshajpahwa.sonora.ui.component.liquidGlass
import app.vanshajpahwa.sonora.ui.component.rememberHolderPainter
import app.vanshajpahwa.sonora.ui.icon.ArrowBackIosNew
import app.vanshajpahwa.sonora.ui.icon.Close
import app.vanshajpahwa.sonora.ui.icon.Search
import app.vanshajpahwa.sonora.ui.icon.MoreVert
import app.vanshajpahwa.sonora.ui.icon.Pause
import app.vanshajpahwa.sonora.ui.icon.PlayArrow
import app.vanshajpahwa.sonora.ui.icon.Shuffle
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.navigation.destination.list.AlbumDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.ArtistDestination
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.AlbumViewModel
import app.vanshajpahwa.sonora.viewModel.LocalPlaylistState
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import app.vanshajpahwa.sonora.viewModel.UIEvent
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import coil3.toBitmap
import com.kmpalette.rememberPaletteState
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import app.vanshajpahwa.sonora.ui.theme.SonoraColors
import app.vanshajpahwa.sonora.ui.component.PlainIconButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlbumScreen(
    browseId: String,
    navController: NavController,
    viewModel: AlbumViewModel = koinViewModel(),
    sharedViewModel: SharedViewModel = koinInject(),
) {
    val uriHandler = LocalUriHandler.current

    val playingVideoId by viewModel.nowPlayingVideoId.collectAsStateWithLifecycle()

    val queueData by sharedViewModel.getQueueDataState().collectAsStateWithLifecycle()
    val playingPlaylistId by remember {
        derivedStateOf {
            queueData?.data?.playlistId
        }
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val artistThumbnail by viewModel.artistThumbnail.collectAsStateWithLifecycle()
    val glassOn = rememberGlassTheme(sharedViewModel)
    // The list and the glow behind it, sampled by the bars pinned over them. The header buttons
    // keep the artwork backdrop: they sit inside this source and may not sample it.
    val pageBackdrop = rememberBackdrop(SonoraColors.Shade)

    var showBottomSheet by rememberSaveable { mutableStateOf(false) }
    var albumBottomSheetShow by rememberSaveable { mutableStateOf(false) }
    var showSearchBar by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val filteredTrack by remember(uiState.listTrack, query, showSearchBar) {
        derivedStateOf {
            if (query.isEmpty() || !showSearchBar) {
                uiState.listTrack
            } else {
                uiState.listTrack.filter {
                    it.title.contains(query, ignoreCase = true) ||
                        it.artists?.joinToString(", ")?.contains(query, ignoreCase = true) == true
                }
            }
        }
    }
    // Derived like the list itself, so a page that arrives mid scroll never has rows without keys.
    val trackKeys by remember { derivedStateOf { rowKeys(filteredTrack.map { it.videoId }) } }
    var chosenSong: Track? by remember { mutableStateOf(null) }

    LaunchedEffect(browseId) {
        viewModel.updateBrowseId(browseId)
    }

    val lazyState = rememberLazyListState()
    val headerState = remember(lazyState) { DetailHeaderState { lazyState.firstVisibleItemIndex > 0 } }
    val headerVisible by remember {
        derivedStateOf { headerState.playReached }
    }
    val isPlayerPlaying by remember { sharedViewModel.controllerState.map { it.isPlaying } }.collectAsState(false)
    val isThisQueue = playingVideoId.isNotEmpty() && playingPlaylistId == browseId.replaceFirst("VL", "")
    val showPause = isThisQueue && isPlayerPlaying
    val onPlayAlbum: () -> Unit = {
        if (isThisQueue) {
            sharedViewModel.onUIEvent(UIEvent.PlayPause)
        } else {
            uiState.listTrack.firstOrNull()?.let { viewModel.playTrack(it) }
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

    LaunchedEffect(bitmap) {
        val bm = bitmap
        if (bm != null && paletteGeneratedFor != uiState.thumbnail) {
            paletteState.generate(bm)
            paletteGeneratedFor = uiState.thumbnail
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
    val isMobilePortrait = getPlatform() == Platform.Android
    val dominantColor = uiState.colors.firstOrNull() ?: SonoraColors.Shade
    // Apple Music-style page background from the artwork's dominant tone (see UIExt.toImmersiveBackground).
    val mutedPaletteBg = paletteState.palette.toImmersiveBackground()
    val artworkSizeDp =
        if (isMobilePortrait) {
            (screenInfo.wDP * 0.85f).coerceIn(280f, 380f).toInt()
        } else {
            250
        }

    Crossfade(uiState.loadState) {
        when (it) {
            LocalPlaylistState.PlaylistLoadState.Success -> {
                // With glass on the glow is the page background, so the list paints none of its own.
                GlassPageBody(glassOn, pageBackdrop, Modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier =
                            Modifier
                                .underSideBar()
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
                        contentPadding = PaddingValues(start = LocalSideBarInset.current),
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
                                                    .background(artworkScrimBrush(SonoraColors.Shade)),
                                        )
                                    }
                                }
                                Column(
                                    Modifier
                                        .background(Color.Transparent),
                                ) {
                                    if (!isMobilePortrait) {
                                        // Room for the back button the header pins over this.
                                        Spacer(Modifier.windowInsetsPadding(WindowInsets.statusBars).height(56.dp))
                                    }
                                    Column(
                                        horizontalAlignment = Alignment.Start,
                                    ) {
                                        if (isMobilePortrait) {
                                            // Apple Music-style: edge-to-edge artwork (taller than square,
                                            // ~half screen height) with title overlay + liquid glass buttons.
                                            // Glass buttons MUST be siblings of the backdrop source (not children)
                                            // to avoid render feedback loop / RuntimeShader crash.
                                            val artworkBackdrop = rememberBackdrop(SonoraColors.Shade)
                                            Box(
                                                modifier =
                                                    Modifier
                                                        .fillMaxWidth()
                                                        .height(screenInfo.detailHeaderHeight()),
                                            ) {
                                                // Inner Box — backdrop SOURCE (artwork + overlays only, NO glass)
                                                Box(modifier = Modifier.fillMaxSize().underSideBar().layerBackdrop(artworkBackdrop)) {
                                                    AsyncImage(
                                                        model =
                                                            ImageRequest
                                                                .Builder(LocalPlatformContext.current)
                                                                .data(uiState.thumbnail)
                                                                .diskCachePolicy(CachePolicy.ENABLED)
                                                                .memoryCachePolicy(CachePolicy.ENABLED)
                                                                .diskCacheKey(uiState.thumbnail)
                                                                .memoryCacheKey(uiState.thumbnail)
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
                                                    // Subtle bottom gradient — keeps artwork visible behind
                                                    // the title text and blends artwork edge seamlessly into
                                                    // the muted palette page background (Apple Music style).
                                                    // Spans 70% of the artwork (not a fixed 200dp): the shorter
                                                    // the ramp, the steeper the alpha, and a steep ramp is what
                                                    // makes the fade read as an edge.
                                                    Box(
                                                        modifier =
                                                            Modifier
                                                                .fillMaxWidth()
                                                                .height(screenInfo.detailHeaderHeight() * DETAIL_FADE_SHARE)
                                                                .align(Alignment.BottomCenter)
                                                                .then(if (glassOn) Modifier else Modifier.background(artworkScrimBrush(mutedPaletteBg))),
                                                    )
                                                    // Title/artist/year overlay (centered horizontally like Apple Music)
                                                    Column(
                                                        modifier =
                                                            Modifier
                                                                .align(Alignment.BottomCenter)
                                                                .fillMaxWidth()
                                                                .padding(start = LocalSideBarInset.current)
                                                                .padding(horizontal = 16.dp)
                                                                .padding(bottom = 16.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                    ) {
                                                        Text(
                                                            text = uiState.title,
                                                            style = typo().titleLarge,
                                                            color = SonoraColors.OnArtwork,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis,
                                                            textAlign = TextAlign.Center,
                                                        )
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        ArtistChip(
                                                            name = uiState.artist.name,
                                                            thumbnail = artistThumbnail,
                                                            modifier = Modifier.align(Alignment.CenterHorizontally),
                                                            onClick = {
                                                                uiState.artist.id?.let { channelId ->
                                                                    navController.navigate(
                                                                        ArtistDestination(channelId = channelId),
                                                                    )
                                                                }
                                                            },
                                                        )
                                                        Spacer(modifier = Modifier.height(8.dp))
                                                        Text(
                                                            text = albumDetailsLine(uiState.year, uiState.trackCount, uiState.length),
                                                            style = typo().bodyMedium,
                                                            color = SonoraColors.OnArtworkMuted,
                                                        )
                                                    }
                                                }
                                                // The actions over the artwork. The back button
                                                // belongs to the header, which is pinned over the list.
                                                Row(
                                                    modifier =
                                                        Modifier
                                                            .align(Alignment.TopStart)
                                                            .fillMaxWidth()
                                                            .underSideBar()
                                                            .then(
                                                                // One shared floor for Back, the actions and the
                                                                // status bar, so white glyphs and the clock stay
                                                                // legible on bright artwork, glass or not.
                                                                Modifier.background(
                                                                    Brush.verticalGradient(
                                                                        listOf(SonoraColors.Shade.copy(alpha = 0.45f), Color.Transparent),
                                                                    ),
                                                                ),
                                                            ).padding(start = LocalSideBarInset.current)
                                                            .padding(horizontal = 12.dp, vertical = 4.dp)
                                                            .windowInsetsPadding(WindowInsets.statusBars),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Spacer(Modifier.weight(1f))
                                                    Row(
                                                        modifier =
                                                            Modifier
                                                                .height(48.dp)
                                                                .then(
                                                                    if (glassOn) {
                                                                        Modifier.liquidGlass(artworkBackdrop, SonoraShapes.Capsule)
                                                                    } else {
                                                                        Modifier.artworkControlScrim(SonoraShapes.Capsule)
                                                                    },
                                                                ),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                    ) {
                                                        Box(
                                                            modifier = Modifier.size(48.dp),
                                                            contentAlignment = Alignment.Center,
                                                        ) {
                                                            HeartCheckBox(
                                                                size = 28,
                                                                checked = uiState.liked,
                                                                onStateChange = { viewModel.setAlbumLike() },
                                                            )
                                                        }
                                                        PlainIconButton(
                                                            onClick = { showSearchBar = !showSearchBar },
                                                            contentDescription = stringResource(Res.string.search),
                                                        ) {
                                                            Icon(SonoraIcons.Search, contentDescription = null, tint = SonoraColors.OnArtwork)
                                                        }
                                                        PlainIconButton(
                                                            onClick = { albumBottomSheetShow = true },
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
                                            DetailActionRow(
                                                isPlaying = showPause,
                                                onPlayPause = onPlayAlbum,
                                                playModifier = headerState.playModifier,
                                                centered = isMobilePortrait,
                                            ) {
                                                QuietIconButton(
                                                    icon = SonoraIcons.Shuffle,
                                                    contentDescription = stringResource(Res.string.shuffle),
                                                    onClick = { viewModel.shuffle() },
                                                )
                                                DetailDownloadButton(
                                                    downloadState = uiState.downloadState,
                                                    onDownload = { viewModel.downloadFullAlbum() },
                                                    onMessage = { viewModel.makeToast(it) },
                                                )
                                                // The portrait header carries the heart over the artwork.
                                                if (!isMobilePortrait) {
                                                    Spacer(Modifier.weight(1f))
                                                    HeartCheckBox(
                                                        size = 36,
                                                        checked = uiState.liked,
                                                        onStateChange = { viewModel.setAlbumLike() },
                                                    )
                                                }
                                            }
                                            // Nothing to say means nothing on screen. A row reading
                                            // "No description" spends a line reporting that it has
                                            // nothing to report.
                                            val albumDescription = uiState.description?.takeIf { it.isNotBlank() }
                                            if (albumDescription != null) {
                                            DescriptionView(
                                                text = albumDescription,
                                                onTimeClicked = { raw ->
                                                    // Don't handle time click
                                                },
                                                onURLClicked = { url ->
                                                    uriHandler.openUri(
                                                        url,
                                                    )
                                                },
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                            )
                                            }
                                            // The portrait header already carries this line over the artwork.
                                            if (!isMobilePortrait) {
                                                Text(
                                                    text = albumDetailsLine(uiState.year, uiState.trackCount, uiState.length),
                                                    color = SonoraColors.OnArtwork,
                                                    style = typo().bodyMedium,
                                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        items(count = filteredTrack.size, key = { trackKeys[it] }, contentType = { "song" }) { index ->
                            val item = filteredTrack.getOrNull(index)
                            if (item != null) {
                                Column(modifier = Modifier.animateItem()) {
                                    SongFullWidthItems(
                                        forceDark = true,
                                        isPlaying = item.videoId == playingVideoId,
                                        index = index,
                                        track = item,
                                        onMoreClickListener = {
                                            chosenSong = item
                                            showBottomSheet = true
                                        },
                                        onClickListener = {
                                            viewModel.playTrack(item)
                                        },
                                        onAddToQueue = {
                                            sharedViewModel.addListToQueue(
                                                arrayListOf(item),
                                            )
                                        },
                                        showDuration = true,
                                        modifier = Modifier,
                                    )
                                    if (isMobilePortrait && index < filteredTrack.size - 1) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(start = 56.dp, end = 16.dp),
                                            thickness = 0.5.dp,
                                            color = SonoraColors.OnArtwork.copy(alpha = 0.12f),
                                        )
                                    }
                                }
                            }
                        }
                        item(contentType = "other_version") {
                            AnimatedVisibility(uiState.otherVersion.isNotEmpty()) {
                                Column {
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        // YouTube's own name for the shelf. It is only sometimes
                                        // other versions of this album, so the response decides.
                                        text =
                                            uiState.otherVersionTitle
                                                ?: stringResource(Res.string.you_might_also_like),
                                        style = typo().labelMedium,
                                        modifier =
                                            Modifier.padding(
                                                horizontal = 16.dp,
                                                vertical = 8.dp,
                                            ),
                                    )
                                    LazyRow(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                    ) {
                                        items(
                                            uiState.otherVersion.distinctBy { it.browseId },
                                            key = { it.browseId },
                                        ) { album ->
                                            HomeItemContentPlaylist(
                                                forceDark = true,
                                                onClick = {
                                                    navController.navigate(
                                                        AlbumDestination(
                                                            browseId = album.browseId,
                                                        ),
                                                    )
                                                },
                                                data = album,
                                                thumbSize = 140.dp,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            EndOfPage()
                        }
                    }
                }
                // The search bar takes the place of the header while it is open.
                if (!showSearchBar) {
                    DetailHeader(
                        title = uiState.title,
                        state = headerState,
                        visible = { headerVisible },
                        isPlaying = showPause,
                        onPlay = onPlayAlbum,
                        onBack = { navController.navigateUp() },
                        color = if (isMobilePortrait) mutedPaletteBg else dominantColor,
                        pictureUrl = uiState.thumbnail,
                        backdrop = pageBackdrop.takeIf { glassOn },
                    )
                }
                AnimatedVisibility(
                    visible = showSearchBar,
                    enter = fadeIn() + slideInVertically(),
                    exit = fadeOut() + slideOutVertically(),
                ) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .underSideBar()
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
                            ).padding(start = LocalSideBarInset.current),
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
                                    showSearchBar = false
                                    query = ""
                                },
                                contentDescription = stringResource(Res.string.close),
                            ) {
                                Icon(SonoraIcons.Close, contentDescription = null, tint = SonoraColors.OnArtwork)
                            }
                        }
                    }
                }
                if (showBottomSheet) {
                    NowPlayingBottomSheet(
                        onDismiss = {
                            showBottomSheet = false
                            chosenSong = null
                        },
                        navController = navController,
                        song = chosenSong?.toSongEntity(),
                    )
                }
                if (albumBottomSheetShow) {
                    PlaylistBottomSheet(
                        onDismiss = { albumBottomSheetShow = false },
                        playlistId = browseId,
                        playlistName = uiState.title,
                        isYourYouTubePlaylist = false,
                        onSaveToLocal = {},
                        onAddToQueue = {
                            sharedViewModel.addListToQueue(
                                uiState.listTrack.toCollection(arrayListOf()),
                            )
                        },
                    )
                }
            }

            LocalPlaylistState.PlaylistLoadState.Error -> {
                DetailPageStateBox(glass = glassOn, onBack = { navController.navigateUp() }) {
                    ErrorState(
                        onRetry = { viewModel.updateBrowseId(browseId) },
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
            }

            LocalPlaylistState.PlaylistLoadState.Loading -> {
                DetailPageStateBox(glass = glassOn, onBack = { navController.navigateUp() }) {
                    SkeletonDetailPage(artModifier = Modifier.fillMaxWidth().height(screenInfo.detailHeaderHeight()))
                }
            }
        }
    }
}

/** The details under an album title on one line, leaving out whatever is not known. */
@Composable
private fun albumDetailsLine(
    year: String,
    trackCount: Int,
    length: String,
): String =
    listOf(
        stringResource(Res.string.album),
        year,
        pluralStringResource(Res.plurals.n_song, trackCount, trackCount),
        length,
    ).filter { it.isNotBlank() }.joinToString(", ")
