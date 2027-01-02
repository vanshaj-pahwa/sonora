package app.vanshajpahwa.sonora.ui.screen.library

import app.vanshajpahwa.sonora.ui.component.LocalSideBarInset
import app.vanshajpahwa.sonora.ui.component.underSideBar
import app.vanshajpahwa.sonora.resources.offline_nothing_saved
import app.vanshajpahwa.sonora.resources.flight_played_songs
import app.vanshajpahwa.sonora.resources.recently_played
import app.vanshajpahwa.sonora.ui.screen.flight.FlightTile
import app.vanshajpahwa.sonora.ui.navigation.destination.library.FlightDestination
import app.vanshajpahwa.sonora.resources.shuffle
import app.vanshajpahwa.sonora.resources.close
import app.vanshajpahwa.sonora.viewModel.UIEvent
import kotlinx.coroutines.flow.map
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.collectAsState
import app.vanshajpahwa.sonora.ui.component.QuietIconButton
import app.vanshajpahwa.sonora.ui.component.DetailActionRow
import app.vanshajpahwa.sonora.ui.component.DetailHeaderState
import app.vanshajpahwa.sonora.ui.component.DetailHeader
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import app.vanshajpahwa.sonora.resources.cancel
import app.vanshajpahwa.sonora.resources.n_selected
import app.vanshajpahwa.sonora.resources.remove_download
import app.vanshajpahwa.sonora.resources.select_all
import app.vanshajpahwa.sonora.ui.component.rememberSelectionState
import app.vanshajpahwa.sonora.ui.icon.Check
import app.vanshajpahwa.sonora.ui.icon.Delete
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Row
import app.vanshajpahwa.sonora.resources.duration_hours_minutes
import app.vanshajpahwa.sonora.resources.duration_minutes
import app.vanshajpahwa.sonora.resources.library_find_more_songs
import app.vanshajpahwa.sonora.ui.navigation.destination.search.SearchDestination
import app.vanshajpahwa.sonora.ui.component.ListControlsRow
import app.vanshajpahwa.sonora.ui.component.ListSort
import app.vanshajpahwa.sonora.ui.component.SongGridItem
import app.vanshajpahwa.sonora.resources.sort_date_added
import app.vanshajpahwa.sonora.resources.sort_date_liked
import app.vanshajpahwa.sonora.resources.sort_play_count
import app.vanshajpahwa.sonora.resources.title
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import app.vanshajpahwa.common.Config
import app.vanshajpahwa.domain.data.entities.ArtistEntity
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.mediaservice.handler.PlaylistType
import app.vanshajpahwa.domain.mediaservice.handler.QueueData
import app.vanshajpahwa.domain.utils.LocalResource
import app.vanshajpahwa.domain.utils.toArrayListTrack
import app.vanshajpahwa.domain.utils.toTrack
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.sonora.extension.bytesToMB
import app.vanshajpahwa.sonora.extension.getStringBlocking
import app.vanshajpahwa.sonora.ui.component.ArtistFullWidthItems
import app.vanshajpahwa.sonora.ui.component.EndOfPage
import app.vanshajpahwa.sonora.ui.component.GlassPageBody
import app.vanshajpahwa.sonora.ui.component.GlassPinnedBar
import app.vanshajpahwa.sonora.ui.component.rememberGlassTheme
import app.vanshajpahwa.sonora.expect.ui.rememberBackdrop
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.fillMaxSize
import app.vanshajpahwa.sonora.ui.component.NowPlayingBottomSheet
import app.vanshajpahwa.sonora.ui.component.PlaylistFullWidthItems
import app.vanshajpahwa.sonora.ui.component.RippleIconButton
import app.vanshajpahwa.sonora.ui.component.SongFullWidthItems
import app.vanshajpahwa.sonora.ui.icon.ArrowBackIosNew
import app.vanshajpahwa.sonora.ui.icon.Close
import app.vanshajpahwa.sonora.ui.icon.Search
import app.vanshajpahwa.sonora.ui.icon.Shuffle
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.navigation.destination.list.AlbumDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.ArtistDestination
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.AnalyticsViewModel
import androidx.compose.foundation.lazy.LazyRow
import app.vanshajpahwa.domain.data.entities.AlbumEntity
import app.vanshajpahwa.domain.data.entities.PlaylistEntity
import app.vanshajpahwa.sonora.ui.component.HomeItemContentPlaylist
import app.vanshajpahwa.sonora.ui.navigation.destination.list.PlaylistDestination
import app.vanshajpahwa.sonora.viewModel.DurationBackfill
import app.vanshajpahwa.sonora.viewModel.LibraryDynamicPlaylistViewModel
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import dev.chrisbanes.haze.rememberHazeState
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.ui.component.EmptyListState
import app.vanshajpahwa.sonora.ui.component.FindCapsuleButton
import app.vanshajpahwa.sonora.resources.empty_list_find_artists
import app.vanshajpahwa.sonora.resources.empty_list_find_songs
import app.vanshajpahwa.sonora.resources.albums_and_playlists
import app.vanshajpahwa.sonora.resources.empty_favorite
import app.vanshajpahwa.sonora.resources.empty_followed
import app.vanshajpahwa.sonora.resources.empty_most_played
import app.vanshajpahwa.sonora.resources.empty_downloaded
import app.vanshajpahwa.sonora.resources.empty_top_tracks
import app.vanshajpahwa.sonora.resources.empty_top_artists
import app.vanshajpahwa.sonora.resources.empty_top_albums
import app.vanshajpahwa.sonora.resources.n_album
import app.vanshajpahwa.sonora.resources.n_playlist
import app.vanshajpahwa.sonora.resources.n_song
import app.vanshajpahwa.sonora.resources.artists
import app.vanshajpahwa.sonora.resources.downloaded
import app.vanshajpahwa.sonora.resources.downloaded_offline_caption
import app.vanshajpahwa.sonora.resources.favorite
import app.vanshajpahwa.sonora.resources.followed
import app.vanshajpahwa.sonora.resources.lower_plays
import app.vanshajpahwa.sonora.resources.most_played
import app.vanshajpahwa.sonora.resources.no_results_found
import app.vanshajpahwa.sonora.resources.search
import app.vanshajpahwa.sonora.resources.seconds
import app.vanshajpahwa.sonora.resources.your_top_albums
import app.vanshajpahwa.sonora.resources.your_top_artists
import app.vanshajpahwa.sonora.resources.your_top_tracks
import app.vanshajpahwa.sonora.ui.component.SonoraTopBar
import app.vanshajpahwa.sonora.ui.component.PlainIconButton
import androidx.compose.foundation.background

@OptIn(ExperimentalHazeMaterialsApi::class)
@Composable
@ExperimentalMaterial3Api
fun LibraryDynamicPlaylistScreen(
    innerPadding: PaddingValues,
    navController: NavController,
    type: String,
    viewModel: LibraryDynamicPlaylistViewModel = koinViewModel(),
    analyticsViewModel: AnalyticsViewModel = koinViewModel(),
    sharedViewModel: SharedViewModel = koinInject(),
) {
    val nowPlayingVideoId by viewModel.nowPlayingVideoId.collectAsStateWithLifecycle()

    var chosenSong: SongEntity? by remember { mutableStateOf(null) }
    var showBottomSheet by rememberSaveable { mutableStateOf(false) }
    var showSearchBar by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    // Session-scoped on purpose: rememberSaveable survives rotation but resets on a fresh visit.
    // Making the choice durable would mean a new DataStoreManager key, which is a domain-interface
    // change and deserves its own step.
    var listSort by rememberSaveable { mutableStateOf(ListSort.Default) }
    var isGridLayout by rememberSaveable { mutableStateOf(false) }

    val favorite by viewModel.listFavoriteSong.collectAsStateWithLifecycle()
    val favoriteCollection by viewModel.listFavoriteCollection.collectAsStateWithLifecycle()
    var tempFavorite by remember { mutableStateOf(emptyList<SongEntity>()) }
    val followed by viewModel.listFollowedArtist.collectAsStateWithLifecycle()
    var tempFollowed by remember { mutableStateOf(emptyList<ArtistEntity>()) }
    val mostPlayed by viewModel.listMostPlayedSong.collectAsStateWithLifecycle()
    var tempMostPlayed by remember { mutableStateOf(emptyList<SongEntity>()) }
    val downloaded by viewModel.listDownloadedSong.collectAsStateWithLifecycle()
    var tempDownloaded by remember { mutableStateOf(emptyList<SongEntity>()) }
    val downloadedBytes by viewModel.downloadedBytes.collectAsStateWithLifecycle()
    // Only the Downloaded page selects: removing downloads is the one batch action these pages have.
    val selection = rememberSelectionState()
    val analyticsUIState by analyticsViewModel.analyticsUIState.collectAsStateWithLifecycle()
    var tempTopTracks by remember { mutableStateOf(analyticsUIState.topTracks.data ?: emptyList()) }
    var tempTopArtists by remember { mutableStateOf(analyticsUIState.topArtists.data ?: emptyList()) }
    var tempTopAlbums by remember { mutableStateOf(analyticsUIState.topAlbums.data ?: emptyList()) }
    val hazeState =
        rememberHazeState(
            blurEnabled = true,
        )
    val glassTheme = rememberGlassTheme(sharedViewModel)
    val pageBackdrop = rememberBackdrop(MaterialTheme.colorScheme.background)
    val listState = rememberLazyListState()

    LaunchedEffect(query) {
        Logger.w("LibraryDynamicPlaylistScreen", "Check query: $query")
        tempFavorite = favorite.filter { it.title.contains(query, ignoreCase = true) }
        Logger.w("LibraryDynamicPlaylistScreen", "Check tempFavorite: $tempFavorite")
        tempFollowed = followed.filter { it.name.contains(query, ignoreCase = true) }
        Logger.w("LibraryDynamicPlaylistScreen", "Check tempFollowed: $tempFollowed")
        tempMostPlayed = mostPlayed.filter { it.title.contains(query, ignoreCase = true) }
        Logger.w("LibraryDynamicPlaylistScreen", "Check tempMostPlayed: $tempMostPlayed")
        tempDownloaded = downloaded.filter { it.title.contains(query, ignoreCase = true) }
        Logger.w("LibraryDynamicPlaylistScreen", "Check tempDownloaded: $tempDownloaded")
        tempTopTracks =
            analyticsUIState.topTracks.data
                ?.filter { it.second.title.contains(query, ignoreCase = true) }
                ?: emptyList()
        Logger.w("LibraryDynamicPlaylistScreen", "Check tempTopTracks: $tempTopTracks")
        tempTopArtists =
            analyticsUIState.topArtists.data
                ?.filter { it.second.name.contains(query, ignoreCase = true) }
                ?: emptyList()
        Logger.w("LibraryDynamicPlaylistScreen", "Check tempTopArtists: $tempTopArtists")
        tempTopAlbums =
            analyticsUIState.topAlbums.data
                ?.filter { it.second.title.contains(query, ignoreCase = true) }
                ?: emptyList()
        Logger.w("LibraryDynamicPlaylistScreen", "Check tempTopAlbums: $tempTopAlbums")
    }

    val played by viewModel.playedSongs.collectAsStateWithLifecycle()
    val tempPlayed = remember(played, query) { played.filter { it.title.contains(query, ignoreCase = true) } }

    val pageType = LibraryDynamicPlaylistType.toType(type)
    // Rows ask for a missing length as they are shown, but the total at the top needs every one.
    val durations = koinInject<DurationBackfill>()
    LaunchedEffect(downloaded, pageType) {
        if (pageType == LibraryDynamicPlaylistType.Downloaded) {
            downloaded.filter { it.durationSeconds <= 0 }.forEach { durations.request(it.videoId) }
        }
    }
    val isSongType =
        pageType != LibraryDynamicPlaylistType.Followed &&
            pageType != LibraryDynamicPlaylistType.TopArtists &&
            pageType != LibraryDynamicPlaylistType.TopAlbums
    // Gates Play and Shuffle, which do nothing on an empty list and read as broken rather than
    // as empty. Counted off the unfiltered lists like the subtitle above, so a search matching
    // nothing does not strip the controls from a page that does have songs.
    val hasSongsToPlay =
        when (pageType) {
            LibraryDynamicPlaylistType.Favorite -> favorite.isNotEmpty()
            LibraryDynamicPlaylistType.MostPlayed -> mostPlayed.isNotEmpty()
            LibraryDynamicPlaylistType.Downloaded -> downloaded.isNotEmpty()
            LibraryDynamicPlaylistType.Played -> played.isNotEmpty()
            LibraryDynamicPlaylistType.TopTracks -> !analyticsUIState.topTracks.data.isNullOrEmpty()
            else -> false
        }
    // Counts always come from the unfiltered lists, so the subtitle keeps reporting the
    // library total while the user is typing in the search bar.
    val subtitle =
        when (pageType) {
            LibraryDynamicPlaylistType.Favorite -> {
                val albumCount = favoriteCollection.count { it is AlbumEntity }
                val playlistCount = favoriteCollection.count { it is PlaylistEntity }
                val songsPart = pluralStringResource(Res.plurals.n_song, favorite.size, favorite.size)
                val albumsPart = pluralStringResource(Res.plurals.n_album, albumCount, albumCount)
                val playlistsPart = pluralStringResource(Res.plurals.n_playlist, playlistCount, playlistCount)
                listOfNotNull(
                    songsPart.takeIf { favorite.isNotEmpty() },
                    totalDurationLabel(favorite),
                    albumsPart.takeIf { albumCount > 0 },
                    playlistsPart.takeIf { playlistCount > 0 },
                ).joinToString(" · ")
            }
            LibraryDynamicPlaylistType.MostPlayed ->
                listOfNotNull(
                    pluralStringResource(Res.plurals.n_song, mostPlayed.size, mostPlayed.size),
                    totalDurationLabel(mostPlayed),
                ).joinToString(" · ")
            LibraryDynamicPlaylistType.Played ->
                listOfNotNull(
                    pluralStringResource(Res.plurals.n_song, played.size, played.size),
                    totalDurationLabel(played),
                ).joinToString(" · ")
            LibraryDynamicPlaylistType.Downloaded ->
                listOfNotNull(
                    pluralStringResource(Res.plurals.n_song, downloaded.size, downloaded.size),
                    totalDurationLabel(downloaded),
                    downloadedBytes?.takeIf { downloaded.isNotEmpty() }?.let { "${it.bytesToMB()} MB" },
                ).joinToString(" · ")
            LibraryDynamicPlaylistType.Followed ->
                "${followed.size} ${stringResource(Res.string.artists)}"
            else -> null
        }
    val headerState = remember(listState) { DetailHeaderState { listState.firstVisibleItemIndex > 2 } }
    // The big Play is in the third item of the list, after the two spacers.
    val headerVisible by remember {
        derivedStateOf { headerState.playReached }
    }
    // A queue started here carries no id, so the page knows its own queue by the name it gave it.
    val pageQueueName =
        if (pageType == LibraryDynamicPlaylistType.TopTracks) {
            stringResource(Res.string.your_top_tracks)
        } else {
            stringResource(pageType.name())
        }
    val queueData by sharedViewModel.getQueueDataState().collectAsStateWithLifecycle()
    val isPlayerPlaying by remember(sharedViewModel) {
        sharedViewModel.controllerState.map { it.isPlaying }
    }.collectAsState(initial = false)
    val isThisQueue = queueData?.data?.playlistName == pageQueueName && queueData?.data?.playlistId == null
    val showPause = isThisQueue && isPlayerPlaying
    val playTopTracks: (Boolean) -> Unit = { shuffled ->
        val data = analyticsUIState.topTracks.data
        if (!data.isNullOrEmpty()) {
            val songs = (if (shuffled) data.shuffled() else data).map { it.second }
            val first = songs.first()
            sharedViewModel.setQueueData(
                QueueData.Data(
                    listTracks = songs.toArrayListTrack(),
                    firstPlayedTrack = first.toTrack(),
                    playlistId = null,
                    playlistName = pageQueueName,
                    playlistType = PlaylistType.RADIO,
                    continuation = null,
                ),
            )
            sharedViewModel.loadMediaItem(first.toTrack(), Config.PLAYLIST_CLICK, 0)
        }
    }
    val onPlayPage: () -> Unit = {
        when {
            isThisQueue -> sharedViewModel.onUIEvent(UIEvent.PlayPause)
            pageType == LibraryDynamicPlaylistType.TopTracks -> playTopTracks(false)
            else -> viewModel.playAll(pageType)
        }
    }
    val onShufflePage: () -> Unit = {
        if (pageType == LibraryDynamicPlaylistType.TopTracks) playTopTracks(true) else viewModel.shuffle(pageType)
    }

    GlassPageBody(glassTheme, pageBackdrop, Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.hazeSource(hazeState),
            contentPadding = innerPadding,
        ) {
            item {
                Spacer(Modifier.height(if (isSongType) 56.dp else 64.dp))
            }
            item {
                AnimatedVisibility(showSearchBar) {
                    Spacer(Modifier.height(55.dp))
                }
            }
            if (isSongType) {
                item(key = "page_top") {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(pageType.name()),
                            style = typo().titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
                        )
                        if (!subtitle.isNullOrEmpty()) {
                            Text(
                                text = subtitle,
                                style = typo().bodySmall,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
                            )
                        }
                        if (pageType == LibraryDynamicPlaylistType.Downloaded) {
                            FlightTile(
                                glass = glassTheme,
                                onClick = { navController.navigate(FlightDestination) { launchSingleTop = true } },
                                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
                            )
                        }
                        // No download here: Downloaded is already on the device, and the other
                        // lists have no download of their own.
                        DetailActionRow(
                            isPlaying = showPause,
                            onPlayPause = onPlayPage,
                            playModifier = headerState.playModifier,
                            playEnabled = hasSongsToPlay,
                        ) {
                            QuietIconButton(
                                icon = SonoraIcons.Shuffle,
                                contentDescription = stringResource(Res.string.shuffle),
                                onClick = onShufflePage,
                                enabled = hasSongsToPlay,
                            )
                            Spacer(Modifier.weight(1f))
                            QuietIconButton(
                                icon = if (showSearchBar) SonoraIcons.Close else SonoraIcons.Search,
                                contentDescription = stringResource(if (showSearchBar) Res.string.close else Res.string.search),
                                onClick = { showSearchBar = !showSearchBar },
                            )
                        }
                    }
                }
            }
            val type = LibraryDynamicPlaylistType.toType(type)
            // A page with nothing in it used to render as a bare gap under a "0 tracks" header, which
            // reads as a failure rather than an empty shelf. Each type says what would fill it, and a
            // search that matches nothing says so instead of claiming the library is empty.
            val isEmpty =
                when (type) {
                    LibraryDynamicPlaylistType.Favorite -> favorite.isEmpty() && favoriteCollection.isEmpty()
                    LibraryDynamicPlaylistType.Followed -> followed.isEmpty()
                    LibraryDynamicPlaylistType.MostPlayed -> mostPlayed.isEmpty()
                    LibraryDynamicPlaylistType.Downloaded -> downloaded.isEmpty()
                    LibraryDynamicPlaylistType.Played -> played.isEmpty()
                    LibraryDynamicPlaylistType.TopTracks -> analyticsUIState.topTracks.data.isNullOrEmpty()
                    LibraryDynamicPlaylistType.TopArtists -> analyticsUIState.topArtists.data.isNullOrEmpty()
                    LibraryDynamicPlaylistType.TopAlbums -> analyticsUIState.topAlbums.data.isNullOrEmpty()
                }
            val isSearchingWithNoHits =
                showSearchBar && query.isNotEmpty() &&
                    when (type) {
                        LibraryDynamicPlaylistType.Favorite -> tempFavorite.isEmpty() && favoriteCollection.isEmpty()
                        LibraryDynamicPlaylistType.Followed -> tempFollowed.isEmpty()
                        LibraryDynamicPlaylistType.MostPlayed -> tempMostPlayed.isEmpty()
                        LibraryDynamicPlaylistType.Downloaded -> tempDownloaded.isEmpty()
                        LibraryDynamicPlaylistType.Played -> tempPlayed.isEmpty()
                        LibraryDynamicPlaylistType.TopTracks -> tempTopTracks.isEmpty()
                        LibraryDynamicPlaylistType.TopArtists -> tempTopArtists.isEmpty()
                        LibraryDynamicPlaylistType.TopAlbums -> tempTopAlbums.isEmpty()
                    }
            if (isEmpty || isSearchingWithNoHits) {
                item {
                    val searching = isSearchingWithNoHits && !isEmpty
                    // The lists the user fills by hand get the way to fill them. The rest fill
                    // from listening, so there is nothing to send the user off to do.
                    val findLabel =
                        when (type) {
                            LibraryDynamicPlaylistType.Favorite,
                            LibraryDynamicPlaylistType.Downloaded,
                            -> Res.string.empty_list_find_songs
                            LibraryDynamicPlaylistType.Followed -> Res.string.empty_list_find_artists
                            else -> null
                        }
                    EmptyListState(
                        message =
                            if (searching) {
                                stringResource(Res.string.no_results_found)
                            } else {
                                stringResource(type.emptyMessage())
                            },
                        actionLabel = if (searching) null else findLabel?.let { stringResource(it) },
                        glass = glassTheme,
                        onAction = {
                            navController.navigate(SearchDestination) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    )
                }
            } else if (type == LibraryDynamicPlaylistType.Followed) {
                items(
                    if (query.isNotEmpty() && showSearchBar) {
                        tempFollowed
                    } else {
                        followed
                    },
                    key = { it.channelId },
                ) { artist ->
                    ArtistFullWidthItems(
                        artist,
                        onClickListener = {
                            navController.navigate(
                                ArtistDestination(
                                    channelId = artist.channelId,
                                ),
                            )
                        },
                    )
                }
            } else if (type == LibraryDynamicPlaylistType.TopArtists) {
                when (analyticsUIState.topArtists) {
                    is LocalResource.Success if (!analyticsUIState.topArtists.data.isNullOrEmpty()) -> {
                        val data = analyticsUIState.topArtists.data ?: emptyList()
                        items(
                            if (query.isNotEmpty() && showSearchBar) {
                                tempTopArtists
                            } else {
                                data
                            },
                            key = { it.first.hashCode() },
                        ) { artist ->
                            ArtistFullWidthItems(
                                artist.second,
                                rightView = {
                                    Box(Modifier.padding(horizontal = 8.dp)) {
                                        Text(
                                            text = "${artist.first.playCount} ${stringResource(Res.string.lower_plays)}",
                                            style = typo().bodySmall,
                                        )
                                    }
                                },
                                onClickListener = {
                                    navController.navigate(
                                        ArtistDestination(
                                            channelId = artist.second.channelId,
                                        ),
                                    )
                                },
                            )
                        }
                    }

                    else -> {}
                }
            } else if (type == LibraryDynamicPlaylistType.TopAlbums) {
                when (analyticsUIState.topAlbums) {
                    is LocalResource.Success if (!analyticsUIState.topAlbums.data.isNullOrEmpty()) -> {
                        val data = analyticsUIState.topAlbums.data ?: emptyList()
                        items(
                            if (query.isNotEmpty() && showSearchBar) {
                                tempTopAlbums
                            } else {
                                data
                            },
                            key = { it.first.hashCode() },
                        ) { album ->
                            PlaylistFullWidthItems(
                                album.second,
                                rightView = {
                                    Box(Modifier.padding(horizontal = 8.dp)) {
                                        Text(
                                            text = "${album.first.playCount} ${stringResource(Res.string.lower_plays)}",
                                            style = typo().bodySmall,
                                        )
                                    }
                                },
                                onClickListener = {
                                    navController.navigate(
                                        AlbumDestination(
                                            browseId = album.second.browseId,
                                        ),
                                    )
                                },
                            )
                        }
                    }

                    else -> {}
                }
            } else if (type == LibraryDynamicPlaylistType.TopTracks) {
                when (analyticsUIState.topTracks) {
                    is LocalResource.Success if (!analyticsUIState.topTracks.data.isNullOrEmpty()) -> {
                        val data = analyticsUIState.topTracks.data ?: emptyList()
                        items(
                            if (query.isNotEmpty() && showSearchBar) {
                                tempTopTracks
                            } else {
                                data
                            },
                            key = { it.hashCode() },
                        ) { song ->
                            SongFullWidthItems(
                                songEntity = song.second,
                                isPlaying = song.second.videoId == nowPlayingVideoId,
                                showDuration = true,
                                modifier = Modifier.fillMaxWidth(),
                                onMoreClickListener = {
                                    chosenSong = song.second
                                    showBottomSheet = true
                                },
                                onClickListener = { videoId ->
                                    val targetList = data.map { it.second }
                                    val playTrack = song.second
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
                                        arrayListOf(song.second.toTrack()),
                                    )
                                },
                                rightView = {
                                    Column(
                                        modifier = Modifier.wrapContentWidth(),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(
                                            text = "${song.first.totalListeningTime} ${stringResource(Res.string.seconds)}",
                                            style = typo().bodySmall,
                                        )
                                        Text(
                                            text = "${song.first.playCount} ${stringResource(Res.string.lower_plays)}",
                                            style = typo().bodySmall,
                                        )
                                    }
                                },
                            )
                        }
                    }

                    else -> {}
                }
            } else {
                val songs =
                    when (type) {
                        LibraryDynamicPlaylistType.Downloaded -> {
                            if (query.isNotEmpty() && showSearchBar) {
                                tempDownloaded
                            } else {
                                downloaded
                            }
                        }

                        LibraryDynamicPlaylistType.Played -> {
                            if (query.isNotEmpty() && showSearchBar) {
                                tempPlayed
                            } else {
                                played
                            }
                        }

                        LibraryDynamicPlaylistType.Favorite -> {
                            if (query.isNotEmpty() && showSearchBar) {
                                tempFavorite
                            } else {
                                favorite
                            }
                        }

                        LibraryDynamicPlaylistType.MostPlayed -> {
                            if (query.isNotEmpty() && showSearchBar) {
                                tempMostPlayed
                            } else {
                                mostPlayed
                            }
                        }
                    }
                // Default keeps whatever order the page already means: play count for Most Played,
                // recency for Downloaded. Sorting is an override, not a replacement for that meaning.
                val sorted =
                    when (listSort) {
                        ListSort.Default -> songs
                        ListSort.Title -> songs.sortedBy { it.title.lowercase() }
                        ListSort.Artist ->
                            songs.sortedBy {
                                it.artistName?.firstOrNull()?.lowercase().orEmpty()
                            }
                    }
                if (type == LibraryDynamicPlaylistType.Favorite && favoriteCollection.isNotEmpty()) {
                    item {
                        Column(modifier = Modifier.padding(bottom = 8.dp)) {
                            Text(
                                text = stringResource(Res.string.albums_and_playlists),
                                style = typo().labelMedium,
                                modifier = Modifier.padding(start = 15.dp, top = 8.dp, bottom = 8.dp),
                            )
                            LazyRow(contentPadding = PaddingValues(horizontal = 11.dp)) {
                                items(
                                    favoriteCollection,
                                    key = { item ->
                                        when (item) {
                                            is AlbumEntity -> item.browseId
                                            is PlaylistEntity -> item.id
                                            else -> item.hashCode()
                                        }
                                    },
                                ) { item ->
                                    Box(modifier = Modifier.padding(horizontal = 4.dp)) {
                                        when (item) {
                                            is AlbumEntity ->
                                                HomeItemContentPlaylist(
                                                    data = item,
                                                    onClick = {
                                                        navController.navigate(AlbumDestination(item.browseId))
                                                    },
                                                )
                                            is PlaylistEntity ->
                                                HomeItemContentPlaylist(
                                                    data = item,
                                                    onClick = {
                                                        navController.navigate(PlaylistDestination(item.id))
                                                    },
                                                )
                                            else -> {}
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (sorted.isNotEmpty()) {
                    item {
                        ListControlsRow(
                            sort = listSort,
                            onSortChange = { listSort = it },
                            isGrid = isGridLayout,
                            onToggleLayout = { isGridLayout = !isGridLayout },
                            // Names the order the page actually arrives in. One shared "Custom order" told
                            // the reader nothing and was untrue on a page whose whole purpose is a ranking.
                            defaultSortLabel =
                                stringResource(
                                    when (type) {
                                        LibraryDynamicPlaylistType.MostPlayed,
                                        LibraryDynamicPlaylistType.TopTracks,
                                        -> Res.string.sort_play_count
                                        LibraryDynamicPlaylistType.Favorite -> Res.string.sort_date_liked
                                        LibraryDynamicPlaylistType.Played -> Res.string.recently_played
                                        else -> Res.string.sort_date_added
                                    },
                                ),
                            titleLabel = stringResource(Res.string.title),
                            artistLabel = stringResource(Res.string.artists),
                        )
                    }
                }
                if (isGridLayout) {
                    // Chunked into pairs inside the existing LazyColumn rather than swapping in a
                    // LazyVerticalGrid: the column already carries the search spacer, empty state and
                    // end-of-page credit, and a second scrolling container would have to reproduce
                    // all three.
                    items(
                        sorted.chunked(2),
                        key = { pair -> pair.first().videoId },
                    ) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            pair.forEach { song ->
                                SongGridItem(
                                    song = song,
                                    isPlaying = song.videoId == nowPlayingVideoId,
                                    onClick = { viewModel.playSong(song.videoId, type = type) },
                                    onLongClick = {
                                        chosenSong = song
                                        showBottomSheet = true
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            // Keeps a lone trailing tile at half width instead of stretching it.
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                } else {
                items(
                    sorted,
                    // The song's own id: a hash of the row changes with its play count, which
                    // would rebuild the row, and two rows can share a hash.
                    key = { it.videoId },
                    contentType = { "song" },
                ) { song ->
                    SongFullWidthItems(
                        songEntity = song,
                        isPlaying = song.videoId == nowPlayingVideoId,
                        showDuration = true,
                        modifier = Modifier.fillMaxWidth(),
                        onMoreClickListener = {
                            chosenSong = song
                            showBottomSheet = true
                        },
                        onClickListener = { videoId ->
                            viewModel.playSong(videoId, type = type)
                        },
                        onAddToQueue = {
                            sharedViewModel.addListToQueue(
                                arrayListOf(song.toTrack()),
                            )
                        },
                        selectionActive = selection.isActive,
                        selected = selection.isSelected(song.videoId),
                        onLongClick =
                            if (pageType == LibraryDynamicPlaylistType.Downloaded) {
                                { selection.toggle(it) }
                            } else {
                                null
                            },
                        showDownloadBadge = type != LibraryDynamicPlaylistType.Downloaded,
                    )
                }
                }
                // A short list leaves most of the page empty, and Search is where more songs come from.
                if (sorted.size < FIND_MORE_BELOW && !(query.isNotEmpty() && showSearchBar)) {
                    item {
                        FindMoreSongsButton(
                            glassTheme = glassTheme,
                            caption =
                                if (pageType == LibraryDynamicPlaylistType.Downloaded) {
                                    stringResource(Res.string.downloaded_offline_caption)
                                } else {
                                    null
                                },
                            onClick = {
                                navController.navigate(SearchDestination) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                        )
                    }
                }
            }
            item {
                EndOfPage()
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
            song = chosenSong ?: return,
        )
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box {
            if (isSongType) {
                DetailHeader(
                    title = stringResource(pageType.name()),
                    state = headerState,
                    // The search bar and the selection bar take the place of the header.
                    visible = { headerVisible && !showSearchBar && !selection.isActive },
                    isPlaying = showPause,
                    onPlay = onPlayPage,
                    onBack = { navController.navigateUp() },
                    color = Color.Unspecified,
                    backdrop = pageBackdrop.takeIf { glassTheme },
                    overPhoto = false,
                    playEnabled = hasSongsToPlay,
                )
            } else {
                GlassPinnedBar(
                    backdrop = pageBackdrop.takeIf { glassTheme },
                    visible = { listState.canScrollBackward },
                    modifier = Modifier.matchParentSize(),
                )
                SonoraTopBar(
                    title = {
                        Column {
                            Text(
                                text =
                                    stringResource(
                                        pageType.name(),
                                    ),
                                style = typo().titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (subtitle != null) {
                                Text(
                                    text = subtitle,
                                    style = typo().bodySmall,
                                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    },
                    navigation = {
                        Box(Modifier.padding(horizontal = 5.dp)) {
                            RippleIconButton(
                                SonoraIcons.ArrowBackIosNew,
                                Modifier
                                    .size(32.dp),
                                true,
                                tint = MaterialTheme.colorScheme.onBackground,
                            ) {
                                navController.navigateUp()
                            }
                        }
                    },
                    actions = {
                        Box(Modifier.padding(horizontal = 5.dp)) {
                            RippleIconButton(
                                if (showSearchBar) SonoraIcons.Close else SonoraIcons.Search,
                                Modifier
                                    .size(32.dp),
                                true,
                                tint = MaterialTheme.colorScheme.onBackground,
                            ) {
                                showSearchBar = !showSearchBar
                            }
                        }
                    },
                    modifier =
                        if (glassTheme) {
                            Modifier
                        } else {
                            Modifier
                                .underSideBar()
                                .hazeEffect(hazeState, style = HazeMaterials.ultraThin()) {
                                    blurEnabled = true
                                }.padding(start = LocalSideBarInset.current)
                        },
                )
            }
            // Drawn over the normal bar while rows are selected, so the count is the topmost thing.
            androidx.compose.animation.AnimatedVisibility(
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
                    modifier = Modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh),
                    navigation = {
                        PlainIconButton(
                            onClick = { selection.clear() },
                            contentDescription = stringResource(Res.string.cancel),
                        ) {
                            Icon(SonoraIcons.Close, contentDescription = null)
                        }
                    },
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    actions = {
                        PlainIconButton(
                            onClick = { selection.selectAll(downloaded.map { it.videoId }) },
                            contentDescription = stringResource(Res.string.select_all),
                        ) {
                            Icon(SonoraIcons.Check, contentDescription = null)
                        }
                        PlainIconButton(
                            onClick = {
                                viewModel.removeDownloads(selection.selected.toList())
                                selection.clear()
                            },
                            contentDescription = stringResource(Res.string.remove_download),
                        ) {
                            Icon(SonoraIcons.Delete, contentDescription = null)
                        }
                    },
                )
            }
        }
        androidx.compose.animation.AnimatedVisibility(visible = showSearchBar) {
            SearchBar(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(45.dp)
                        .padding(horizontal = 12.dp),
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
                                    style = typo().bodySmall,
                                )
                            },
                            leadingIcon = { Icon(SonoraIcons.Search, contentDescription = null) },
                        )
                    }
                },
                expanded = false,
                onExpandedChange = {},
                windowInsets = WindowInsets(0, 0, 0, 0),
            ) {
            }
        }
    }
}

sealed class LibraryDynamicPlaylistType {
    data object Favorite : LibraryDynamicPlaylistType()

    data object Followed : LibraryDynamicPlaylistType()

    data object MostPlayed : LibraryDynamicPlaylistType()

    data object Downloaded : LibraryDynamicPlaylistType()

    /** Songs kept in full from playing them. */
    data object Played : LibraryDynamicPlaylistType()

    data object TopTracks : LibraryDynamicPlaylistType()

    data object TopArtists : LibraryDynamicPlaylistType()

    data object TopAlbums : LibraryDynamicPlaylistType()

    fun name(): StringResource =
        when (this) {
            Favorite -> Res.string.favorite
            Followed -> Res.string.followed
            MostPlayed -> Res.string.most_played
            Downloaded -> Res.string.downloaded
            Played -> Res.string.flight_played_songs
            TopAlbums -> Res.string.your_top_albums
            TopArtists -> Res.string.your_top_artists
            TopTracks -> Res.string.your_top_tracks
        }

    /** What would fill this page, said in the page's own terms rather than one generic line. */
    fun emptyMessage(): StringResource =
        when (this) {
            Favorite -> Res.string.empty_favorite
            Followed -> Res.string.empty_followed
            MostPlayed -> Res.string.empty_most_played
            Downloaded -> Res.string.empty_downloaded
            Played -> Res.string.offline_nothing_saved
            TopAlbums -> Res.string.empty_top_albums
            TopArtists -> Res.string.empty_top_artists
            TopTracks -> Res.string.empty_top_tracks
        }

    // For serialization and navigation
    fun toStringParams(): String =
        when (this) {
            Favorite -> "favorite"
            Followed -> "followed"
            MostPlayed -> "most_played"
            Downloaded -> "downloaded"
            Played -> "played"
            TopAlbums -> "top_albums"
            TopArtists -> "top_artists"
            TopTracks -> "top_tracks"
        }

    companion object {
        fun toType(input: String): LibraryDynamicPlaylistType =
            when (input) {
                "favorite" -> Favorite
                "followed" -> Followed
                "most_played" -> MostPlayed
                "downloaded" -> Downloaded
                "played" -> Played
                "top_albums" -> TopAlbums
                "top_artists" -> TopArtists
                "top_tracks" -> TopTracks
                else -> throw IllegalArgumentException("Unknown type: $this")
            }
    }
}

// Below this many songs the list gets a way to find more under it.
private const val FIND_MORE_BELOW = 8

/** "4 hr 12 min" or "38 min" for the songs' combined length, or null when none of them has one. */
@Composable
private fun totalDurationLabel(songs: List<SongEntity>): String? {
    val totalSeconds = songs.sumOf { it.durationSeconds.coerceAtLeast(0) }
    if (totalSeconds <= 0) return null
    val totalMinutes = (totalSeconds + 30) / 60
    return if (totalMinutes >= 60) {
        stringResource(Res.string.duration_hours_minutes, totalMinutes / 60, totalMinutes % 60)
    } else {
        stringResource(Res.string.duration_minutes, totalMinutes.coerceAtLeast(1))
    }
}

@Composable
private fun FindMoreSongsButton(
    glassTheme: Boolean,
    // One muted line above the button; null leaves the button alone.
    caption: String? = null,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (caption != null) {
            Text(
                text = caption,
                style = typo().bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Spacer(Modifier.height(12.dp))
        }
        FindCapsuleButton(
            label = stringResource(Res.string.library_find_more_songs),
            glass = glassTheme,
            onClick = onClick,
        )
    }
}
