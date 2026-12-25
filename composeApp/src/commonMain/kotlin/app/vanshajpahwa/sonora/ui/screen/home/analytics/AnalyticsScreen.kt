package app.vanshajpahwa.sonora.ui.screen.home.analytics

import androidx.compose.foundation.background
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import app.vanshajpahwa.sonora.ui.component.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Text
import app.vanshajpahwa.sonora.ui.component.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import app.vanshajpahwa.common.Config
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.extension.now
import app.vanshajpahwa.domain.mediaservice.handler.PlaylistType
import app.vanshajpahwa.domain.mediaservice.handler.QueueData
import app.vanshajpahwa.domain.utils.LocalResource
import app.vanshajpahwa.domain.utils.connectArtists
import app.vanshajpahwa.domain.utils.toArrayListTrack
import app.vanshajpahwa.domain.utils.toTrack
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.sonora.extension.getScreenSizeInfo
import app.vanshajpahwa.sonora.extension.getStringBlocking
import app.vanshajpahwa.sonora.extension.smoothScrimBrush
import app.vanshajpahwa.sonora.ui.component.CenterLoadingBox
import app.vanshajpahwa.sonora.ui.component.EndOfPage
import app.vanshajpahwa.sonora.ui.component.GlassPageBody
import app.vanshajpahwa.sonora.ui.component.glassPanelBackground
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.ui.component.LiquidGlassIconButton
import app.vanshajpahwa.sonora.ui.component.fadeOutBottom
import app.vanshajpahwa.sonora.ui.component.rememberGlassTheme
import app.vanshajpahwa.sonora.expect.ui.rememberBackdrop
import app.vanshajpahwa.sonora.ui.component.FiveImagesComponent
import app.vanshajpahwa.sonora.ui.component.ImageData
import app.vanshajpahwa.sonora.ui.component.NowPlayingBottomSheet
import app.vanshajpahwa.sonora.ui.component.SongFullWidthItems
import app.vanshajpahwa.sonora.ui.component.rememberHolderPainter
import app.vanshajpahwa.sonora.ui.icon.ArrowBackIosNew
import app.vanshajpahwa.sonora.ui.icon.CalendarToday
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.navigation.destination.home.RecentlySongsDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.library.LibraryDynamicPlaylistDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.AlbumDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.ArtistDestination
import app.vanshajpahwa.sonora.ui.screen.library.LibraryDynamicPlaylistType
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.AnalyticsUiState
import app.vanshajpahwa.sonora.viewModel.AnalyticsViewModel
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.format
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char
import kotlinx.datetime.minus
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.navigate_back
import app.vanshajpahwa.sonora.resources.artists
import app.vanshajpahwa.sonora.resources.date_range
import app.vanshajpahwa.sonora.resources.last_30_days
import app.vanshajpahwa.sonora.resources.last_7_days
import app.vanshajpahwa.sonora.resources.last_90_days
import app.vanshajpahwa.sonora.resources.no_data_analytics
import app.vanshajpahwa.sonora.resources.see_all
import app.vanshajpahwa.sonora.resources.analytics_tracking_off
import app.vanshajpahwa.sonora.resources.analytics_listened_time
import app.vanshajpahwa.sonora.resources.analytics_listening_time
import app.vanshajpahwa.sonora.resources.analytics_top_song_in_range
import app.vanshajpahwa.sonora.resources.analytics_played_today
import app.vanshajpahwa.sonora.resources.analytics_played_yesterday
import app.vanshajpahwa.sonora.resources.duration_hours_minutes
import app.vanshajpahwa.sonora.resources.duration_minutes
import app.vanshajpahwa.sonora.resources.n_play
import app.vanshajpahwa.sonora.resources.songs_played
import app.vanshajpahwa.sonora.resources.this_year
import app.vanshajpahwa.sonora.resources.your_recently_played
import app.vanshajpahwa.sonora.resources.your_top_albums
import app.vanshajpahwa.sonora.resources.your_top_artists
import app.vanshajpahwa.sonora.resources.your_top_tracks

@OptIn(ExperimentalMaterial3Api::class, ExperimentalHazeMaterialsApi::class)
@Composable
fun AnalyticsScreen(
    innerPadding: PaddingValues,
    navController: NavController,
    analyticsViewModel: AnalyticsViewModel = koinViewModel(),
    sharedViewModel: SharedViewModel = koinInject(),
) {
    val localTrackingEnabled by analyticsViewModel.localTrackingEnabled.collectAsStateWithLifecycle(initialValue = true)
    val density = LocalDensity.current
    val screenSizeInfo = getScreenSizeInfo()
    val uiState by analyticsViewModel.analyticsUIState.collectAsStateWithLifecycle()
    val playingTrack by sharedViewModel.nowPlayingState.map { it?.track?.videoId }.collectAsState(null)
    val glassTheme = rememberGlassTheme(sharedViewModel)
    val pageBackdrop = rememberBackdrop(MaterialTheme.colorScheme.background)
    val glowBackdrop = rememberBackdrop(MaterialTheme.colorScheme.background)
    val cardBackdrop = glowBackdrop.takeIf { glassTheme }

    var currentItem by remember {
        mutableStateOf<SongEntity?>(null)
    }
    var itemBottomSheetShow by remember {
        mutableStateOf(false)
    }

    val onItemMoreClick: (song: SongEntity) -> Unit = {
        currentItem = it
        itemBottomSheetShow = true
    }

    val onArtistClick: (channelId: String) -> Unit = {
        navController.navigate(
            ArtistDestination(
                channelId = it,
            ),
        )
    }

    val onAlbumClick: (browseId: String) -> Unit = {
        navController.navigate(
            AlbumDestination(
                browseId = it,
            ),
        )
    }

    if (itemBottomSheetShow && currentItem != null) {
        val track = currentItem ?: return
        NowPlayingBottomSheet(
            onDismiss = {
                itemBottomSheetShow = false
                currentItem = null
            },
            navController = navController,
            song = track,
        )
    }

    LaunchedEffect(uiState) {
        Logger.d(
            "AnalyticsScreen",
            "UI State updated: ${uiState.songCount.data}, ${uiState.artistCount.data}, ${uiState.totalListenTimeInSeconds.data}",
        )
        Logger.d("AnalyticsScreen", "Top Tracks: ${uiState.topTracks.data?.joinToString { it.second.title }}")
        Logger.d("AnalyticsScreen", "Top Artists: ${uiState.topArtists.data?.joinToString { it.second.name }}")
        Logger.d("AnalyticsScreen", "Top Albums: ${uiState.topAlbums.data?.joinToString { it.second.title }}")
        Logger.d("AnalyticsScreen", "Recently Played: ${uiState.recentlyRecord.data?.joinToString { it.song.title }}")
        Logger.d("AnalyticsScreen", "Scrobbles line chart data: ${uiState.scrobblesLineChart.data}")
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GlassPageBody(glassTheme, pageBackdrop, Modifier.fillMaxSize(), glowBackdrop = glowBackdrop) {
            LazyColumn(
                modifier =
                    Modifier
                        .fillMaxSize(),
            ) {
                // Header item
                item {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height((screenSizeInfo.hDP / 2.5).dp),
                    ) {
                        when (val topTracks = uiState.topTracks) {
                            is LocalResource.Success if (!topTracks.data.isNullOrEmpty()) -> {
                                val topTrack = topTracks.data?.firstOrNull() ?: return@Box
                                AsyncImage(
                                    model =
                                        ImageRequest
                                            .Builder(LocalPlatformContext.current)
                                            .data(topTrack.second.thumbnails)
                                            .diskCachePolicy(CachePolicy.ENABLED)
                                            .diskCacheKey(topTrack.second.thumbnails)
                                            .crossfade(550)
                                            .build(),
                                    error = rememberHolderPainter(),
                                    contentDescription = "",
                                    contentScale = ContentScale.Crop,
                                    modifier =
                                        Modifier
                                            .align(Alignment.Center)
                                            .fillMaxSize()
                                            // With glass on the artwork fades into the glow itself,
                                            // in place of the scrim below.
                                            .then(if (glassTheme) Modifier.fadeOutBottom(0.5f) else Modifier),
                                )
                                Box(
                                    Modifier
                                        .fillMaxSize()
                                        .then(
                                            if (glassTheme) {
                                                Modifier
                                            } else {
                                                Modifier.background(
                                                    brush =
                                                        smoothScrimBrush(
                                                            from = MaterialTheme.colorScheme.background.copy(alpha = 0f),
                                                            to = MaterialTheme.colorScheme.background,
                                                            // The header is hDP/2.5 tall, so starting at 3/4 of
                                                            // that left only a quarter of it to fade in — short
                                                            // enough that the edge still read as a hard cut.
                                                            // Half the header gives the ramp room to disappear.
                                                            startY = (screenSizeInfo.hPX / 2.5f) / 2,
                                                        ),
                                                )
                                            },
                                        ),
                                )
                                Column(
                                    modifier =
                                        Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(24.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text =
                                            stringResource(
                                                Res.string.analytics_top_song_in_range,
                                                dayRangeLabel(uiState.dayRange).lowercase(),
                                            ),
                                        style = typo().titleLarge,
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Column(
                                            // Takes the leftover width and stops there. Without a
                                            // weight the column sizes to the song title, so a long
                                            // name simply grew across the "Listened time" column.
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Text(
                                                topTrack.second.title,
                                                style = typo().labelMedium,
                                                color = MaterialTheme.colorScheme.onBackground,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                topTrack.second.artistName?.connectArtists() ?: "",
                                                style = typo().bodyMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(
                                            modifier = Modifier.wrapContentWidth(),
                                            horizontalAlignment = Alignment.End,
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Text(
                                                stringResource(Res.string.analytics_listened_time),
                                                style = typo().bodyMedium,
                                                color = MaterialTheme.colorScheme.onBackground,
                                                maxLines = 1,
                                            )
                                            Text(
                                                humanDuration(topTrack.first.totalListeningTime),
                                                style = typo().bodyLarge,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            }

                            is LocalResource.Loading -> {
                                CenterLoadingBox(
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }

                            else -> {
                                Box(Modifier.fillMaxSize()) {
                                    // Two different empty states, because they have two different
                                    // remedies. "Play some music" is actively wrong advice when tracking
                                    // is off: no amount of playing will ever fill this screen, and the
                                    // user is left thinking the feature is broken rather than disabled.
                                    Text(
                                        if (localTrackingEnabled) {
                                            stringResource(Res.string.no_data_analytics)
                                        } else {
                                            stringResource(Res.string.analytics_tracking_off)
                                        },
                                        modifier =
                                            Modifier
                                                .align(Alignment.Center)
                                                .padding(horizontal = 32.dp),
                                        textAlign = TextAlign.Center,
                                        style = typo().bodyLarge,
                                    )
                                }
                            }
                        }
                    }
                }

                // Range selector lives in the content, not behind an icon in the app bar. It used to be
                // a calendar glyph with the range printed inside it at 8sp, which is smaller than the
                // minimum legible size and hid the current selection behind a tap.
                item {
                    DayRangeChips(
                        selected = uiState.dayRange,
                        onSelect = { analyticsViewModel.setDayRange(it) },
                        backdrop = cardBackdrop,
                    )
                }

                item {
                    Row(
                        // IntrinsicSize.Max measures the tallest card and gives that height to all
                        // three. Without it the cards size themselves independently and the one whose
                        // label wraps to two lines stands taller than its neighbours, which reads as
                        // three unrelated boxes rather than one row of equal figures. Widths were
                        // already equal through weight(1f).
                        Modifier
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        val songs = (uiState.songCount as? LocalResource.Success)?.data ?: 0
                        val artists = (uiState.artistCount as? LocalResource.Success)?.data ?: 0
                        val seconds = (uiState.totalListenTimeInSeconds as? LocalResource.Success)?.data ?: 0
                        AnalyticsStatCard(
                            value = "$songs",
                            label = stringResource(Res.string.songs_played),
                            backdrop = cardBackdrop,
                            modifier = Modifier.weight(1f),
                        )
                        AnalyticsStatCard(
                            value = "$artists",
                            label = stringResource(Res.string.artists),
                            backdrop = cardBackdrop,
                            modifier = Modifier.weight(1f),
                        )
                        AnalyticsStatCard(
                            value = humanDuration(seconds.toLong()),
                            label = stringResource(Res.string.analytics_listening_time),
                            backdrop = cardBackdrop,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                item {
                    // Top tracks
                    when (val topTracks = uiState.topTracks) {
                        is LocalResource.Success if (!topTracks.data.isNullOrEmpty()) -> {
                            val tracks =
                                topTracks.data?.let {
                                    if (it.size > 5) it.subList(0, 5) else it
                                } ?: return@item
                            val maxPlays = tracks.maxOf { it.first.playCount }.coerceAtLeast(1)
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier =
                                        Modifier
                                            .padding(horizontal = 16.dp)
                                            .padding(top = 12.dp),
                                ) {
                                    Text(
                                        text = stringResource(Res.string.your_top_tracks),
                                        style = typo().labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f),
                                    )
                                    TextButton(
                                        onClick = {
                                            navController.navigate(
                                                LibraryDynamicPlaylistDestination(
                                                    type = LibraryDynamicPlaylistType.TopTracks.toStringParams(),
                                                ),
                                            )
                                        },
                                        colors =
                                            ButtonDefaults
                                                .textButtonColors()
                                                .copy(
                                                    contentColor = MaterialTheme.colorScheme.primary,
                                                ),
                                    ) {
                                        Text(
                                            stringResource(Res.string.see_all),
                                            style = typo().bodySmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }

                                tracks.forEachIndexed { rank, pair ->
                                    val song = pair.second.toTrack()
                                    SongFullWidthItems(
                                        track = song,
                                        isPlaying = song.videoId == playingTrack,
                                        // The row's right side carries plays and time listened, which
                                        // leaves no room for the track length as well.
                                        showDuration = false,
                                        modifier = Modifier.fillMaxWidth(),
                                        onMoreClickListener = {
                                            onItemMoreClick(pair.second)
                                        },
                                        onClickListener = {
                                            val targetList = tracks.map { it.second }
                                            val playTrack = pair.second
                                            with(sharedViewModel) {
                                                setQueueData(
                                                    QueueData.Data(
                                                        listTracks = targetList.toArrayListTrack(),
                                                        firstPlayedTrack = playTrack.toTrack(),
                                                        playlistId = null,
                                                        playlistName = getStringBlocking(Res.string.your_top_tracks),
                                                        playlistType = PlaylistType.RADIO,
                                                        continuation = null,
                                                    ),
                                                )
                                                loadMediaItem(
                                                    playTrack.toTrack(),
                                                    Config.PLAYLIST_CLICK,
                                                    targetList.indexOf(playTrack).coerceAtLeast(0),
                                                )
                                            }
                                        },
                                        onAddToQueue = {
                                            sharedViewModel.addListToQueue(
                                                arrayListOf(song),
                                            )
                                        },
                                        rightView = {
                                            Column(
                                                modifier = Modifier.padding(start = 8.dp),
                                                horizontalAlignment = Alignment.End,
                                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                            ) {
                                                Text(
                                                    text =
                                                        pluralStringResource(
                                                            Res.plurals.n_play,
                                                            pair.first.playCount,
                                                            pair.first.playCount,
                                                        ),
                                                    style = typo().bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                )
                                                Text(
                                                    text = humanDuration(pair.first.totalListeningTime),
                                                    style = typo().bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                )
                                            }
                                        },
                                    )
                                    PlayCountBar(
                                        fraction = pair.first.playCount.toFloat() / maxPlays,
                                        isTop = rank == 0,
                                    )
                                }
                            }
                        }

                        else -> {}
                    }
                }

                item {
                    when (val recentlyRecord = uiState.recentlyRecord) {
                        is LocalResource.Success if (!recentlyRecord.data.isNullOrEmpty()) -> {
                            val records = recentlyRecord.data ?: return@item
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier =
                                        Modifier
                                            .padding(horizontal = 16.dp)
                                            .padding(top = 12.dp),
                                ) {
                                    Text(
                                        text = stringResource(Res.string.your_recently_played),
                                        style = typo().labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f),
                                    )
                                    TextButton(
                                        onClick = {
                                            navController.navigate(RecentlySongsDestination)
                                        },
                                        colors =
                                            ButtonDefaults
                                                .textButtonColors()
                                                .copy(
                                                    contentColor = MaterialTheme.colorScheme.primary,
                                                ),
                                    ) {
                                        Text(
                                            stringResource(Res.string.see_all),
                                            style = typo().bodySmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }

                                records.forEach { record ->
                                    val song = record.song.toTrack()
                                    SongFullWidthItems(
                                        track = song,
                                        isPlaying = song.videoId == playingTrack,
                                        showDuration = true,
                                        modifier = Modifier.fillMaxWidth(),
                                        onMoreClickListener = {
                                            onItemMoreClick(record.song)
                                        },
                                        onClickListener = {
                                            val targetList = records.map { it.song }
                                            val playTrack = record.song
                                            with(sharedViewModel) {
                                                setQueueData(
                                                    QueueData.Data(
                                                        listTracks = targetList.toArrayListTrack(),
                                                        firstPlayedTrack = playTrack.toTrack(),
                                                        playlistId = null,
                                                        playlistName = getStringBlocking(Res.string.your_recently_played),
                                                        playlistType = PlaylistType.RADIO,
                                                        continuation = null,
                                                    ),
                                                )
                                                loadMediaItem(
                                                    playTrack.toTrack(),
                                                    Config.PLAYLIST_CLICK,
                                                    targetList.indexOf(playTrack).coerceAtLeast(0),
                                                )
                                            }
                                        },
                                        onAddToQueue = {
                                            sharedViewModel.addListToQueue(
                                                arrayListOf(song),
                                            )
                                        },
                                        rightView = {
                                            Column(
                                                horizontalAlignment = Alignment.End,
                                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                            ) {
                                                Text(
                                                    text = playedAtLabel(record.event.timestamp),
                                                    style = typo().bodySmall,
                                                    maxLines = 1,
                                                )
                                                if (record.playCount > 1) {
                                                    Text(
                                                        text =
                                                            pluralStringResource(
                                                                Res.plurals.n_play,
                                                                record.playCount,
                                                                record.playCount,
                                                            ),
                                                        style = typo().bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                    )
                                                }
                                            }
                                        },
                                    )
                                }
                            }
                        }

                        else -> {}
                    }
                }

                item {
                    // Top artists
                    when (uiState.topArtists) {
                        is LocalResource.Success if (!uiState.topArtists.data.isNullOrEmpty()) -> {
                            val artists =
                                uiState.topArtists.data?.let {
                                    if (it.size > 5) it.subList(0, 5) else it
                                } ?: return@item
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier =
                                        Modifier
                                            .padding(horizontal = 16.dp)
                                            .padding(top = 12.dp),
                                ) {
                                    Text(
                                        text = stringResource(Res.string.your_top_artists),
                                        style = typo().labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f),
                                    )
                                    TextButton(
                                        onClick = {
                                            navController.navigate(
                                                LibraryDynamicPlaylistDestination(
                                                    type = LibraryDynamicPlaylistType.TopArtists.toStringParams(),
                                                ),
                                            )
                                        },
                                        colors =
                                            ButtonDefaults
                                                .textButtonColors()
                                                .copy(
                                                    contentColor = MaterialTheme.colorScheme.primary,
                                                ),
                                    ) {
                                        Text(
                                            stringResource(Res.string.see_all),
                                            style = typo().bodySmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                                FiveImagesComponent(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp),
                                    images =
                                        artists.map {
                                            ImageData(
                                                imageUrl = it.second.thumbnails ?: "",
                                                title = it.second.name,
                                                subtitle =
                                                    pluralStringResource(
                                                        Res.plurals.n_play,
                                                        it.first.playCount,
                                                        it.first.playCount,
                                                    ),
                                                onClick = {
                                                    onArtistClick(it.second.channelId)
                                                },
                                            )
                                        },
                                )
                            }
                        }

                        else -> {}
                    }
                }

                item {
                    // Top albums
                    when (uiState.topAlbums) {
                        is LocalResource.Success if (!uiState.topAlbums.data.isNullOrEmpty()) -> {
                            val albums =
                                uiState.topAlbums.data?.let {
                                    if (it.size > 5) it.subList(0, 5) else it
                                } ?: return@item
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier =
                                        Modifier
                                            .padding(horizontal = 16.dp)
                                            .padding(top = 12.dp),
                                ) {
                                    Text(
                                        text = stringResource(Res.string.your_top_albums),
                                        style = typo().labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f),
                                    )
                                    TextButton(
                                        onClick = {
                                            navController.navigate(
                                                LibraryDynamicPlaylistDestination(
                                                    type = LibraryDynamicPlaylistType.TopAlbums.toStringParams(),
                                                ),
                                            )
                                        },
                                        colors =
                                            ButtonDefaults
                                                .textButtonColors()
                                                .copy(
                                                    contentColor = MaterialTheme.colorScheme.primary,
                                                ),
                                    ) {
                                        Text(
                                            stringResource(Res.string.see_all),
                                            style = typo().bodySmall,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                                FiveImagesComponent(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp),
                                    images =
                                        albums.map {
                                            ImageData(
                                                imageUrl = it.second.thumbnails ?: "",
                                                title = it.second.title,
                                                subtitle = it.second.artistName?.connectArtists() ?: "",
                                                thirdTitle =
                                                    pluralStringResource(
                                                        Res.plurals.n_play,
                                                        it.first.playCount,
                                                        it.first.playCount,
                                                    ),
                                                onClick = {
                                                    onAlbumClick(it.second.browseId)
                                                },
                                            )
                                        },
                                )
                            }
                        }

                        else -> {}
                    }
                }

                item {
                    when (uiState.scrobblesLineChart) {
                        is LocalResource.Success if (!uiState.scrobblesLineChart.data.isNullOrEmpty()) -> {
                            val data = uiState.scrobblesLineChart.data ?: return@item
                            val maxPlays = data.maxOf { it.second }
                            Column(
                                modifier =
                                    Modifier
                                        .padding(horizontal = 16.dp)
                                        .padding(top = 12.dp),
                            ) {
                                Text(
                                    text = stringResource(Res.string.date_range),
                                    style = typo().labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Row(
                                    modifier = Modifier.padding(top = 12.dp),
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        data.map { it.first }.forEach { chartType ->
                                            Box(
                                                modifier = Modifier.height(32.dp),
                                                contentAlignment = Alignment.CenterStart,
                                            ) {
                                                when (chartType) {
                                                    is AnalyticsUiState.ChartType.Day -> {
                                                        Text(
                                                            text =
                                                                chartType.day.format(
                                                                    LocalDate.Format {
                                                                        day()
                                                                        char(' ')
                                                                        monthName(MonthNames.ENGLISH_ABBREVIATED)
                                                                        char(' ')
                                                                        year()
                                                                    },
                                                                ),
                                                            style = typo().bodyMedium,
                                                            modifier = Modifier.padding(horizontal = 8.dp),
                                                        )
                                                    }

                                                    is AnalyticsUiState.ChartType.Month -> {
                                                        Text(
                                                            text = "${chartType.month} - ${chartType.year}",
                                                            style = typo().bodySmall,
                                                            modifier = Modifier.padding(horizontal = 8.dp),
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        data.map { it.second }.forEach { playCount ->
                                            Box(
                                                modifier = Modifier.height(32.dp),
                                            ) {
                                                Box(Modifier.fillMaxWidth()) {
                                                    Box(
                                                        modifier =
                                                            Modifier
                                                                .fillMaxHeight()
                                                                .fillMaxWidth(playCount.toFloat() / maxPlays)
                                                                .padding(vertical = 4.dp)
                                                                .clip(CircleShape)
                                                                .background(MaterialTheme.colorScheme.onSurfaceVariant),
                                                    ) {
                                                        Text(
                                                            text = "",
                                                            style = typo().bodySmall,
                                                            modifier =
                                                                Modifier
                                                                    .align(Alignment.CenterStart)
                                                                    .padding(horizontal = 4.dp),
                                                        )
                                                    }
                                                    Text(
                                                        text =
                                                            pluralStringResource(
                                                                Res.plurals.n_play,
                                                                playCount.toInt(),
                                                                playCount.toInt(),
                                                            ),
                                                        style = typo().bodySmall,
                                                        color = MaterialTheme.colorScheme.surface,
                                                        modifier =
                                                            Modifier
                                                                .align(Alignment.CenterStart)
                                                                .padding(horizontal = 8.dp),
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        else -> {}
                    }
                }

                item {
                    EndOfPage()
                }
            }
        }

        // The bar itself is clear. Its back button floats over the page.
        TopAppBar(
            modifier =
                Modifier
                    .align(Alignment.TopCenter),
            title = {},
            navigationIcon = {
                Box(
                    modifier =
                        Modifier
                            .clip(CircleShape)
                            .wrapContentSize()
                            .align(Alignment.TopStart)
                            .padding(
                                12.dp,
                            ),
                ) {
                    if (glassTheme) {
                        LiquidGlassIconButton(
                            backdrop = pageBackdrop,
                            imageVector = SonoraIcons.ArrowBackIosNew,
                            tint = MaterialTheme.colorScheme.onSurface,
                        ) {
                            navController.navigateUp()
                        }
                    } else {
                        IconButton(
                            onClick = { navController.navigateUp() },
                            colors =
                                IconButtonDefaults.iconButtonColors().copy(
                                    containerColor =
                                        MaterialTheme.colorScheme.surfaceContainerHighest.copy(
                                            alpha = 0.8f,
                                        ),
                                    contentColor =
                                        MaterialTheme.colorScheme.onSurface.copy(
                                            alpha = 0.6f,
                                        ),
                                ),
                        ) {
                            Icon(SonoraIcons.ArrowBackIosNew, stringResource(Res.string.navigate_back))
                        }
                    }
                }
            },
            colors =
                TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                ),
        )
    }
}

/**
 * One headline number with its label underneath.
 *
 * The value is the largest thing in the card and the label is quiet beneath it. The previous layout
 * had this the wrong way round: the label was underlined body text and the number was rendered
 * smaller than it, so the eye landed on the word "Artists" rather than on how many there were.
 * Underline also reads as a link, which these never were.
 */
@Composable
private fun AnalyticsStatCard(
    value: String,
    label: String,
    backdrop: PlatformBackdrop?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                // Stretches to the row's intrinsic height so all three cards match.
                .fillMaxHeight()
                .glassPanelBackground(backdrop, SonoraShapes.Container, MaterialTheme.colorScheme.surfaceContainer)
                .padding(horizontal = 14.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = value,
            style = typo().titleLarge.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
        )
        Text(
            text = label,
            style = typo().bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
        )
    }
}

@Composable
private fun dayRangeLabel(range: AnalyticsUiState.DayRange): String =
    stringResource(
        when (range) {
            AnalyticsUiState.DayRange.LAST_7_DAYS -> Res.string.last_7_days
            AnalyticsUiState.DayRange.LAST_30_DAYS -> Res.string.last_30_days
            AnalyticsUiState.DayRange.LAST_90_DAYS -> Res.string.last_90_days
            AnalyticsUiState.DayRange.THIS_YEAR -> Res.string.this_year
        },
    )

/**
 * The four ranges as chips, with the current one filled.
 *
 * A row of four is small enough to show every option at once, which means the selected range is
 * readable without tapping anything and switching costs one tap instead of two.
 */
@Composable
private fun DayRangeChips(
    selected: AnalyticsUiState.DayRange,
    onSelect: (AnalyticsUiState.DayRange) -> Unit,
    backdrop: PlatformBackdrop?,
    modifier: Modifier = Modifier,
) {
    val ranges = AnalyticsUiState.DayRange.entries.map { it to dayRangeLabel(it) }
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ranges.forEach { (range, label) ->
            val isSelected = range == selected
            Box(
                modifier =
                    Modifier
                        .weight(1f)
                        .then(
                            if (isSelected) {
                                Modifier.clip(SonoraShapes.Capsule).background(MaterialTheme.colorScheme.primary)
                            } else {
                                Modifier.glassPanelBackground(
                                    backdrop,
                                    SonoraShapes.Capsule,
                                    MaterialTheme.colorScheme.surfaceContainer,
                                )
                            },
                        ).clickable { onSelect(range) }
                        .semantics { this.selected = isSelected }
                        .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = typo().bodySmall,
                    // Black on the brand blue, matching the nav pill, rather than onPrimary which
                    // flips light in dark mode and loses contrast against the accent.
                    color = if (isSelected) Color.Black else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * Play count as a share of the list's highest, drawn under a song row.
 *
 * The start inset is the row's own: 16dp of padding, an 8dp spacer, the 48dp artwork and the 12dp
 * before the title, so the bar starts where the title does.
 */
@Composable
private fun PlayCountBar(
    fraction: Float,
    isTop: Boolean,
) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(start = 84.dp, end = 24.dp, bottom = 8.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth(fraction.coerceIn(0f, 1f))
                    .height(4.dp)
                    .clip(SonoraShapes.Capsule)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = if (isTop) 1f else 0.55f)),
        )
    }
}

/**
 * Listening time in minutes, or hours and minutes once it passes an hour.
 *
 * formatDuration is mm:ss, which is right for one track and wrong for a total that reaches hours.
 * Anything under a minute reads as one minute, so a song that was played never shows as zero.
 */
@Composable
private fun humanDuration(totalSeconds: Long): String {
    val totalMinutes = (totalSeconds.coerceAtLeast(0L) / 60).toInt()
    return if (totalMinutes >= 60) {
        stringResource(Res.string.duration_hours_minutes, totalMinutes / 60, totalMinutes % 60)
    } else {
        stringResource(
            Res.string.duration_minutes,
            if (totalSeconds > 0L) totalMinutes.coerceAtLeast(1) else 0,
        )
    }
}

private val playedClockFormat =
    LocalDateTime.Format {
        amPmHour(Padding.NONE)
        char(':')
        minute()
        char(' ')
        amPmMarker("am", "pm")
    }

private val playedDayFormat =
    LocalDateTime.Format {
        day(Padding.NONE)
        char(' ')
        monthName(MonthNames.ENGLISH_ABBREVIATED)
    }

/** When a song was played: today and yesterday by name, any other day by date, on a 12 hour clock. */
@Composable
private fun playedAtLabel(timestamp: LocalDateTime): String {
    val today = remember { now().date }
    val clock = timestamp.format(playedClockFormat)
    return when (timestamp.date) {
        today -> stringResource(Res.string.analytics_played_today, clock)
        today.minus(DatePeriod(days = 1)) -> stringResource(Res.string.analytics_played_yesterday, clock)
        else -> "${timestamp.format(playedDayFormat)}, $clock"
    }
}
