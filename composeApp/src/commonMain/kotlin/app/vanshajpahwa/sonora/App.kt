package app.vanshajpahwa.sonora

import app.vanshajpahwa.domain.spotify.SpotifyLink
import app.vanshajpahwa.sonora.ui.navigation.destination.library.SpotifyImportDestination
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import app.vanshajpahwa.sonora.ui.component.rememberOfflineIds
import app.vanshajpahwa.sonora.ui.component.LocalOfflineIds
import app.vanshajpahwa.sonora.resources.download_waits_for_wifi
import app.vanshajpahwa.sonora.ui.component.AppSnackbarMessage
import app.vanshajpahwa.domain.mediaservice.handler.DownloadHandler
import app.vanshajpahwa.sonora.ui.navigation.destination.library.FlightDestination
import app.vanshajpahwa.sonora.expect.ui.rememberUpdateInstaller
import androidx.compose.animation.AnimatedVisibility
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.animation.animateContentSize
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_MEDIUM_LOWER_BOUND
import coil3.toUri
import app.vanshajpahwa.domain.data.player.GenericMediaItem
import app.vanshajpahwa.domain.manager.DataStoreManager
import app.vanshajpahwa.domain.manager.DataStoreManager.Values.TRUE
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.sonora.expect.Orientation
import app.vanshajpahwa.sonora.expect.currentOrientation
import app.vanshajpahwa.sonora.expect.openUrl
import app.vanshajpahwa.sonora.expect.ui.layerBackdrop
import app.vanshajpahwa.sonora.expect.ui.rememberBackdrop
import app.vanshajpahwa.sonora.extension.copy
import app.vanshajpahwa.sonora.ui.component.NowPlayingBottomSheet
import app.vanshajpahwa.sonora.ui.component.LocalUpdateInstaller
import androidx.compose.runtime.CompositionLocalProvider
import app.vanshajpahwa.sonora.expect.ui.ObserveNetwork
import app.vanshajpahwa.sonora.viewModel.ConnectionStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import app.vanshajpahwa.sonora.ui.component.AppBottomNavigationBar
import app.vanshajpahwa.sonora.ui.component.AppSnackbar
import app.vanshajpahwa.sonora.ui.component.AppSnackbarHost
import app.vanshajpahwa.sonora.ui.component.SignInIntroHost
import app.vanshajpahwa.sonora.ui.component.AppSideBar
import app.vanshajpahwa.sonora.ui.component.LocalSideBarInset
import app.vanshajpahwa.sonora.ui.component.sideBarInset
import app.vanshajpahwa.sonora.ui.component.LiquidGlassAppBottomNavigationBar
import app.vanshajpahwa.sonora.ui.icon.ArrowForwardIos
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.component.EchoHomeCard
import app.vanshajpahwa.sonora.ui.component.rememberEchoPlaying
import app.vanshajpahwa.sonora.ui.navigation.destination.home.HomeDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.home.SettingsCategoryDestination
import app.vanshajpahwa.sonora.ui.screen.home.SettingsCategory
import app.vanshajpahwa.sonora.ui.navigation.destination.home.NotificationDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.library.LibraryDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.library.LibrarySearchDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.search.SearchDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.AlbumDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.ArtistDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.PlaylistDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.player.BigControlsDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.player.FullscreenDestination
import app.vanshajpahwa.sonora.ui.navigation.graph.AppNavigationGraph
import app.vanshajpahwa.sonora.ui.screen.MiniPlayer
import app.vanshajpahwa.sonora.ui.screen.onboarding.FirstRunFrame
import app.vanshajpahwa.sonora.ui.screen.player.NowPlayingScreen
import app.vanshajpahwa.sonora.ui.screen.player.NowPlayingScreenContent
import app.vanshajpahwa.sonora.ui.theme.AppTheme
import app.vanshajpahwa.sonora.ui.theme.ForceDarkContent
import app.vanshajpahwa.sonora.ui.theme.GlassStrength
import app.vanshajpahwa.sonora.ui.theme.LocalGlassStrength
import app.vanshajpahwa.sonora.ui.theme.LocalReduceMotion
import app.vanshajpahwa.sonora.expect.systemAnimationsRemoved
import app.vanshajpahwa.sonora.ui.component.LocalCoveredByPlayer
import app.vanshajpahwa.sonora.ui.theme.parseThemeColorHex
import app.vanshajpahwa.sonora.ui.theme.fontFamily
import app.vanshajpahwa.sonora.utils.VersionManager
import app.vanshajpahwa.sonora.viewModel.FirstRunGate
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownTypography
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.HazeMaterials
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.char
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import app.vanshajpahwa.sonora.viewModel.RemoteFeedHealth
import org.koin.compose.koinInject
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.cancel
import app.vanshajpahwa.sonora.resources.do_not_show_again
import app.vanshajpahwa.sonora.resources.download
import app.vanshajpahwa.sonora.resources.good_night
import app.vanshajpahwa.sonora.resources.notification
import app.vanshajpahwa.sonora.resources.sleep_timer_off
import app.vanshajpahwa.sonora.resources.this_app_needs_to_access_your_notification
import app.vanshajpahwa.sonora.resources.this_link_is_not_supported
import app.vanshajpahwa.sonora.resources.unknown
import app.vanshajpahwa.sonora.resources.update_message
import app.vanshajpahwa.sonora.resources.version_format
import kotlin.time.ExperimentalTime
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import app.vanshajpahwa.sonora.ui.icon.Close
import app.vanshajpahwa.sonora.resources.update
import app.vanshajpahwa.sonora.ui.component.ProgressDialog
import app.vanshajpahwa.sonora.ui.theme.SonoraColors
import app.vanshajpahwa.sonora.resources.close

private const val SHORTCUT_ACTION_HOME = "app.vanshajpahwa.sonora.action.HOME"
private const val SHORTCUT_ACTION_SEARCH = "app.vanshajpahwa.sonora.action.SEARCH"
private const val SHORTCUT_ACTION_LIBRARY = "app.vanshajpahwa.sonora.action.LIBRARY"

// The actions are the ones declared in the app module's shortcuts.xml. They are plain strings and
// do not follow the applicationId, so every build type sends the same three.
private fun appShortcutTab(action: String?): Any? =
    when (action) {
        SHORTCUT_ACTION_HOME -> HomeDestination
        SHORTCUT_ACTION_SEARCH -> SearchDestination
        SHORTCUT_ACTION_LIBRARY -> LibraryDestination
        else -> null
    }

fun isAppShortcutAction(action: String?): Boolean = appShortcutTab(action) != null

@OptIn(ExperimentalMaterial3Api::class, ExperimentalTime::class, ExperimentalFoundationApi::class)
@Composable
fun App(
    viewModel: SharedViewModel = koinInject(),
    remoteFeedHealth: RemoteFeedHealth = koinInject(),
) {
    val connectionStatus by remoteFeedHealth.status.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { AppSnackbar.collect() }
    val downloads: DownloadHandler = koinInject()
    LaunchedEffect(downloads) {
        downloads.waitsForWifi.collect { AppSnackbar.show(AppSnackbarMessage(getString(Res.string.download_waits_for_wifi))) }
    }
    ObserveNetwork(
        onAvailable = { remoteFeedHealth.onNetworkAvailable() },
        onLost = { remoteFeedHealth.onNetworkLost() },
    )
    LaunchedEffect(connectionStatus) {
        if (connectionStatus == ConnectionStatus.BackOnline) {
            delay(2_500)
            remoteFeedHealth.backOnlineShown()
        }
    }
    val windowSize = currentWindowAdaptiveInfo().windowSizeClass
    val navController = rememberNavController()

    val sleepTimerState by viewModel.sleepTimerState.collectAsStateWithLifecycle()
    val nowPlayingData by viewModel.nowPlayingState.collectAsStateWithLifecycle()
    val intent by viewModel.intent.collectAsStateWithLifecycle()
    val showNotificationPermissionDialog by viewModel.showNotificationPermissionDialog.collectAsStateWithLifecycle()

    val isTranslucentBottomBar by viewModel.getTranslucentBottomBar().collectAsStateWithLifecycle(DataStoreManager.FALSE)
    val isLiquidGlassEnabled by viewModel.getEnableLiquidGlass().collectAsStateWithLifecycle(DataStoreManager.FALSE)
    val dataStoreManager: DataStoreManager = koinInject()
    val firstRunGate: FirstRunGate = koinInject()
    val glassStrengthKey by dataStoreManager.glassStrength
        .collectAsStateWithLifecycle(DataStoreManager.GLASS_STRENGTH_BALANCED)
    val glassStrength = GlassStrength.fromKey(glassStrengthKey)

    val themeMode by viewModel.getThemeMode().collectAsStateWithLifecycle(DataStoreManager.THEME_MODE_DARK)
    val themeColorSource by viewModel.getThemeColorSource().collectAsStateWithLifecycle(DataStoreManager.THEME_COLOR_DEFAULT)
    val customThemeColorHex by viewModel.getCustomThemeColor().collectAsStateWithLifecycle(DataStoreManager.DEFAULT_THEME_COLOR_HEX)
    val fontChoice by viewModel.getFontFamilyChoice().collectAsStateWithLifecycle(DataStoreManager.FONT_MANROPE)
    // MiniPlayer visibility logic.
    //
    // Derived from the now-playing state rather than held as its own flag. It used to start
    // hardcoded `true` and get corrected by a LaunchedEffect a frame later, so with an empty queue
    // the mini player composed and then vanished. Any recomposition of this subtree replayed it,
    // which is why flipping the liquid-glass toggle appeared to "load" a player that should never
    // have existed. Reading the state directly means there is no wrong value to correct.
    val isShowMiniPlayer by remember {
        derivedStateOf {
            val item = nowPlayingData?.mediaItem
            item != null && item != GenericMediaItem.EMPTY
        }
    }

    val isShowNowPlaylistScreen by viewModel.isNowPlayingOpen.collectAsStateWithLifecycle()

    // Fullscreen
    var isInFullscreen by rememberSaveable {
        mutableStateOf(false)
    }

    var isNavBarVisible by rememberSaveable {
        mutableStateOf(true)
    }

    val updateInstaller = rememberUpdateInstaller()

    var showMiniPlayerMenu by remember { mutableStateOf(false) }

    val hazeState =
        rememberHazeState(
            blurEnabled = true,
        )

    LaunchedEffect(intent) {
        val intent = intent ?: return@LaunchedEffect
        val shortcutTab = appShortcutTab(intent.action)
        if (shortcutTab != null) {
            // On a cold start this runs before the graph holds its start destination, and
            // navigating then throws. The intent is cleared only after the wait, because clearing
            // it restarts this effect.
            navController.currentBackStackEntryFlow.first()
            viewModel.setIntent(null)
            viewModel.setNowPlayingOpen(false)
            val isOnTab = navController.currentBackStackEntry?.destination?.hasRoute(shortcutTab::class) == true
            if (!isOnTab) {
                navController.navigate(shortcutTab) {
                    popUpTo(navController.graph.startDestinationId) { saveState = true }
                    launchSingleTop = true
                    // Search has to end on the search page itself, where the field is, and not on
                    // a page that was left open inside the tab.
                    restoreState = shortcutTab != SearchDestination
                }
            }
            if (shortcutTab == SearchDestination) viewModel.requestSearchFocus()
            return@LaunchedEffect
        }
        val data = intent.data
        Logger.d("MainActivity", "onCreate: $data")
        if (data != null) {
            // Shared from the Spotify app, which may put words around the link.
            val spotifyLink = SpotifyLink.find(data.toString())
            if (spotifyLink != null) {
                navController.currentBackStackEntryFlow.first()
                viewModel.setIntent(null)
                viewModel.setNowPlayingOpen(false)
                navController.navigate(SpotifyImportDestination(data.toString()))
            } else if (data == "sonora://notification".toUri()) {
                viewModel.setIntent(null)
                navController.navigate(
                    NotificationDestination,
                )
            } else if (data.scheme == "sonora") {
                // sonora://watch?v=VIDEO_ID  (host="watch", no path)
                // sonora://playlist?list=PLAYLIST_ID
                // sonora://channel/CHANNEL_ID
                val segments = data.pathSegments
                // The host IS the appPath here, and the path carries only the trailing id.
                val appPath = data.host
                Logger.d("MainActivity", "sonora:// deep link, appPath: $appPath")
                viewModel.setIntent(null)
                when (appPath) {
                    "watch" -> {
                        data.getQueryParameter("v")?.let { videoId ->
                            viewModel.loadSharedMediaItem(videoId)
                        }
                    }

                    "playlist" -> {
                        data.getQueryParameter("list")?.let { playlistId ->
                            if (playlistId.startsWith("OLAK5uy_")) {
                                navController.navigate(AlbumDestination(browseId = playlistId))
                            } else if (playlistId.startsWith("VL")) {
                                navController.navigate(PlaylistDestination(playlistId = playlistId))
                            } else {
                                navController.navigate(PlaylistDestination(playlistId = "VL$playlistId"))
                            }
                        }
                    }

                    "channel", "c" -> {
                        // sonora://channel/UCxxx → segments = ["UCxxx"]
                        val artistId = segments.firstOrNull()
                        artistId?.let {
                            if (it.startsWith("UC")) {
                                navController.navigate(ArtistDestination(channelId = it))
                            } else {
                                viewModel.makeToast(getString(Res.string.this_link_is_not_supported))
                            }
                        }
                    }

                    // The notification of a flight that is being prepared.
                    "flight" -> {
                        viewModel.setNowPlayingOpen(false)
                        navController.navigate(FlightDestination) { launchSingleTop = true }
                    }

                    // The notification of an import from Spotify.
                    "spotify" -> {
                        viewModel.setNowPlayingOpen(false)
                        navController.navigate(SpotifyImportDestination()) { launchSingleTop = true }
                    }

                    "album" -> {
                        data.getQueryParameter("id")?.let { albumId ->
                            navController.navigate(AlbumDestination(browseId = albumId))
                        }
                    }

                    // sonora://firstrun opens the first run picker as a preview, on a debuggable
                    // build only. Any other build treats it as a link it does not know.
                    "firstrun" -> {
                        if (!firstRunGate.openPreview()) {
                            viewModel.makeToast(getString(Res.string.this_link_is_not_supported))
                        }
                    }

                    else -> {
                        viewModel.makeToast(getString(Res.string.this_link_is_not_supported))
                    }
                }
            } else {
                Logger.d("MainActivity", "onCreate: $data")
                when (val path = data.pathSegments.firstOrNull()) {
                    "playlist" -> {
                        data
                            .getQueryParameter("list")
                            ?.let { playlistId ->
                                viewModel.setIntent(null)
                                if (playlistId.startsWith("OLAK5uy_")) {
                                    navController.navigate(
                                        AlbumDestination(
                                            browseId = playlistId,
                                        ),
                                    )
                                } else if (playlistId.startsWith("VL")) {
                                    navController.navigate(
                                        PlaylistDestination(
                                            playlistId = playlistId,
                                        ),
                                    )
                                } else {
                                    navController.navigate(
                                        PlaylistDestination(
                                            playlistId = "VL$playlistId",
                                        ),
                                    )
                                }
                            }
                    }

                    "channel", "c" -> {
                        data.lastPathSegment?.let { artistId ->
                            if (artistId.startsWith("UC")) {
                                viewModel.setIntent(null)
                                navController.navigate(
                                    ArtistDestination(
                                        channelId = artistId,
                                    ),
                                )
                            } else {
                                viewModel.makeToast(
                                    getString(
                                        Res.string.this_link_is_not_supported,
                                    ),
                                )
                            }
                        }
                    }

                    else -> {
                        when {
                            path == "watch" -> data.getQueryParameter("v")
                            data.host == "youtu.be" -> path
                            else -> null
                        }?.let { videoId ->
                            viewModel.loadSharedMediaItem(videoId)
                        }
                    }
                }
            }
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    // The flight pages have buttons of their own where the bar and the mini player would be.
    val isOnBigControls = navBackStackEntry?.destination?.hasRoute(BigControlsDestination::class) == true
    // Searching the library leaves them out while typing, where they would cover the results.
    val isOnLibrarySearch = navBackStackEntry?.destination?.hasRoute(LibrarySearchDestination::class) == true
    val keyboard = WindowInsets.ime
    val density = LocalDensity.current
    val isKeyboardOpen by remember(density) { derivedStateOf { keyboard.getBottom(density) > 0 } }
    val isBarLeftOut =
        isOnBigControls || (isOnLibrarySearch && isKeyboardOpen) ||
            navBackStackEntry?.destination?.hasRoute(FlightDestination::class) == true ||
            navBackStackEntry?.destination?.hasRoute(SpotifyImportDestination::class) == true
    val echoOnHome = rememberEchoPlaying().takeIf { navBackStackEntry?.destination?.hasRoute(HomeDestination::class) == true }
    // Turning the phone rebuilds the activity and with it the view model, which would close the
    // player, and the full screen video turns the phone both on the way in and on the way out.
    var wasPlayerOpen by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(viewModel) {
        if (wasPlayerOpen) viewModel.setNowPlayingOpen(true)
        viewModel.isNowPlayingOpen.collect { wasPlayerOpen = it }
    }
    // The page under the full screen video or Big controls, kept while the player was open over it,
    // so that going back opens the player again.
    var pageUnderPlayer by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(navBackStackEntry) {
        Logger.d("MainActivity", "Current destination: ${navBackStackEntry?.destination?.route}")
        // Read here and not from the composition, which can still hold the page before this one.
        val page = navBackStackEntry?.destination
        if (page?.route?.contains("FullscreenDestination") == true || page?.hasRoute(BigControlsDestination::class) == true) {
            if (viewModel.isNowPlayingOpen.value) {
                pageUnderPlayer = navController.previousBackStackEntry?.destination?.route
            }
            viewModel.setNowPlayingOpen(false)
        } else if (page != null) {
            if (page?.route == pageUnderPlayer) viewModel.setNowPlayingOpen(true)
            pageUnderPlayer = null
        }
        isInFullscreen = navBackStackEntry?.destination?.hierarchy?.any {
            it.hasRoute(FullscreenDestination::class) || it.hasRoute(BigControlsDestination::class)
        } == true
    }
    var isScrolledToTop by rememberSaveable {
        mutableStateOf(false)
    }
    // Only the three tabs report their scroll position. Arriving anywhere starts with the full
    // bar, so a collapsed state from the tab just left does not follow the user onto a page that
    // will never report.
    LaunchedEffect(navBackStackEntry?.destination?.route) { isScrolledToTop = true }
    var isHomeTitleShown by rememberSaveable { mutableStateOf(true) }
    val titleScrolling by viewModel.getTitleScrolling().collectAsStateWithLifecycle(TRUE)
    val isTablet = windowSize.isWidthAtLeastBreakpoint(WIDTH_DP_MEDIUM_LOWER_BOUND)
    val isTabletLandscape = isTablet && currentOrientation() == Orientation.LANDSCAPE

    CompositionLocalProvider(
        LocalUpdateInstaller provides updateInstaller,
        LocalOfflineIds provides rememberOfflineIds(),
        LocalGlassStrength provides glassStrength,
        LocalReduceMotion provides systemAnimationsRemoved(),
        LocalCoveredByPlayer provides (isShowNowPlaylistScreen && !isTabletLandscape),
    ) {
    AppTheme(
        themeMode = themeMode,
        themeColorSource = themeColorSource,
        customThemeColor = parseThemeColorHex(customThemeColorHex),
        fontChoice = fontChoice,
        titleScrolling = titleScrolling == TRUE,
    ) {
        // Backdrop base must match the theme: white page → white glass, dark/AMOLED → black glass.
        // Read inside AppTheme so MaterialTheme reflects the resolved scheme (light background is #FFFFFF).
        val backdrop =
            rememberBackdrop(
                if (MaterialTheme.colorScheme.background.luminance() > 0.5f) SonoraColors.GlassLight else SonoraColors.GlassShade,
            )
        val barState = rememberSaveableStateHolder()
        SignInIntroHost(navController)
        FirstRunFrame(gate = firstRunGate) {
        Scaffold(
            snackbarHost = { AppSnackbarHost() },
            bottomBar = {
                if (!isTablet) {
                    AnimatedVisibility(
                        isNavBarVisible && !isBarLeftOut,
                        enter = fadeIn() + slideInHorizontally(),
                        exit = fadeOut(),
                    ) {
                        // Keeps the chosen tab while a page without the bar is open.
                        barState.SaveableStateProvider("bar") {
                            Column {
                                echoOnHome?.let { song ->
                                    EchoHomeCard(
                                        song = song,
                                        backdrop = backdrop.takeIf { isLiquidGlassEnabled == TRUE },
                                        onClick = { navController.navigate(SettingsCategoryDestination(SettingsCategory.Alexa.id)) },
                                        modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 8.dp),
                                    )
                                }
                                if (isLiquidGlassEnabled == TRUE) {
                                    LiquidGlassAppBottomNavigationBar(
                                        navController = navController,
                                        backdrop = backdrop,
                                        viewModel = viewModel,
                                        onOpenNowPlaying = { viewModel.setNowPlayingOpen(true) },
                                        isScrolledToTop = isScrolledToTop,
                                    ) { klass ->
                                        viewModel.reloadDestination(klass)
                                    }
                                } else {
                                    AppBottomNavigationBar(
                                        navController = navController,
                                        isTranslucentBackground = isTranslucentBottomBar == TRUE,
                                        // Same signal the glass variant already receives, so both bars
                                        // collapse and expand on the same triggers.
                                        isScrolledToTop = isScrolledToTop,
                                        // Handed to the bar so it can place the player relative to its
                                        // own collapse state. The glass variant already owns both for
                                        // the same reason.
                                        miniPlayer =
                                            if (isShowMiniPlayer) {
                                                { widthModifier ->
                                                    MiniPlayer(
                                                        widthModifier
                                                            .height(56.dp)
                                                            .padding(bottom = 4.dp),
                                                        backdrop = backdrop,
                                                        navController = navController,
                                                        onClick = {
                                                            viewModel.setNowPlayingOpen(true)
                                                        },
                                                        onLongClick = { showMiniPlayerMenu = true },
                                                        onClose = {
                                                            viewModel.stopPlayer()
                                                            viewModel.isServiceRunning = false
                                                        },
                                                    )
                                                }
                                            } else {
                                                null
                                            },
                                    ) { klass ->
                                        viewModel.reloadDestination(klass)
                                    }
                                }
                                // A null song makes the sheet act on whatever is playing.
                                if (showMiniPlayerMenu) {
                                    NowPlayingBottomSheet(
                                        onDismiss = { showMiniPlayerMenu = false },
                                        navController = navController,
                                        song = null,
                                    )
                                }
                            }
                        }
                    }
                }
            },
            content = { innerPadding ->
                Box(Modifier.fillMaxSize()) {
                    val besideBar = if (isTablet) sideBarInset() else 0.dp
                    Row(
                        Modifier.fillMaxSize(),
                    ) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .weight(1f),
                        ) {
                            // Only the page is ever sampled, on every size. A mini player still leaving
                            // after a fold would otherwise be inside the layer it samples.
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .then(
                                        if (isLiquidGlassEnabled == TRUE && !(isTablet && isInFullscreen)) {
                                            Modifier.layerBackdrop(backdrop)
                                        } else {
                                            Modifier
                                        },
                                    ).hazeSource(hazeState),
                            ) {
                                CompositionLocalProvider(LocalSideBarInset provides besideBar) {
                                    AppNavigationGraph(
                                        innerPadding = innerPadding,
                                        navController = navController,
                                        hideNavBar = {
                                            isNavBarVisible = false
                                        },
                                        showNavBar = {
                                            isNavBarVisible = true
                                        },
                                        showNowPlayingSheet = {
                                            viewModel.setNowPlayingOpen(true)
                                        },
                                        onScrolling = {
                                            isScrolledToTop = it
                                        },
                                        onHomeTitle = { isHomeTitleShown = it },
                                    )
                                }
                            }
                            // Beside the page in this Box and never in it: glass inside the layer it
                            // samples is a render feedback loop.
                            if (isTablet && !isInFullscreen) {
                                val isHome = navBackStackEntry?.destination?.hasRoute(HomeDestination::class) != false
                                AppSideBar(
                                    navController = navController,
                                    backdrop = backdrop.takeIf { isLiquidGlassEnabled == TRUE },
                                    isTranslucentBackground = isTranslucentBottomBar == TRUE,
                                    showsLogo = !isHome || !isHomeTitleShown,
                                ) { klass ->
                                    viewModel.reloadDestination(klass)
                                }
                            }
                            if (isTablet && !isInFullscreen) {
                                echoOnHome?.let { song ->
                                    EchoHomeCard(
                                        song = song,
                                        backdrop = backdrop.takeIf { isLiquidGlassEnabled == TRUE },
                                        onClick = { navController.navigate(SettingsCategoryDestination(SettingsCategory.Alexa.id)) },
                                        modifier =
                                            Modifier
                                                .align(Alignment.BottomCenter)
                                                .padding(innerPadding)
                                                .padding(start = besideBar)
                                                .padding(bottom = if (isShowMiniPlayer) 64.dp else 8.dp)
                                                .fillMaxWidth(0.8f)
                                                .padding(horizontal = 12.dp),
                                    )
                                }
                            }
                            this@Row.AnimatedVisibility(
                                modifier =
                                    Modifier
                                        .padding(innerPadding)
                                        .padding(start = besideBar)
                                        .align(Alignment.BottomCenter),
                                visible = isShowMiniPlayer && isTablet && !isInFullscreen && !isBarLeftOut,
                                // Rises from below rather than sliding in from the side. The bar
                                // lives at the bottom of the screen, so entering from off-screen
                                // bottom is the motion its position implies; a horizontal slide
                                // reads as the wrong object arriving. Exit mirrors it so the same
                                // thing appears to leave the way it came.
                                enter =
                                    slideInVertically(
                                        initialOffsetY = { it },
                                        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
                                    ) + fadeIn(animationSpec = tween(220)),
                                exit =
                                    slideOutVertically(
                                        targetOffsetY = { it },
                                        animationSpec = tween(200),
                                    ) + fadeOut(animationSpec = tween(160)),
                            ) {
                                MiniPlayer(
                                    if (getPlatform() == Platform.Android) {
                                        Modifier
                                            .height(56.dp)
                                            .fillMaxWidth(0.8f)
                                            .padding(
                                                horizontal = 12.dp,
                                            ).padding(
                                                bottom = 4.dp,
                                            )
                                    } else {
                                        Modifier
                                            .fillMaxWidth()
                                            .height(84.dp)
                                            .background(Color.Transparent)
                                            .hazeEffect(hazeState, style = HazeMaterials.ultraThin()) {
                                                blurEnabled = true
                                            }
                                    },
                                    backdrop = backdrop,
                                    navController = navController,
                                    onClick = {
                                        viewModel.setNowPlayingOpen(true)
                                    },
                                    onLongClick = { showMiniPlayerMenu = true },
                                    onClose = {
                                        viewModel.stopPlayer()
                                        viewModel.isServiceRunning = false
                                    },
                                )
                            }
                        }
                        if (isTablet && isTabletLandscape && !isInFullscreen) {
                            AnimatedVisibility(
                                isShowNowPlaylistScreen,
                                enter = expandHorizontally() + fadeIn(),
                                exit = fadeOut() + shrinkHorizontally(),
                            ) {
                                Row(
                                    Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(0.35f),
                                ) {
                                    Spacer(Modifier.width(8.dp))
                                    Box(
                                        Modifier
                                            .padding(
                                                innerPadding.copy(
                                                    start = 0.dp,
                                                    top = 0.dp,
                                                    bottom = 0.dp,
                                                ),
                                            ).clip(
                                                SonoraShapes.Container,
                                            ),
                                    ) {
                                        ForceDarkContent(underSystemBars = false) {
                                            NowPlayingScreenContent(
                                                navController = navController,
                                                sharedViewModel = viewModel,
                                                isExpanded = true,
                                                dismissIcon = SonoraIcons.ArrowForwardIos,
                                            ) {
                                                viewModel.setNowPlayingOpen(false)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (isShowNowPlaylistScreen && !isTabletLandscape) {
                    CompositionLocalProvider(LocalCoveredByPlayer provides false) {
                        ForceDarkContent {
                            NowPlayingScreen(
                                navController = navController,
                            ) {
                                viewModel.setNowPlayingOpen(false)
                            }
                        }
                    }
                }

                if (sleepTimerState.isDone) {
                    Logger.w("MainActivity", "Sleep Timer Done: $sleepTimerState")
                    ProgressDialog(
                        title = stringResource(Res.string.good_night),
                        text = stringResource(Res.string.sleep_timer_off),
                        showProgress = false,
                        closeText = stringResource(Res.string.close),
                        onDismiss = { viewModel.stopSleepTimer() },
                    )
                }


            },
        )
        }
    }
    }
}
