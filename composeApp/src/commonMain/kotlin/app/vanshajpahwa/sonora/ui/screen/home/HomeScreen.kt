package app.vanshajpahwa.sonora.ui.screen.home

import app.vanshajpahwa.sonora.ui.component.pinnedBarBackground
import app.vanshajpahwa.sonora.ui.component.MainButton
import app.vanshajpahwa.sonora.ui.component.SonoraButtonSize
import app.vanshajpahwa.sonora.ui.component.ArtworkColors
import kotlinx.coroutines.flow.first
import androidx.compose.runtime.produceState
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.resources.glass_back_off
import app.vanshajpahwa.sonora.resources.glass_back_title
import app.vanshajpahwa.sonora.resources.glass_promo_title
import app.vanshajpahwa.sonora.resources.undo
import app.vanshajpahwa.sonora.resources.glass_promo_on
import app.vanshajpahwa.sonora.ui.component.AppSnackbarMessage
import app.vanshajpahwa.sonora.ui.component.AppSnackbar
import app.vanshajpahwa.sonora.ui.component.GlassPromoStrip
import app.vanshajpahwa.sonora.ui.component.ConnectionBanner
import app.vanshajpahwa.sonora.viewModel.RemoteFeedHealth
import app.vanshajpahwa.sonora.viewModel.ConnectionStatus
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.snapping.SnapLayoutInfoProvider
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.kmpalette.loader.rememberNetworkLoader
import com.kmpalette.rememberDominantColorState
import app.vanshajpahwa.common.Config
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.data.model.home.HomeItem
import app.vanshajpahwa.domain.data.model.mood.Mood
import app.vanshajpahwa.domain.extension.now
import app.vanshajpahwa.domain.mediaservice.handler.PlaylistType
import app.vanshajpahwa.domain.mediaservice.handler.QueueData
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.domain.utils.toSongEntity
import app.vanshajpahwa.domain.utils.toTrack
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.sonora.ui.component.rememberHolderPainter
import app.vanshajpahwa.sonora.extension.barExpandedFlow
import app.vanshajpahwa.sonora.extension.angledGradientBackground
import app.vanshajpahwa.sonora.extension.artworkScrimBrush
import app.vanshajpahwa.sonora.extension.rgbFactor
import app.vanshajpahwa.sonora.ui.component.CenterLoadingBox
import app.vanshajpahwa.sonora.expect.ui.rememberBackdrop
import app.vanshajpahwa.sonora.expect.ui.layerBackdrop
import app.vanshajpahwa.sonora.ui.component.ArtworkGlow
import app.vanshajpahwa.sonora.ui.component.ArtworkGlowBackground
import app.vanshajpahwa.sonora.ui.component.GlassTopBarSurface
import app.vanshajpahwa.sonora.ui.component.glassPanelBackground
import app.vanshajpahwa.sonora.ui.component.rememberGlassTheme
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.takeOrElse
import app.vanshajpahwa.sonora.ui.component.HomeGutter
import app.vanshajpahwa.sonora.ui.component.HomeArtistBubble
import app.vanshajpahwa.sonora.ui.component.HomeFolderTile
import app.vanshajpahwa.sonora.ui.component.HomeCollageCard
import app.vanshajpahwa.sonora.ui.component.HomeResumeCard
import app.vanshajpahwa.sonora.ui.component.HomeSectionHeader
import app.vanshajpahwa.sonora.ui.component.HomeShortcutTile
import app.vanshajpahwa.sonora.ui.component.HomeTrackCard
import app.vanshajpahwa.sonora.ui.component.HomeTripletRow
import app.vanshajpahwa.sonora.ui.component.SpeedDialDiceTile
import app.vanshajpahwa.sonora.ui.component.SpeedDialGrid
import app.vanshajpahwa.sonora.ui.component.SpeedDialHeader
import app.vanshajpahwa.sonora.ui.component.SpeedDialTile
import app.vanshajpahwa.sonora.ui.component.Choice
import app.vanshajpahwa.sonora.ui.component.ChoiceChipRow
import app.vanshajpahwa.sonora.ui.component.EndOfPage
import app.vanshajpahwa.sonora.ui.component.HomeItem
import app.vanshajpahwa.sonora.ui.component.HomeShimmer
import app.vanshajpahwa.sonora.ui.component.ErrorState
import app.vanshajpahwa.sonora.ui.component.OfflineCard
import app.vanshajpahwa.sonora.ui.component.SkeletonShelf
import app.vanshajpahwa.sonora.ui.component.NowPlayingBottomSheet
import app.vanshajpahwa.sonora.ui.component.QuickPicksItem
import app.vanshajpahwa.sonora.ui.component.RippleIconButton
import app.vanshajpahwa.sonora.ui.icon.History
import app.vanshajpahwa.sonora.ui.icon.Close
import app.vanshajpahwa.sonora.ui.icon.DownloadForOffline
import app.vanshajpahwa.sonora.ui.icon.Barbell
import app.vanshajpahwa.sonora.ui.icon.CloudRain
import app.vanshajpahwa.sonora.ui.icon.Confetti
import app.vanshajpahwa.sonora.ui.icon.DirectionsCar
import app.vanshajpahwa.sonora.ui.icon.Favorite
import app.vanshajpahwa.sonora.ui.icon.FavoriteBorder
import app.vanshajpahwa.sonora.ui.icon.Leaf
import app.vanshajpahwa.sonora.ui.icon.Lightning
import app.vanshajpahwa.sonora.ui.icon.Moon
import app.vanshajpahwa.sonora.ui.icon.Smiley
import app.vanshajpahwa.sonora.ui.icon.Target
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.navigation.destination.home.HomeDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.home.MoodDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.home.RecentlySongsDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.home.SettingsDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.library.LibraryDynamicPlaylistDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.AlbumDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.ArtistDestination
import app.vanshajpahwa.sonora.ui.screen.library.LibraryDynamicPlaylistType
import app.vanshajpahwa.sonora.ui.navigation.destination.list.MoreLikeDestination
import app.vanshajpahwa.sonora.ui.component.SignInIntro
import app.vanshajpahwa.sonora.ui.navigation.destination.home.LocalFilesDestination
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.HomeLocalSection
import app.vanshajpahwa.sonora.viewModel.HomeViewModel
import app.vanshajpahwa.sonora.viewModel.HomeViewModel.Companion.HOME_PARAMS_COMMUTE
import app.vanshajpahwa.sonora.viewModel.HomeViewModel.Companion.HOME_PARAMS_ENERGIZE
import app.vanshajpahwa.sonora.viewModel.HomeViewModel.Companion.HOME_PARAMS_FEEL_GOOD
import app.vanshajpahwa.sonora.viewModel.HomeViewModel.Companion.HOME_PARAMS_FOCUS
import app.vanshajpahwa.sonora.viewModel.HomeViewModel.Companion.HOME_PARAMS_PARTY
import app.vanshajpahwa.sonora.viewModel.HomeViewModel.Companion.HOME_PARAMS_RELAX
import app.vanshajpahwa.sonora.viewModel.HomeViewModel.Companion.HOME_PARAMS_ROMANCE
import app.vanshajpahwa.sonora.viewModel.HomeViewModel.Companion.HOME_PARAMS_SAD
import app.vanshajpahwa.sonora.viewModel.HomeViewModel.Companion.HOME_PARAMS_SLEEP
import app.vanshajpahwa.sonora.viewModel.HomeViewModel.Companion.HOME_PARAMS_WORKOUT
import app.vanshajpahwa.sonora.viewModel.ListState
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import app.vanshajpahwa.sonora.expect.ui.UpdateInstallState
import app.vanshajpahwa.sonora.resources.update_banner_new_in
import app.vanshajpahwa.sonora.resources.update_banner_title
import app.vanshajpahwa.sonora.resources.update_banner_version
import app.vanshajpahwa.sonora.resources.update_strip_body_latest
import app.vanshajpahwa.sonora.resources.update_strip_body_older
import app.vanshajpahwa.sonora.resources.update_strip_title_latest
import app.vanshajpahwa.sonora.resources.update_strip_title_older
import app.vanshajpahwa.sonora.ui.component.LocalUpdateInstaller
import app.vanshajpahwa.sonora.ui.component.UpdateBanner
import app.vanshajpahwa.sonora.ui.component.UpdateNotesSheet
import app.vanshajpahwa.sonora.ui.component.UpdateStrip
import app.vanshajpahwa.sonora.ui.component.startUpdate
import app.vanshajpahwa.sonora.utils.HomeUpdatePrompt
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.rememberHazeState
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.http.Url
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.all
import app.vanshajpahwa.sonora.resources.app_name
import app.vanshajpahwa.sonora.resources.cancel
import app.vanshajpahwa.sonora.resources.commute
import app.vanshajpahwa.sonora.resources.energize
import app.vanshajpahwa.sonora.resources.feel_good
import app.vanshajpahwa.sonora.resources.focus
import app.vanshajpahwa.sonora.resources.go_to_log_in_page
import app.vanshajpahwa.sonora.resources.hide
import app.vanshajpahwa.sonora.resources.your_top_artists
import app.vanshajpahwa.sonora.resources.n_play
import app.vanshajpahwa.sonora.resources.n_song
import org.jetbrains.compose.resources.pluralStringResource
import app.vanshajpahwa.sonora.resources.local_files_subtitle
import app.vanshajpahwa.sonora.resources.local_files
import app.vanshajpahwa.sonora.resources.more_like
import app.vanshajpahwa.sonora.resources.greeting_with_name
import app.vanshajpahwa.sonora.resources.late_night
import app.vanshajpahwa.sonora.resources.good_evening
import app.vanshajpahwa.sonora.resources.good_afternoon
import app.vanshajpahwa.sonora.resources.good_morning
import app.vanshajpahwa.sonora.resources.recently
import app.vanshajpahwa.sonora.resources.recently_played
import app.vanshajpahwa.sonora.resources.downloaded
import app.vanshajpahwa.sonora.resources.favorite
import app.vanshajpahwa.sonora.resources.discover
import app.vanshajpahwa.sonora.resources.see_all
import app.vanshajpahwa.sonora.resources.speed_dial
import app.vanshajpahwa.sonora.resources.shuffle
import app.vanshajpahwa.sonora.resources.let_s_pick_a_playlist_for_you
import app.vanshajpahwa.sonora.resources.let_s_start_with_a_radio
import app.vanshajpahwa.sonora.resources.party
import app.vanshajpahwa.sonora.resources.quick_picks
import app.vanshajpahwa.sonora.resources.relax
import app.vanshajpahwa.sonora.resources.romance
import app.vanshajpahwa.sonora.resources.sad
import app.vanshajpahwa.sonora.resources.sleep
import app.vanshajpahwa.sonora.resources.welcome_back
import app.vanshajpahwa.sonora.resources.workout
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import app.vanshajpahwa.common.CHART_SUPPORTED_COUNTRY
import app.vanshajpahwa.sonora.resources.home_jump_back_in
import app.vanshajpahwa.sonora.resources.home_listen_again_shelf
import app.vanshajpahwa.sonora.resources.home_sign_in_prompt
import app.vanshajpahwa.sonora.resources.home_top_in_region
import app.vanshajpahwa.sonora.resources.home_top_worldwide
import app.vanshajpahwa.sonora.resources.mono
import app.vanshajpahwa.sonora.resources.notification
import app.vanshajpahwa.sonora.ui.component.AccountSettingsButton
import app.vanshajpahwa.sonora.ui.component.HomeJumpTile
import app.vanshajpahwa.sonora.ui.icon.Download
import app.vanshajpahwa.sonora.ui.icon.Notifications
import app.vanshajpahwa.sonora.viewModel.SPEED_DIAL_MIN_SONGS
import app.vanshajpahwa.sonora.ui.navigation.destination.home.ChartsDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.home.NotificationDestination
import app.vanshajpahwa.sonora.viewModel.ChartsViewModel
import app.vanshajpahwa.sonora.ui.component.ChartTrackRow
import app.vanshajpahwa.sonora.viewModel.CHART_TOP_TRACKS_SHOWN
import app.vanshajpahwa.sonora.ui.component.PlainIconButton
import app.vanshajpahwa.sonora.ui.theme.SonoraColors

// DataStore key for blog-promo one-shot dialog. Bump the suffix (v2, v3, …) to re-promote.

// The feed's mood filters, in the order the row shows them while none is picked. Null is the
// unfiltered feed.
private val homeMoods: List<Pair<String?, StringResource>> =
    listOf(
        null to Res.string.all,
        HOME_PARAMS_RELAX to Res.string.relax,
        HOME_PARAMS_SLEEP to Res.string.sleep,
        HOME_PARAMS_ENERGIZE to Res.string.energize,
        HOME_PARAMS_SAD to Res.string.sad,
        HOME_PARAMS_ROMANCE to Res.string.romance,
        HOME_PARAMS_FEEL_GOOD to Res.string.feel_good,
        HOME_PARAMS_WORKOUT to Res.string.workout,
        HOME_PARAMS_PARTY to Res.string.party,
        HOME_PARAMS_COMMUTE to Res.string.commute,
        HOME_PARAMS_FOCUS to Res.string.focus,
    )

/** The icon for a mood, chosen by the filter it asks the feed for and never by its translated name. */
private fun homeMoodIcon(params: String?): ImageVector? =
    when (params) {
        HOME_PARAMS_RELAX -> SonoraIcons.Leaf
        HOME_PARAMS_SLEEP -> SonoraIcons.Moon
        HOME_PARAMS_ENERGIZE -> SonoraIcons.Lightning
        HOME_PARAMS_SAD -> SonoraIcons.CloudRain
        HOME_PARAMS_ROMANCE -> SonoraIcons.FavoriteBorder
        HOME_PARAMS_FEEL_GOOD -> SonoraIcons.Smiley
        HOME_PARAMS_WORKOUT -> SonoraIcons.Barbell
        HOME_PARAMS_PARTY -> SonoraIcons.Confetti
        HOME_PARAMS_COMMUTE -> SonoraIcons.DirectionsCar
        HOME_PARAMS_FOCUS -> SonoraIcons.Target
        else -> null
    }

// Header heights below the status bar: the wordmark with its greeting, and the slim pinned bar.
private val HomeHeaderExpandedHeight = 64.dp
private val HomeHeaderCollapsedHeight = 52.dp

// Cards in the Recently played row. The full list is behind "See all".
private const val RECENT_ROW_COUNT = 20

/** Reads the cover the header takes its colour from. One for the app, made when first needed. */
private val headerArtworkClient by lazy { HttpClient(CIO) }

/** Rows that are filled from the feed and stand between the local sections and its shelves. */
private val FeedKeys = setOf("discover_header", "quick_picks")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalHazeMaterialsApi::class)
@ExperimentalFoundationApi
@Composable
fun HomeScreen(
    onScrolling: (onTop: Boolean) -> Unit = {},
    viewModel: HomeViewModel =
        koinViewModel(),
    sharedViewModel: SharedViewModel =
        koinInject(),
    navController: NavController,
) {
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberLazyListState()
    val accountInfo by viewModel.accountInfo.collectAsStateWithLifecycle()
    val homeData by viewModel.homeItemList.collectAsStateWithLifecycle()
    val newRelease by viewModel.newRelease.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    var accountShow by rememberSaveable {
        mutableStateOf(false)
    }
    val reloadDestination by sharedViewModel.reloadDestination.collectAsStateWithLifecycle()
    val pullToRefreshState = rememberPullToRefreshState()
    var isRefreshing by remember { mutableStateOf(false) }
    val params by viewModel.params.collectAsStateWithLifecycle()
    val homeListState by viewModel.homeListState.collectAsStateWithLifecycle()
    val continuation by viewModel.continuation.collectAsStateWithLifecycle()

    val shouldShowLogInAlert by viewModel.showLogInAlert.collectAsStateWithLifecycle()
    val logInNoteDismissed by sharedViewModel.logInNoteDismissed.collectAsStateWithLifecycle()
    val mostPlayed by viewModel.mostPlayed.collectAsStateWithLifecycle()
    val liked by viewModel.liked.collectAsStateWithLifecycle()
    val downloaded by viewModel.downloaded.collectAsStateWithLifecycle()
    val downloadedCovers by viewModel.downloadedCovers.collectAsStateWithLifecycle()
    val resumeSong by viewModel.resumeSong.collectAsStateWithLifecycle()
    val resumePositionMs by viewModel.resumePositionMs.collectAsStateWithLifecycle()
    val hasPlayedThisSession by viewModel.hasPlayedThisSession.collectAsStateWithLifecycle()

    // Quick picks is lifted out of the feed and rendered as Discover's first item.
    //
    // It stays inside Discover rather than going above the local block, so the part of Home that
    // paints instantly and works offline never shifts, and a slow or signed out start leaves no gap
    // at the top waiting for the network.
    //
    // Computed here because LazyListScope is not a composable scope: neither stringResource nor
    // remember can run inside it.
    val quickPicksTitle = stringResource(Res.string.quick_picks)
    // Both lists use the SAME predicate, deliberately. They briefly did not: the feed removed the
    // shelf by title while the lifted copy also demanded non empty contents, so whenever that second
    // check failed the shelf was dropped from the feed and never re-added, and Quick picks vanished
    // from Home entirely instead of falling back to a normal shelf.
    //
    // Matching is trimmed and case insensitive because this compares YouTube's own wording against a
    // local string, and an exact match is a brittle thing to hang a whole section on.
    val isQuickPicks: (String) -> Boolean =
        remember(quickPicksTitle) {
            { title -> title.trim().equals(quickPicksTitle.trim(), ignoreCase = true) }
        }
    val quickPicksItem =
        remember(homeData, isQuickPicks) {
            homeData.firstOrNull { isQuickPicks(it.title) }
        }
    // YouTube's "Listen again" shelf is drawn right after Speed dial, so it is taken out of the feed
    // as well. Matched by title like Quick picks; signed out, or in a language where the title
    // differs, there is no match and the feed keeps its order.
    val listenAgainTitle = stringResource(Res.string.home_listen_again_shelf)
    val listenAgainItem =
        remember(homeData, listenAgainTitle) {
            homeData.firstOrNull {
                it.title.trim().equals(listenAgainTitle.trim(), ignoreCase = true) && it.contents.isNotEmpty()
            }
        }
    val feedShelves =
        remember(homeData, isQuickPicks, listenAgainItem) {
            homeData.filterNot { isQuickPicks(it.title) || it === listenAgainItem }
        }
    val topArtists by viewModel.topArtists.collectAsStateWithLifecycle()
    val topArtistPlays by viewModel.topArtistPlays.collectAsStateWithLifecycle()
    val nowPlayingVideoId by viewModel.nowPlayingVideoId.collectAsStateWithLifecycle()
    val visibleShelf by viewModel.visibleShelf.collectAsStateWithLifecycle()
    val recent by viewModel.recent.collectAsStateWithLifecycle()

    // Ordered in the ViewModel, not remembered here: play time ticks while a song plays, so a
    // remember keyed on the list would reorder the grid under the user mid-listen.
    val speedDial by viewModel.speedDial.collectAsStateWithLifecycle()
    val hasLocalContent = resumeSong != null || speedDial.isNotEmpty() || downloaded.isNotEmpty()

    // With only a song or two played, the Recently played row and the Downloaded card would repeat
    // what Speed dial already shows. They shrink to shortcut tiles, a chart row follows, and the
    // new release shelves sit under the local block instead of closing the page. While the history
    // is still being read neither form is settled, so neither is drawn.
    val lowHistory by viewModel.lowHistory.collectAsStateWithLifecycle()
    val fullLayout = speedDial.size >= SPEED_DIAL_MIN_SONGS
    val starterLayout = lowHistory && !fullLayout
    val topChart by viewModel.topChart.collectAsStateWithLifecycle()
    // The artists picked on first run. They fill the top of the page for as long as the starter
    // layout lasts, and are gone with it.
    val homePicks by viewModel.picks.state.collectAsStateWithLifecycle()
    val showPicks = starterLayout && homePicks != null

    // The feed's mood filter. Kept while a mood is selected even if that mood returns nothing, so
    // there is always a way back to All.
    val showMoodChips = homeData.isNotEmpty() || params != null

    // The song menu for the local sections above the feed; the feed shelves carry their own.
    var menuSong by remember { mutableStateOf<SongEntity?>(null) }
    menuSong?.let { song ->
        NowPlayingBottomSheet(
            onDismiss = { menuSong = null },
            navController = navController,
            song = song,
        )
    }


    val backgroundColor = MaterialTheme.colorScheme.background
    val isLightTheme = backgroundColor.luminance() > 0.5f

    // Home sits INSIDE the app level backdrop source (App.kt wraps the whole nav graph in it), so a
    // glass surface here would be nested in the layer it samples: a render feedback loop that takes
    // the RuntimeShader down. Home has two backdrops of its own instead. The glow behind the list is
    // the source for the strips that scroll inside the list, and the list together with the glow is
    // the source for the bar pinned over both.
    val useGlass = rememberGlassTheme(sharedViewModel)
    val homeBackdrop = rememberBackdrop(backgroundColor)
    val glassBackdrop = homeBackdrop.takeIf { useGlass }
    val pageBackdrop = rememberBackdrop(backgroundColor)
    val mainHomeThumbnail by viewModel.mainHomeThumbnail.collectAsStateWithLifecycle()
    val networkLoader = rememberNetworkLoader(headerArtworkClient)
    val dominantColorState =
        rememberDominantColorState(
            defaultColor = backgroundColor,
            defaultOnColor = backgroundColor,
            loader = networkLoader,
        )

    // A cover seen before has its colour from the first frame, so coming back to Home does not fade
    // the header in again.
    val artworkColor by produceState(
        initialValue = mainHomeThumbnail?.let { ArtworkColors[it] } ?: backgroundColor,
        mainHomeThumbnail,
        backgroundColor,
    ) {
        val url = mainHomeThumbnail
        value =
            when {
                url == null -> backgroundColor
                else ->
                    ArtworkColors[url] ?: run {
                        dominantColorState.updateFrom(Url(url))
                        dominantColorState.color.also { if (it != backgroundColor) ArtworkColors[url] = it }
                    }
            }
    }
    // Light theme: pull the artwork color toward white for a soft pastel header; dark theme keeps
    // the original darkened tone.
    val animatedColor by animateColorAsState(
        if (isLightTheme) lerp(artworkColor, SonoraColors.GlassLight, 0.85f) else artworkColor.rgbFactor(0.3f),
        tween(500),
    )

    // The header is drawn over the list. It is full height at the top of the page and a slim bar
    // once the list has moved at all. The list always reserves the full height, so collapsing the
    // header never moves the content under it.
    val headerCollapsed by remember(scrollState) {
        derivedStateOf {
            scrollState.firstVisibleItemIndex > 0 || scrollState.firstVisibleItemScrollOffset > 0
        }
    }
    val headerHeight =
        WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + HomeHeaderExpandedHeight

    val hazeState =
        rememberHazeState(
            blurEnabled = true,
        )

    LaunchedEffect(scrollState) {
        scrollState.barExpandedFlow().collect { onScrolling.invoke(it) }
    }

    val onRefresh: () -> Unit = {
        isRefreshing = true
        viewModel.getHomeItemList(params)
        Logger.w("HomeScreen", "onRefresh")
    }
    LaunchedEffect(key1 = reloadDestination) {
        if (reloadDestination == HomeDestination::class) {
            if (scrollState.canScrollBackward) {
                Logger.w("HomeScreen", "scrollState.firstVisibleItemIndex: ${scrollState.firstVisibleItemIndex}")
                scrollState.animateScrollToItem(0)
                sharedViewModel.reloadDestinationDone()
            } else {
                Logger.w("HomeScreen", "scrollState.firstVisibleItemIndex: ${scrollState.firstVisibleItemIndex}")
                onRefresh.invoke()
            }
        }
    }
    LaunchedEffect(key1 = loading) {
        if (!loading) {
            isRefreshing = false
            sharedViewModel.reloadDestinationDone()
            coroutineScope.launch {
                pullToRefreshState.animateToHidden()
            }
        }
    }
    // Coming back to Home, or to the app, looks for a newer feed without touching the page. The new
    // one is put in once no shelf of the old one is on screen.
    LifecycleResumeEffect(Unit) {
        viewModel.refreshIfStale()
        onPauseOrDispose {
            if (scrollState.firstVisibleItemIndex <= 1) viewModel.showWaitingFeed()
        }
    }
    val feedWaiting by viewModel.feedWaiting.collectAsStateWithLifecycle()
    LaunchedEffect(feedWaiting) {
        if (!feedWaiting) return@LaunchedEffect
        snapshotFlow {
            val layout = scrollState.layoutInfo.visibleItemsInfo
            layout.isNotEmpty() && layout.first().index <= 1 && layout.none { it.key in FeedKeys }
        }.first { it }
        viewModel.showWaitingFeed()
    }
    LaunchedEffect(key1 = homeData) {
        accountShow = homeData.find { it.subtitle == accountInfo?.first } == null
    }

    val shouldStartPaginate =
        remember {
            derivedStateOf {
                homeListState != ListState.PAGINATION_EXHAUST &&
                    (
                        scrollState.layoutInfo.visibleItemsInfo
                            .lastOrNull()
                            ?.index ?: -9
                    ) >= (scrollState.layoutInfo.totalItemsCount - 1)
            }
        }

    LaunchedEffect(key1 = shouldStartPaginate.value) {
        Logger.d("HomeScreen", "shouldStartPaginate: ${shouldStartPaginate.value}")
        Logger.d("HomeScreen", "homeListState: $homeListState")
        Logger.d("HomeScreen", "Continuation: $continuation")
        if (shouldStartPaginate.value && homeListState == ListState.IDLE) {
            viewModel.getContinueHomeItem(
                continuation,
            )
        }
    }

//    if (shouldShowGetDataSyncIdBottomSheet) {
//        GetDataSyncIdBottomSheet(
//            cookie = youTubeCookie,
//            onDismissRequest = {
//                shouldShowGetDataSyncIdBottomSheet = false
//            },
//)
//    }

    Box {
        PullToRefreshBox(
            modifier =
                Modifier
                    .hazeSource(hazeState)
                    // The backdrop draws its source twice. The graphics layer after it makes both a
                    // replay of one recording, so the list is not drawn a second time.
                    .then(
                        if (useGlass) {
                            Modifier.fillMaxSize().layerBackdrop(pageBackdrop).graphicsLayer()
                        } else {
                            Modifier
                        },
                    ),
            state = pullToRefreshState,
            onRefresh = onRefresh,
            isRefreshing = isRefreshing,
            indicator = {
                PullToRefreshDefaults.Indicator(
                    state = pullToRefreshState,
                    isRefreshing = isRefreshing,
                    modifier =
                        Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = headerHeight),
                    containerColor = PullToRefreshDefaults.indicatorContainerColor,
                    color = PullToRefreshDefaults.indicatorColor,
                    maxDistance = PullToRefreshDefaults.PositionalThreshold,
                )
            },
        ) {
            if (useGlass) {
                // Outside the list, so it stands still while the list scrolls over it.
                HomeGlow(
                    fallback = { artworkColor },
                    modifier = Modifier.matchParentSize().layerBackdrop(homeBackdrop),
                )
            }
            // Paint what is already on the device straight away.
            //
            // The whole screen used to shimmer until the remote feed came back, even though the
            // resume card, Speed dial and the downloads were all in hand from the first frame and
            // needed no network at all. On a slow connection that was seconds of skeleton covering
            // content that was ready to draw. The full screen shimmer now only wins when there is
            // genuinely nothing local to show, so the page paints immediately and the YouTube
            // shelves slot in underneath as they arrive.
            val showFullScreenShimmer = loading && !hasLocalContent
            Crossfade(targetState = showFullScreenShimmer, label = "Home Shimmer") { shimmering ->
                if (!shimmering) {
                    LazyColumn(
                        state = scrollState,
                        // 18 rather than 28: the shelves used to need the extra air because each
                        // card reserved more height than it drew. With that slack gone, 28 read as a
                        // hole between sections.
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        // Clears the floating bottom bar and the mini player above it. Without this
                        // the last section is permanently hidden behind them, which is only visible
                        // once you scroll to the end.
                        contentPadding = PaddingValues(bottom = 160.dp),
                    ) {
                        // Everything above Discover comes from the local database, so it paints on the
                        // first frame and keeps working with no network.
                        item(key = "home_local") {
                            Box {
                                // A Box takes the height of its tallest child, so the fixed 300dp
                                // wash below would floor the whole section and leave empty space
                                // under it whenever the shelves are short, as they are before
                                // anything has been played. matchParentSize follows the Column
                                // instead of sizing it, and clipToBounds trims the wash when the
                                // Column is shorter. With glass on the glow behind the list is the
                                // page's one wash, so this one is not drawn.
                                if (!useGlass) {
                                    Box(
                                        modifier =
                                            Modifier
                                                .matchParentSize()
                                                .clipToBounds(),
                                    ) {
                                        Box(
                                            modifier =
                                                Modifier
                                                    .fillMaxWidth()
                                                    .height(300.dp)
                                                    .angledGradientBackground(listOf(animatedColor, backgroundColor), 25f),
                                        ) {
                                            Box(
                                                modifier =
                                                    Modifier
                                                        .fillMaxWidth()
                                                        .height(180.dp)
                                                        .align(Alignment.BottomCenter)
                                                        .background(artworkScrimBrush(backgroundColor)),
                                            )
                                        }
                                    }
                                }
                                Column {
                                    Spacer(Modifier.height(headerHeight))
                                    Spacer(Modifier.height(8.dp))
                                    // Home has one Main button. Sign in comes first, then the
                                    // retry of a feed that did not load, then these two.
                                    val signInShown = shouldShowLogInAlert && !logInNoteDismissed
                                    val anotherMain = signInShown || (homeData.isEmpty() && !loading)
                                    HomeUpdateSlot(sharedViewModel, glassBackdrop, quiet = anotherMain)
                                    HomeGlassSlot(sharedViewModel, glassBackdrop)
                                    HomeConnectionSlot(
                                        glass = useGlass,
                                        quiet = anotherMain,
                                        onOpenDownloaded = {
                                            navController.navigate(
                                                LibraryDynamicPlaylistDestination(
                                                    type = LibraryDynamicPlaylistType.Downloaded.toStringParams(),
                                                ),
                                            )
                                        },
                                    )
                                    if (shouldShowLogInAlert && !logInNoteDismissed) {
                                        Box(Modifier.padding(horizontal = HomeGutter)) {
                                            LogInRequiredNote(
                                                backdrop = glassBackdrop,
                                                onLogIn = { SignInIntro.open() },
                                                onDismiss = { sharedViewModel.dismissLogInNote() },
                                            )
                                        }
                                        Spacer(Modifier.height(16.dp))
                                    }
                                    // Under the banners and above everything playable. The feed
                                    // arrives after the local sections have painted, so the row
                                    // opens with a size change instead of snapping them down.
                                    AnimatedVisibility(
                                        visible = showMoodChips,
                                        enter = fadeIn() + expandVertically(),
                                        exit = fadeOut() + shrinkVertically(),
                                    ) {
                                        Column {
                                            HomeMoodChips(
                                                params = params,
                                                viewModel = viewModel,
                                            )
                                            Spacer(Modifier.height(8.dp))
                                        }
                                    }
                                    if (showPicks) {
                                        homePicks?.let { picks ->
                                            HomePicksSections(
                                                state = picks,
                                                nowPlayingVideoId = nowPlayingVideoId,
                                                onPlayMix = { viewModel.picks.playMix(it) },
                                                onPlaySong = { viewModel.picks.playSong(it) },
                                                onSongMenu = { menuSong = it.toSongEntity() },
                                                onOpenRelease = {
                                                    navController.navigate(AlbumDestination(browseId = it))
                                                },
                                                onOpenArtist = {
                                                    navController.navigate(ArtistDestination(channelId = it))
                                                },
                                            )
                                        }
                                    }
                                    // Shown until the first play of the session, then retired. See
                                    // hasPlayedThisSession for why this is not keyed on "a track is
                                    // loaded". AnimatedVisibility with a fade and size change rather
                                    // than an if, so it leaves by sliding the rest of Home up instead
                                    // of snapping it.
                                    AnimatedVisibility(
                                        visible = resumeSong != null && !hasPlayedThisSession,
                                        enter = fadeIn() + expandVertically(),
                                        exit = fadeOut() + shrinkVertically(),
                                    ) {
                                        val song = resumeSong
                                        if (song != null) {
                                            Column {
                                                HomeResumeCard(
                                                    title = song.title,
                                                    subtitle = song.artistName?.joinToString().orEmpty(),
                                                    thumbnail = song.thumbnails,
                                                    remainingLabel =
                                                        remainingTimeLabel(
                                                            positionMs = resumePositionMs,
                                                            durationSeconds = song.durationSeconds,
                                                        ),
                                                    onPlay = { viewModel.resumePlayback() },
                                                    onLongClick = { menuSong = song },
                                                    glass = useGlass,
                                                )
                                                Spacer(Modifier.height(26.dp))
                                            }
                                        }
                                    }
                                    if (speedDial.isNotEmpty()) {
                                        SpeedDialHeader(
                                            title = stringResource(Res.string.speed_dial),
                                            accountName = accountInfo?.first,
                                            accountThumbnail = accountInfo?.second,
                                            onOpen = {
                                                navController.navigate(
                                                    LibraryDynamicPlaylistDestination(
                                                        type = LibraryDynamicPlaylistType.MostPlayed.toStringParams(),
                                                    ),
                                                )
                                            },
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        SpeedDialGrid(
                                            items = speedDial,
                                            dice = {
                                                SpeedDialDiceTile(
                                                    backdrop = glassBackdrop,
                                                    label = stringResource(Res.string.shuffle),
                                                    onClick = { viewModel.shuffleSpeedDial() },
                                                )
                                            },
                                        ) { song ->
                                            SpeedDialTile(
                                                title = song.title,
                                                thumbnail = song.thumbnails,
                                                isPlaying = song.videoId == nowPlayingVideoId,
                                                onClick = {
                                                    viewModel.playLocal(song.videoId, HomeLocalSection.SpeedDial)
                                                },
                                                onLongClick = { menuSong = song },
                                            )
                                        }
                                        Spacer(Modifier.height(26.dp))
                                    }
                                    if (starterLayout) {
                                        val downloadedLabel = stringResource(Res.string.downloaded)
                                        val recentLabel = stringResource(Res.string.recently_played)
                                        val downloadedCount =
                                            pluralStringResource(Res.plurals.n_song, downloaded.size, downloaded.size)
                                        val lastPlayed = recent.firstOrNull()
                                        val tiles =
                                            buildList<HomeJumpEntry> {
                                                if (downloaded.isNotEmpty()) {
                                                    add(
                                                        HomeJumpEntry(
                                                            label = downloadedLabel,
                                                            subtitle = downloadedCount,
                                                            covers = downloadedCovers,
                                                            icon = SonoraIcons.Download,
                                                            onClick = {
                                                                navController.navigate(
                                                                    LibraryDynamicPlaylistDestination(
                                                                        type = LibraryDynamicPlaylistType.Downloaded.toStringParams(),
                                                                    ),
                                                                )
                                                            },
                                                        ),
                                                    )
                                                }
                                                if (lastPlayed != null) {
                                                    add(
                                                        HomeJumpEntry(
                                                            label = recentLabel,
                                                            subtitle = lastPlayed.title,
                                                            covers =
                                                                listOfNotNull(
                                                                    lastPlayed.thumbnails?.takeIf { it.isNotBlank() },
                                                                ),
                                                            icon = SonoraIcons.History,
                                                            onClick = { navController.navigate(RecentlySongsDestination) },
                                                        ),
                                                    )
                                                }
                                            }
                                        if (tiles.isNotEmpty()) {
                                            HomeJumpBackIn(tiles, glass = useGlass)
                                            Spacer(Modifier.height(26.dp))
                                        }
                                    }
                                    listenAgainItem?.let { shelf ->
                                        HomeItem(
                                            navController = navController,
                                            data = shelf,
                                        )
                                        Spacer(Modifier.height(26.dp))
                                    }
                                    // Fewer than three is not yet a ranking, so the section waits until there is one.
                                    // With nothing played the row is only the followed artists, and
                                    // the picks sections above already show those.
                                    if (topArtists.size >= 3 && !showPicks) {
                                        HomeSectionHeader(title = stringResource(Res.string.your_top_artists))
                                        Spacer(Modifier.height(12.dp))
                                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                            val spacing = 16.dp
                                            // Three portraits and part of a fourth.
                                            val bubbleSize = peekingItemWidth(maxWidth, spacing, visible = 3.4f, max = 144.dp)
                                            Row(
                                                modifier =
                                                    Modifier
                                                        .fillMaxWidth()
                                                        .horizontalScroll(rememberScrollState())
                                                        .padding(horizontal = HomeGutter),
                                                horizontalArrangement = Arrangement.spacedBy(spacing),
                                            ) {
                                                topArtists.take(10).forEach { artist ->
                                                    HomeArtistBubble(
                                                        name = artist.name,
                                                        thumbnail = artist.thumbnails,
                                                        subtitle =
                                                            topArtistPlays[artist.channelId]
                                                                ?.takeIf { it > 0 }
                                                                ?.let { pluralStringResource(Res.plurals.n_play, it, it) },
                                                        size = bubbleSize,
                                                        onClick = {
                                                            navController.navigate(
                                                                ArtistDestination(channelId = artist.channelId),
                                                            )
                                                        },
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(Modifier.height(26.dp))
                                    }
                                    // In the starter layout Downloaded and Recently played are tiles
                                    // in the grid above, so neither is drawn again here.
                                    val showRecentRow = recent.isNotEmpty() && fullLayout
                                    val showDownloadedCard = downloaded.isNotEmpty() && fullLayout
                                    if (showRecentRow) {
                                        HomeSectionHeader(
                                            title = stringResource(Res.string.recently_played),
                                            actionLabel = stringResource(Res.string.see_all),
                                            onAction = { navController.navigate(RecentlySongsDestination) },
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                            val spacing = 12.dp
                                            val cardWidth = peekingItemWidth(maxWidth, spacing, visible = 3.5f, max = 160.dp)
                                            LazyRow(
                                                contentPadding = PaddingValues(horizontal = HomeGutter),
                                                horizontalArrangement = Arrangement.spacedBy(spacing),
                                            ) {
                                                items(recent.take(RECENT_ROW_COUNT), key = { it.videoId }) { song ->
                                                    HomeTrackCard(
                                                        title = song.title,
                                                        subtitle = null,
                                                        thumbnail = song.thumbnails,
                                                        modifier = Modifier.width(cardWidth),
                                                        isPlaying = song.videoId == nowPlayingVideoId,
                                                        onPlay = {
                                                            viewModel.playLocal(song.videoId, HomeLocalSection.Recent)
                                                        },
                                                        onLongClick = { menuSong = song },
                                                    )
                                                }
                                            }
                                        }
                                        if (showDownloadedCard) Spacer(Modifier.height(26.dp))
                                    }
                                    // Opens on the device with no network, so it sits in the local
                                    // block above anything from YouTube.
                                    if (showDownloadedCard) {
                                        HomeCollageCard(
                                            label = stringResource(Res.string.downloaded),
                                            count = downloaded.size,
                                            icon = SonoraIcons.DownloadForOffline,
                                            thumbnails = downloaded.map { it.thumbnails },
                                            wide = true,
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = HomeGutter),
                                            onClick = {
                                                navController.navigate(
                                                    LibraryDynamicPlaylistDestination(
                                                        type = LibraryDynamicPlaylistType.Downloaded.toStringParams(),
                                                    ),
                                                )
                                            },
                                        )
                                    }
                                    val chart = topChart
                                    if (starterLayout && chart != null) {
                                        HomeSectionHeader(
                                            title = topChartTitle(chart.region),
                                            actionLabel = stringResource(Res.string.see_all),
                                            onAction = { navController.navigate(ChartsDestination) },
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        chart.tracks.take(CHART_TOP_TRACKS_SHOWN).forEachIndexed { index, track ->
                                            ChartTrackRow(
                                                rank = index + 1,
                                                track = track,
                                                isPlaying = track.videoId == nowPlayingVideoId,
                                                onClick = { viewModel.playTopChart(index) },
                                                onMore = { menuSong = track.toSongEntity() },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        if (starterLayout) {
                            items(newRelease, key = { it.hashCode() }) {
                                HomeItem(
                                    navController = navController,
                                    data = it,
                                )
                            }
                        }
                        // Recommendations seeded from what the user plays, not from the remote feed.
                        // They sit above Discover because they follow this library; Discover below is
                        // whatever YouTube is promoting generally.
                        // One shelf, swapped on a timer, rather than one row per seed. Crossfade
                        // rather than a slide: the row keeps its position and only its contents
                        // change, so nothing below it moves while the user is reading.
                        if (visibleShelf != null) {
                            item(key = "more_like_rotating") {
                                Crossfade(
                                    targetState = visibleShelf,
                                    animationSpec = tween(durationMillis = 450),
                                    label = "recommendationShelf",
                                ) { shelf ->
                                    if (shelf != null) {
                                        Column {
                                            HomeSectionHeader(
                                                title = stringResource(Res.string.more_like, shelf.seedName),
                                                underline = shelf.seedName,
                                                actionLabel = stringResource(Res.string.see_all),
                                                onAction = {
                                                    navController.navigate(
                                                        MoreLikeDestination(
                                                            seedVideoId = shelf.seedVideoId,
                                                            seedName = shelf.seedName,
                                                            seedChannelId = shelf.seedChannelId,
                                                        ),
                                                    )
                                                },
                                            )
                                            Spacer(Modifier.height(12.dp))
                                            HomeTripletRow(items = shelf.tracks) { track ->
                                                HomeTrackCard(
                                                    title = track.title,
                                                    subtitle = track.artists?.joinToString { it.name }.orEmpty(),
                                                    thumbnail = track.thumbnails?.lastOrNull()?.url,
                                                    isPlaying = track.videoId == nowPlayingVideoId,
                                                    onPlay = {
                                                        viewModel.playRecommendation(track.videoId, shelf.tracks)
                                                    },
                                                    onLongClick = { menuSong = track.toSongEntity() },
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (homeData.isNotEmpty()) {
                            item(key = "discover_header") {
                                HomeSectionHeader(title = stringResource(Res.string.discover))
                            }
                            // Absent when signed out, offline, or simply not returned. No item is
                            // emitted then, so Discover goes straight to its shelves and leaves no gap.
                            quickPicksItem?.let { picks ->
                                item(key = "quick_picks") {
                                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                                        QuickPicks(
                                            homeItem =
                                                picks.copy(
                                                    contents =
                                                        picks.contents.mapNotNull { ct ->
                                                            ct?.copy(
                                                                artists =
                                                                    ct.artists?.let { art ->
                                                                        if (art.size > 1) art.dropLast(1) else art
                                                                    },
                                                            )
                                                        },
                                                ),
                                            navController = navController,
                                            viewModel = viewModel,
                                        )
                                    }
                                }
                            }

                        }
                        itemsIndexed(feedShelves, key = { _, item ->
                            item.hashCode().toString() + (mainHomeThumbnail ?: "nothumb")
                        }) { _, item ->
                            Column {
                                // Non blank name, not merely non null. Logging out clears the stored
                                // account strings but still emits a Pair, so a null check passes with
                                // ("", "") and "Welcome back" rendered over an empty name for a user
                                // who had just signed out.
                                if (!accountInfo?.first.isNullOrBlank() &&
                                    accountShow &&
                                    item == feedShelves.firstOrNull()
                                ) {
                                    Box(Modifier.padding(horizontal = HomeGutter)) {
                                        AccountLayout(
                                            accountName = accountInfo?.first ?: "",
                                            url = accountInfo?.second ?: "",
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                }
                                HomeItem(
                                    navController = navController,
                                    data = item,
                                )
                            }
                        }
                        if (homeData.isEmpty() && loading) {
                            // The feed is on its way. Shelves stand in for it under the local
                            // sections, which are already drawn.
                            item(key = "feed_loading") {
                                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                                    repeat(2) { SkeletonShelf() }
                                }
                            }
                        } else if (homeData.isEmpty()) {
                            // The feed did not load. The offline card at the top of the page is the
                            // only thing that says offline, so this says what failed and offers the
                            // retry, with the music on the device under it.
                            item(key = "feed_failed") {
                                Column {
                                    ErrorState(
                                        onRetry = onRefresh,
                                        quiet = shouldShowLogInAlert && !logInNoteDismissed,
                                        // With nothing else on the page the message sits lower,
                                        // where it reads as the page and not as a stray footer.
                                        modifier = if (hasLocalContent) Modifier else Modifier.padding(top = 96.dp),
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    // Local files only. Downloaded is not repeated here: the local
                                    // block above carries it, and so does the offline card.
                                    HomeFolderTile(
                                        label = stringResource(Res.string.local_files),
                                        subtitle = stringResource(Res.string.local_files_subtitle),
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = HomeGutter),
                                        glass = useGlass,
                                        onClick = { navController.navigate(LocalFilesDestination) },
                                    )
                                }
                            }
                        }
                        item {
                            AnimatedVisibility(
                                homeListState == ListState.PAGINATING,
                                enter = expandVertically() + expandVertically(),
                                exit = fadeOut() + shrinkVertically(),
                            ) {
                                CenterLoadingBox(
                                    modifier =
                                        Modifier
                                            .fillMaxWidth()
                                            .height(200.dp),
                                )
                            }
                        }
                        // The starter layout has already drawn these under its chart row.
                        if (homeListState == ListState.PAGINATION_EXHAUST && !starterLayout) {
                            items(newRelease, key = { it.hashCode() }) {
                                AnimatedVisibility(
                                    visible = newRelease.isNotEmpty(),
                                ) {
                                    HomeItem(
                                        navController = navController,
                                        data = it,
                                    )
                                }
                            }
                        }
                        item {
                            EndOfPage(height = 72.dp)
                        }
                    }
                } else {
                    Column {
                        Spacer(Modifier.height(headerHeight))
                        HomeShimmer()
                    }
                }
            }
        }
        // Drawn over the list, so it is composed after it. A screen reader still starts here.
        Box(
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .semantics {
                        isTraversalGroup = true
                        traversalIndex = -1f
                    },
        ) {
            // The blur belongs to the collapsed bar only. At the top of the page the header sits
            // clear over the artwork wash.
            AnimatedVisibility(
                visible = headerCollapsed,
                modifier = Modifier.matchParentSize(),
                enter = fadeIn(tween(300)),
                exit = fadeOut(tween(300)),
            ) {
                if (useGlass) {
                    GlassTopBarSurface(backdrop = pageBackdrop, modifier = Modifier.fillMaxSize()) {}
                } else {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .pinnedBarBackground(null, hazeState),
                    )
                }
            }
            HomeTopAppBar(
                navController = navController,
                accountName = accountInfo?.first,
                avatarUrl = accountInfo?.second,
                collapsed = headerCollapsed,
            )
        }
    }
}

/**
 * The glow behind Home: the artwork that is playing, or before anything has played the colour of
 * the artwork Home leads with. The colour is read here, so a new track recomposes this alone.
 */
@Composable
private fun HomeGlow(
    fallback: () -> Color,
    modifier: Modifier = Modifier,
) {
    ArtworkGlowBackground(ArtworkGlow.color.takeOrElse { fallback() }, modifier)
}

/**
 * YouTube's mood filter for the Discover feed. It only changes which shelves the feed returns; the
 * local sections are not affected.
 *
 * A picked mood leads the row with an x and All is left out, so tapping the mood again is the way
 * back to the unfiltered feed and to the usual order.
 */
@Composable
private fun HomeMoodChips(
    params: String?,
    viewModel: HomeViewModel,
) {
    val all = homeMoods.map { (mood, label) -> Choice(mood, stringResource(label), homeMoodIcon(mood)) }
    val picked = all.firstOrNull { it.key != null && it.key == params }
    val choices =
        if (picked == null) {
            all
        } else {
            listOf(picked) + all.filter { it.key != null && it.key != picked.key }
        }
    // A new order starts the row from its first chip again: the scroll position that suited the old
    // order would otherwise leave the picked mood out of sight.
    key(params) {
        ChoiceChipRow(
            choices = choices,
            selected = params,
            onSelect = { mood -> viewModel.setParams(if (mood == params) null else mood) },
            contentPadding = PaddingValues(horizontal = HomeGutter),
            clearKey = picked?.key,
        )
    }
}

/**
 * The Home header: the wordmark over a greeting at the top of the page, and the logo mark alone
 * once [collapsed]. The actions on the right stay where they are in both states. Only the left side
 * changes: the wordmark and the mark fade into each other in one spot, never side by side.
 */
@Composable
fun HomeTopAppBar(
    navController: NavController,
    accountName: String? = null,
    avatarUrl: String? = null,
    collapsed: Boolean = false,
) {
    // Buckets shifted from the original 6/13/18/0 split so they match how people actually describe
    // the day: morning ends at noon, evening starts at 5, and anything from 10pm is late night.
    val hour = remember { now().time.hour }
    val greeting =
        when (hour) {
            in 5..11 -> stringResource(Res.string.good_morning)
            in 12..16 -> stringResource(Res.string.good_afternoon)
            in 17..21 -> stringResource(Res.string.good_evening)
            // "Good night" is what you say when leaving, which is the wrong thing to greet someone
            // with as they open a music app at 2am. This one just names the hour.
            else -> stringResource(Res.string.late_night)
        }
    // The greeting is the second line only; the name is what personalises it, so with no account
    // signed in this falls back to the bare time of day rather than an empty line.
    //
    // First name only, written as the account has it. A greeting is the one place an app speaks to
    // someone the way a person would, and nobody says the surname out loud. It also keeps the line
    // short enough to survive the row it shares with three icons, which a long full name does not.
    val firstName =
        remember(accountName) {
            accountName?.trim()?.substringBefore(' ')?.takeIf { it.isNotBlank() }
        }
    val title =
        if (!firstName.isNullOrBlank()) {
            stringResource(Res.string.greeting_with_name, greeting, firstName)
        } else {
            greeting
        }
    val barHeight by animateDpAsState(
        targetValue = if (collapsed) HomeHeaderCollapsedHeight else HomeHeaderExpandedHeight,
        animationSpec = tween(300),
        label = "homeHeaderHeight",
    )
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .height(barHeight)
                .padding(end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Crossfade(
            targetState = collapsed,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            animationSpec = tween(300),
            label = "homeHeaderLead",
        ) { isCollapsed ->
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (isCollapsed) {
                    // The bars fill a little over half of the drawable's width, so this inset puts
                    // their left edge on the line the wordmark starts from.
                    Icon(
                        painter = painterResource(Res.drawable.mono),
                        contentDescription = stringResource(Res.string.app_name),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 10.dp).size(48.dp),
                    )
                } else {
                    Column(modifier = Modifier.padding(start = 20.dp)) {
                        Text(
                            text = stringResource(Res.string.app_name),
                            style = typo().titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                        )
                        Text(
                            text = title,
                            style = typo().bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
        RippleIconButton(
            imageVector = SonoraIcons.Notifications,
            tint = MaterialTheme.colorScheme.onBackground,
            contentDescription = stringResource(Res.string.notification),
        ) {
            navController.navigate(NotificationDestination)
        }
        RippleIconButton(imageVector = SonoraIcons.Favorite, tint = MaterialTheme.colorScheme.onBackground) {
            navController.navigate(
                LibraryDynamicPlaylistDestination(
                    type = LibraryDynamicPlaylistType.Favorite.toStringParams(),
                ),
            )
        }
        AccountSettingsButton(avatarUrl = avatarUrl) {
            navController.navigate(SettingsDestination)
        }
    }
}

@Composable
fun AccountLayout(
    accountName: String,
    url: String,
) {
    Column {
        Text(
            text = stringResource(Res.string.welcome_back),
            style = typo().bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = 3.dp),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 5.dp),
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
                            CircleShape,
                        ),
            )
            Text(
                text = accountName,
                style = typo().headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier =
                    Modifier
                        .padding(start = 8.dp),
            )
        }
    }
}

@ExperimentalFoundationApi
@Composable
fun QuickPicks(
    homeItem: HomeItem,
    navController: NavController,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val lazyListState = rememberLazyGridState()
    val snapperFlingBehavior = rememberSnapFlingBehavior(SnapLayoutInfoProvider(lazyGridState = lazyListState, snapPosition = SnapPosition.Start))
    val density = LocalDensity.current
    var widthDp by remember {
        mutableStateOf(0.dp)
    }
    var bottomSheetShow by remember { mutableStateOf(false) }
    var track by remember { mutableStateOf<Track?>(null) }

    if (bottomSheetShow) {
        NowPlayingBottomSheet(
            onDismiss = { bottomSheetShow = false },
            song = track?.toSongEntity(),
            navController = navController,
        )
    }

    Column(
        Modifier
            .padding(vertical = 8.dp)
            .onGloballyPositioned { coordinates ->
                with(density) {
                    widthDp = (coordinates.size.width).toDp()
                }
            },
    ) {
        Text(
            text = stringResource(Res.string.let_s_start_with_a_radio),
            style = typo().bodySmall,
        )
        Text(
            text = stringResource(Res.string.quick_picks),
            style = typo().headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
        )
        LazyHorizontalGrid(
            rows = GridCells.Fixed(4),
            modifier = Modifier.height(256.dp),
            state = lazyListState,
            flingBehavior = snapperFlingBehavior,
        ) {
            items(homeItem.contents, key = { it.hashCode() }) {
                if (it != null) {
                    QuickPicksItem(
                        onClick = {
                            val firstQueue: Track = it.toTrack()
                            viewModel.setQueueData(
                                QueueData.Data(
                                    listTracks = arrayListOf(firstQueue),
                                    firstPlayedTrack = firstQueue,
                                    playlistId = "RDAMVM${it.videoId}",
                                    playlistName = "\"${it.title}\" Radio",
                                    playlistType = PlaylistType.RADIO,
                                    continuation = null,
                                ),
                            )
                            viewModel.loadMediaItem(
                                firstQueue,
                                type = Config.SONG_CLICK,
                            )
                        },
                        onLongClick = {
                            track = it.toTrack()
                            bottomSheetShow = true
                        },
                        data = it,
                        widthDp = widthDp,
                    )
                }
            }
        }
    }
}

/**
 * The sign in prompt at the top of Home: one line of text, the button, and a close control.
 *
 * A card in the page, not a dialog, so it never blocks the app. The close button hides it for the
 * rest of the session (see SharedViewModel.dismissLogInNote), and it returns on the next launch.
 */
@Composable
private fun LogInRequiredNote(
    backdrop: PlatformBackdrop?,
    onLogIn: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .glassPanelBackground(
                    backdrop,
                    SonoraShapes.Container,
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                ).padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(Res.string.home_sign_in_prompt),
            style = typo().bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Spacer(Modifier.width(10.dp))
        MainButton(
            text = stringResource(Res.string.go_to_log_in_page),
            onClick = onLogIn,
            size = SonoraButtonSize.Card,
        )
        PlainIconButton(
            onClick = onDismiss,
            modifier = Modifier.size(40.dp),
        ) {
            Icon(
                imageVector = SonoraIcons.Close,
                contentDescription = stringResource(Res.string.hide),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/**
 * "12:34 left" for the resume card, or null when there is nothing meaningful to say.
 *
 * Null rather than "0:00 left" in the two cases that would otherwise lie: a track with no known
 * duration, and a position at or past the end, which is what a finished track leaves behind.
 */
private fun remainingTimeLabel(
    positionMs: Long,
    durationSeconds: Int,
): String? {
    if (durationSeconds <= 0) return null
    val remainingSeconds = durationSeconds - (positionMs / 1000L).toInt()
    if (remainingSeconds <= 0) return null
    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    return "$minutes:${seconds.toString().padStart(2, '0')} left"
}

/**
 * Width of one item in a sideways scrolling row, so that [visible] of them fit in [rowWidth] after
 * the leading gutter. A fractional count leaves the last one cut off at the screen edge, which is
 * what shows the row scrolls.
 */
private fun peekingItemWidth(
    rowWidth: Dp,
    spacing: Dp,
    visible: Float,
    max: Dp,
): Dp = ((rowWidth - HomeGutter - spacing * visible.toInt()) / visible).coerceIn(56.dp, max)

/**
 * One tile of the starter row: a list to open, shown as its artwork, its name and a line about
 * what is inside. [icon] stands in when [covers] is empty.
 */
private class HomeJumpEntry(
    val label: String,
    val subtitle: String?,
    val covers: List<String>,
    val icon: ImageVector,
    val onClick: () -> Unit,
)

/**
 * The starter row: the tiles side by side under a "Jump back in" heading, sharing the width
 * equally, so a tile on its own takes all of it.
 */
@Composable
private fun HomeJumpBackIn(
    entries: List<HomeJumpEntry>,
    glass: Boolean,
) {
    Column {
        HomeSectionHeader(title = stringResource(Res.string.home_jump_back_in))
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = HomeGutter),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            entries.forEach { entry ->
                HomeJumpTile(
                    label = entry.label,
                    subtitle = entry.subtitle,
                    covers = entry.covers,
                    icon = entry.icon,
                    modifier = Modifier.weight(1f),
                    glass = glass,
                    onClick = entry.onClick,
                )
            }
        }
    }
}

/** "Top in India" for a country chart; the global chart has no country to name. */
@Composable
private fun topChartTitle(region: String): String {
    val index = CHART_SUPPORTED_COUNTRY.items.indexOf(region)
    val country = CHART_SUPPORTED_COUNTRY.itemsData.getOrNull(index)
    return if (region == ChartsViewModel.GLOBAL || country == null) {
        stringResource(Res.string.home_top_worldwide)
    } else {
        stringResource(Res.string.home_top_in_region, country)
    }
}

/**
 * The liquid glass offer. Gives way to the update prompt, so Home never shows both strips.
 */
@Composable
private fun HomeGlassSlot(
    sharedViewModel: SharedViewModel,
    backdrop: PlatformBackdrop?,
) {
    val offerGlass by sharedViewModel.glassPromoVisible.collectAsStateWithLifecycle()
    val offerClassic by sharedViewModel.glassBackVisible.collectAsStateWithLifecycle()
    val update by sharedViewModel.availableUpdate.collectAsStateWithLifecycle()
    val prompt by sharedViewModel.homeUpdatePrompt.collectAsStateWithLifecycle()
    val updateShowing = update != null && prompt != null
    val showGlass = offerGlass && !updateShowing
    val showClassic = offerClassic && !updateShowing && !showGlass
    LaunchedEffect(showGlass) { if (showGlass) sharedViewModel.noteGlassPromoShown() }
    LaunchedEffect(showClassic) { if (showClassic) sharedViewModel.noteGlassBackShown() }
    val glassOnMessage = stringResource(Res.string.glass_promo_on)
    val glassOffMessage = stringResource(Res.string.glass_back_off)
    val undoLabel = stringResource(Res.string.undo)
    val exit = fadeOut(tween(200)) + shrinkVertically(tween(250))
    AnimatedVisibility(visible = showGlass, enter = fadeIn(), exit = exit) {
        Column {
            GlassPromoStrip(
                title = stringResource(Res.string.glass_promo_title),
                onTry = {
                    sharedViewModel.tryLiquidGlass()
                    AppSnackbar.show(AppSnackbarMessage(glassOnMessage, undoLabel) { sharedViewModel.undoLiquidGlass() })
                },
                onDismiss = { sharedViewModel.dismissGlassPromo() },
                modifier = Modifier.padding(horizontal = HomeGutter),
            )
            Spacer(Modifier.height(16.dp))
        }
    }
    AnimatedVisibility(visible = showClassic, enter = fadeIn(), exit = exit) {
        Column {
            GlassPromoStrip(
                title = stringResource(Res.string.glass_back_title),
                onTry = {
                    sharedViewModel.switchToClassicLook()
                    AppSnackbar.show(AppSnackbarMessage(glassOffMessage, undoLabel) { sharedViewModel.undoClassicLook() })
                },
                onDismiss = { sharedViewModel.dismissGlassBack() },
                modifier = Modifier.padding(horizontal = HomeGutter),
                backdrop = backdrop,
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

/**
 * The offline card while there is no connection, then the back online strip for a moment once it
 * returns. Both scroll with the page rather than floating at the bottom, where a strip stacked a
 * third bar on the mini player and the navigation bar.
 */
@Composable
private fun HomeConnectionSlot(
    glass: Boolean,
    quiet: Boolean,
    onOpenDownloaded: () -> Unit,
    remoteFeedHealth: RemoteFeedHealth = koinInject(),
) {
    val status by remoteFeedHealth.status.collectAsStateWithLifecycle()
    // What the slot last showed, kept while it animates out, so a leaving "Back online" strip is
    // not repainted as the offline card for the length of the exit animation.
    var shown by remember { mutableStateOf(ConnectionStatus.Offline) }
    if (status != ConnectionStatus.Online) shown = status
    AnimatedVisibility(
        visible = status != ConnectionStatus.Online,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
    ) {
        Column {
            if (shown == ConnectionStatus.BackOnline) {
                ConnectionBanner(
                    backOnline = true,
                    onRetry = { remoteFeedHealth.requestRetry() },
                    modifier = Modifier.padding(horizontal = HomeGutter),
                )
            } else {
                OfflineCard(
                    onOpenDownloaded = onOpenDownloaded,
                    modifier = Modifier.padding(horizontal = HomeGutter),
                    glass = glass,
                    quiet = quiet,
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

/**
 * The update offer, inline at the top of Home so it scrolls with the page and never sits over the
 * navigation bar or the mini player. Draws nothing when there is no newer release, when the check
 * failed or was offline, or after Not now. With [quiet] Update is a Quiet button, for when
 * Home already shows its Main action.
 */
@Composable
private fun HomeUpdateSlot(
    sharedViewModel: SharedViewModel,
    backdrop: PlatformBackdrop?,
    quiet: Boolean,
) {
    val update by sharedViewModel.availableUpdate.collectAsStateWithLifecycle()
    val prompt by sharedViewModel.homeUpdatePrompt.collectAsStateWithLifecycle()
    val stripMessage by sharedViewModel.updateStripMessage.collectAsStateWithLifecycle()
    val installer = LocalUpdateInstaller.current
    val installState = installer?.state ?: UpdateInstallState.Idle
    var showNotes by rememberSaveable { mutableStateOf(false) }
    val current = update ?: return

    if (showNotes) {
        UpdateNotesSheet(
            version = current.version,
            notes = current.notes,
            installState = installState,
            onUpdate = { startUpdate(installer, current.data) },
            onNotNow = {
                sharedViewModel.skipUpdate(current.data.tagName)
                showNotes = false
            },
            onDismiss = { showNotes = false },
        )
    }

    val modifier = Modifier.padding(horizontal = HomeGutter)
    when (prompt) {
        HomeUpdatePrompt.Banner -> {
            val headline = current.headline
            UpdateBanner(
                headline = headline ?: stringResource(Res.string.update_banner_title),
                supporting =
                    if (headline != null) {
                        stringResource(Res.string.update_banner_new_in, current.version)
                    } else {
                        stringResource(Res.string.update_banner_version, current.version)
                    },
                installState = installState,
                onUpdate = { startUpdate(installer, current.data) },
                onClose = { sharedViewModel.closeUpdateBanner(current.data.tagName) },
                onOpen = { showNotes = true },
                modifier = modifier,
                backdrop = backdrop,
                quiet = quiet,
            )
        }

        HomeUpdatePrompt.Strip -> {
            val older = stripMessage == 1
            UpdateStrip(
                title =
                    stringResource(
                        if (older) Res.string.update_strip_title_older else Res.string.update_strip_title_latest,
                    ),
                supporting =
                    stringResource(
                        if (older) Res.string.update_strip_body_older else Res.string.update_strip_body_latest,
                    ),
                installState = installState,
                onUpdate = { startUpdate(installer, current.data) },
                onOpen = { showNotes = true },
                modifier = modifier,
                backdrop = backdrop,
                quiet = quiet,
            )
        }

        null -> return
    }
    Spacer(Modifier.height(16.dp))
}
