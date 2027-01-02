package app.vanshajpahwa.sonora.ui.screen.other

import app.vanshajpahwa.sonora.ui.component.underSideBar
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import app.vanshajpahwa.common.Config
import app.vanshajpahwa.domain.data.model.home.Content
import app.vanshajpahwa.domain.mediaservice.handler.PlaylistType
import app.vanshajpahwa.domain.mediaservice.handler.QueueData
import app.vanshajpahwa.domain.utils.connectArtists
import app.vanshajpahwa.domain.utils.toListName
import app.vanshajpahwa.domain.utils.toSongEntity
import app.vanshajpahwa.domain.utils.toTrack
import app.vanshajpahwa.sonora.extension.toShortViewCount
import app.vanshajpahwa.sonora.resources.most_viewed
import app.vanshajpahwa.sonora.resources.new_releases
import app.vanshajpahwa.sonora.ui.component.ArtworkGlow
import app.vanshajpahwa.sonora.ui.component.ArtworkGlowBackground
import app.vanshajpahwa.sonora.ui.component.ChoiceChip
import app.vanshajpahwa.sonora.ui.component.NowPlayingBottomSheet
import app.vanshajpahwa.sonora.ui.component.rememberGlassTheme
import app.vanshajpahwa.sonora.ui.component.rememberHolderPainter
import app.vanshajpahwa.sonora.ui.component.songClickable
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.viewModel.viewCountOf
import coil3.compose.AsyncImage
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import app.vanshajpahwa.sonora.ui.component.CenterLoadingBox
import app.vanshajpahwa.sonora.ui.component.EndOfPage
import app.vanshajpahwa.sonora.ui.component.ErrorState
import app.vanshajpahwa.sonora.ui.component.HomeItemContentPlaylist
import app.vanshajpahwa.sonora.ui.component.HomeItem
import app.vanshajpahwa.sonora.ui.icon.ArrowBackIosNew
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.navigation.destination.list.AlbumDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.PlaylistDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.CatalogDestination
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.CatalogViewModel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.navigate_back
import app.vanshajpahwa.sonora.resources.albums
import app.vanshajpahwa.sonora.resources.favorite
import app.vanshajpahwa.sonora.resources.recently_added
import app.vanshajpahwa.sonora.resources.music_video
import app.vanshajpahwa.sonora.resources.new_release
import app.vanshajpahwa.sonora.resources.podcasts
import app.vanshajpahwa.sonora.resources.song
import app.vanshajpahwa.sonora.resources.view_count

/**
 * The Albums, Podcasts and New releases catalog pages.
 *
 * Both render whatever shelves the browse returned, using the same [HomeItem] component the feed
 * uses, so a shelf here looks and behaves exactly as it does on Home.
 */
@Composable
fun CatalogScreen(
    navController: NavController,
    innerPadding: PaddingValues,
    type: String,
    viewModel: CatalogViewModel = koinViewModel(),
) {
    val shelves by viewModel.shelves.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val savedAlbums by viewModel.savedAlbums.collectAsStateWithLifecycle()
    val recentAlbums by viewModel.recentAlbums.collectAsStateWithLifecycle()
    val videoShelf by viewModel.videos.collectAsStateWithLifecycle()

    // The user's own albums belong to the page Library opens, not to a list of what is new.
    val showLocal = type == CatalogDestination.ALBUMS
    // The podcasts page is where the favourite podcasts are listed. They come from the database,
    // so they show before the shelves load and when the shelves cannot be loaded.
    val favoritePodcasts by viewModel.favoritePodcasts.collectAsStateWithLifecycle()
    val localPodcasts = if (type == CatalogDestination.PODCASTS) favoritePodcasts else emptyList()
    var mostViewed by rememberSaveable { mutableStateOf(false) }
    var menuFor by remember { mutableStateOf<Content?>(null) }
    val videos =
        remember(videoShelf, mostViewed) {
            // One row per key: a shelf that repeats an entry would crash the list.
            val listed = videoShelf?.contents.orEmpty().filterNotNull().distinctBy { it.videoId ?: it.title }
            // Videos with no count keep YouTube's order at the end of the list.
            if (mostViewed) listed.sortedByDescending { viewCountOf(it.views) ?: -1L } else listed
        }

    menuFor?.let { video ->
        NowPlayingBottomSheet(
            onDismiss = { menuFor = null },
            song = video.toTrack().toSongEntity(),
            navController = navController,
        )
    }

    val viewString = stringResource(Res.string.view_count)
    val songString = stringResource(Res.string.song)
    val newReleaseString = stringResource(Res.string.new_release)
    val musicVideoString = stringResource(Res.string.music_video)

    LaunchedEffect(type) {
        viewModel.load(type, viewString, songString, newReleaseString, musicVideoString)
    }

    val glassTheme = rememberGlassTheme()
    Box(Modifier.fillMaxSize()) {
        if (glassTheme) {
            ArtworkGlowBackground(ArtworkGlow.color, Modifier.matchParentSize().underSideBar())
        }
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .then(if (glassTheme) Modifier else Modifier.background(MaterialTheme.colorScheme.background))
                    .padding(innerPadding),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .clickable { navController.navigateUp() },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = SonoraIcons.ArrowBackIosNew,
                        contentDescription = stringResource(Res.string.navigate_back),
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text =
                        when (type) {
                            CatalogDestination.PODCASTS -> stringResource(Res.string.podcasts)
                            CatalogDestination.NEW_RELEASES -> stringResource(Res.string.new_releases)
                            else -> stringResource(Res.string.albums)
                        },
                    style = typo().titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            when {
                isLoading && shelves.isEmpty() && videos.isEmpty() && localPodcasts.isEmpty() ->
                    CenterLoadingBox(modifier = Modifier.fillMaxSize())

                shelves.isEmpty() && videos.isEmpty() && localPodcasts.isEmpty() ->
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        ErrorState(
                            onRetry = { viewModel.load(type, viewString, songString, newReleaseString, musicVideoString) },
                        )
                    }

                // Both pages now keep YouTube's own shelves as horizontal rows.
                //
                // Albums used to be flattened into one grid of 24. That filled the page but threw away
                // the only structure the response carried: "Albums for you" and each genre shelf are
                // different answers to different questions, and merged into a single grid they read as
                // one undifferentiated wall. Rows with their own headings say what each group is, and
                // HomeItem already gives them a see-all, so nothing had to be invented.
                // One shelf cannot be "sections". Rows are the right shape when the response carries
                // several named groups, but Albums comes back as a single "Albums & singles" carousel
                // of 24, and rendering that as one row leaves most of the page empty. So the shape
                // follows the data: several shelves stay as rows, a lone shelf becomes a grid that
                // shows all of it.
                // The grid is the fallback for a page that would otherwise be one lonely row: a single
                // browse shelf AND no local albums yet. Once there is anything local to show, rows win,
                // because then the page has real sections rather than one carousel and empty space.
                shelves.size <= 1 && videos.isEmpty() && localPodcasts.isEmpty() &&
                    (!showLocal || (savedAlbums.isEmpty() && recentAlbums.isEmpty())) -> {
                    val albums =
                        shelves
                            .flatMap { it.contents.filterNotNull() }
                            .distinctBy { it.browseId ?: it.playlistId ?: it.title }
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                    ) {
                        items(albums, key = { it.browseId ?: it.playlistId ?: it.title }) { album ->
                            Box(modifier = Modifier.padding(4.dp)) {
                                HomeItemContentPlaylist(
                                    data = album,
                                    onClick = {
                                        val browseId = album.browseId
                                        val playlistId = album.playlistId
                                        when {
                                            browseId != null -> navController.navigate(AlbumDestination(browseId))
                                            playlistId != null -> navController.navigate(PlaylistDestination(playlistId))
                                        }
                                    },
                                )
                            }
                        }
                        item(span = { GridItemSpan(2) }) { EndOfPage() }
                    }
                }

                else ->
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        // Local sections first. Each is skipped entirely when empty, so there is never
                        // a heading with nothing under it.
                        if (localPodcasts.isNotEmpty()) {
                            item {
                                PodcastRowSection(
                                    title = stringResource(Res.string.favorite),
                                    podcasts = localPodcasts,
                                    navController = navController,
                                )
                            }
                        }
                        if (showLocal && savedAlbums.isNotEmpty()) {
                            item {
                                AlbumRowSection(
                                    title = stringResource(Res.string.favorite),
                                    albums = savedAlbums,
                                    navController = navController,
                                )
                            }
                        }
                        if (showLocal && recentAlbums.isNotEmpty()) {
                            item {
                                AlbumRowSection(
                                    title = stringResource(Res.string.recently_added),
                                    albums = recentAlbums,
                                    navController = navController,
                                )
                            }
                        }
                        items(shelves, key = { it.hashCode() }) { shelf ->
                            HomeItem(navController = navController, data = shelf)
                            Spacer(Modifier.padding(vertical = 8.dp))
                        }
                        if (videos.isNotEmpty()) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = videoShelf?.title.orEmpty(),
                                        style = typo().headlineMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    ChoiceChip(
                                        label = stringResource(Res.string.most_viewed),
                                        onClick = { mostViewed = !mostViewed },
                                        selected = mostViewed,
                                    )
                                }
                            }
                            items(videos, key = { it.videoId ?: it.title }) { video ->
                                NewVideoRow(
                                    video = video,
                                    modifier = Modifier.animateItem(),
                                    onClick = {
                                        val track = video.toTrack()
                                        viewModel.setQueueData(
                                            QueueData.Data(
                                                listTracks = arrayListOf(track),
                                                firstPlayedTrack = track,
                                                playlistId = "RDAMVM${video.videoId}",
                                                playlistName = video.title,
                                                playlistType = PlaylistType.RADIO,
                                                continuation = null,
                                            ),
                                        )
                                        viewModel.loadMediaItem(track, Config.SONG_CLICK)
                                    },
                                    onLongClick = { menuFor = video },
                                )
                            }
                        }
                        item { EndOfPage() }
                    }
            }
        }
    }
}

/** One new music video: its frame, title, artists and view count. */
@Composable
private fun NewVideoRow(
    video: Content,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .songClickable(onClick = onClick, onLongClick = onLongClick)
                .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = video.thumbnails.lastOrNull()?.url,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            placeholder = rememberHolderPainter(isVideo = true),
            error = rememberHolderPainter(isVideo = true),
            modifier = Modifier.width(128.dp).aspectRatio(16f / 9f).clip(SonoraShapes.Media),
        )
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp)) {
            Text(
                text = video.title,
                style = typo().titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text =
                    listOfNotNull(
                        video.artists.toListName().connectArtists().takeIf { it.isNotBlank() },
                        video.views?.takeIf { it.isNotBlank() }?.toShortViewCount(),
                    ).joinToString(" • "),
                style = typo().bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

/** The favourite podcasts shelf, drawn with the same card the browse shelves use. */
@Composable
private fun PodcastRowSection(
    title: String,
    podcasts: List<app.vanshajpahwa.domain.data.entities.PodcastsEntity>,
    navController: NavController,
) {
    Column(modifier = Modifier.padding(bottom = 8.dp)) {
        Text(
            text = title,
            style = typo().headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 15.dp, top = 8.dp, bottom = 8.dp),
        )
        LazyRow(contentPadding = PaddingValues(horizontal = 11.dp)) {
            items(podcasts, key = { it.podcastId }) { podcast ->
                Box(modifier = Modifier.padding(horizontal = 4.dp)) {
                    HomeItemContentPlaylist(
                        data = podcast,
                        onClick = {
                            navController.navigate(
                                app.vanshajpahwa.sonora.ui.navigation.destination.list.PodcastDestination(
                                    podcastId = podcast.podcastId,
                                ),
                            )
                        },
                    )
                }
            }
        }
    }
}

/**
 * A local album shelf, drawn with the same card the browse shelves use.
 *
 * AlbumEntity already satisfies HomeContentType through PlaylistType, so it goes straight into
 * HomeItemContentPlaylist and no album-specific card had to be written.
 */
@Composable
private fun AlbumRowSection(
    title: String,
    albums: List<app.vanshajpahwa.domain.data.entities.AlbumEntity>,
    navController: NavController,
) {
    Column(modifier = Modifier.padding(bottom = 8.dp)) {
        Text(
            text = title,
            style = typo().headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 15.dp, top = 8.dp, bottom = 8.dp),
        )
        LazyRow(contentPadding = PaddingValues(horizontal = 11.dp)) {
            items(albums, key = { it.browseId }) { album ->
                Box(modifier = Modifier.padding(horizontal = 4.dp)) {
                    HomeItemContentPlaylist(
                        data = album,
                        onClick = { navController.navigate(AlbumDestination(album.browseId)) },
                    )
                }
            }
        }
    }
}
