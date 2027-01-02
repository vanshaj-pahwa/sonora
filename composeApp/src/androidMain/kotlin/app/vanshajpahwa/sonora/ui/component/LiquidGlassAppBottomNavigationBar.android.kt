package app.vanshajpahwa.sonora.ui.component

import android.graphics.Bitmap
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.ConstraintSet
import androidx.constraintlayout.compose.Dimension
import androidx.constraintlayout.compose.Visibility
import androidx.core.graphics.scale
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import app.vanshajpahwa.domain.data.player.GenericMediaItem
import app.vanshajpahwa.logger.Logger
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.ui.navigation.destination.home.HomeDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.library.LibraryDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.search.SearchDestination
import app.vanshajpahwa.sonora.ui.navigation.currentTab
import app.vanshajpahwa.sonora.ui.navigation.openTab
import app.vanshajpahwa.sonora.ui.navigation.returnToTab
import app.vanshajpahwa.sonora.ui.screen.MiniPlayer
import app.vanshajpahwa.sonora.ui.theme.LocalGlassStrength
import app.vanshajpahwa.sonora.ui.theme.LocalIsDarkTheme
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.nio.IntBuffer
import kotlin.reflect.KClass
import kotlin.time.Duration.Companion.seconds

private const val TAG = "LiquidGlassAppBottomNavigationBar"

/** Side margin shared by the tab bar and the mini player above it. */
private val BarSideMargin = 12.dp

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
actual fun LiquidGlassAppBottomNavigationBar(
    startDestination: Any,
    navController: NavController,
    backdrop: PlatformBackdrop,
    viewModel: SharedViewModel,
    isScrolledToTop: Boolean,
    onOpenNowPlaying: () -> Unit,
    reloadDestinationIfNeeded: (KClass<*>) -> Unit,
) {
    val layer = rememberGraphicsLayer()
    val glassStrength = LocalGlassStrength.current
    val toolbarInteraction = rememberGlassInteraction()
    val searchFabInteraction = rememberGlassInteraction()
    val luminance = rememberGlassLuminance(layer)

    val nowPlayingData by viewModel.nowPlayingState.collectAsStateWithLifecycle()
    // MiniPlayer visibility logic
    var isShowMiniPlayer by rememberSaveable {
        mutableStateOf(true)
    }

    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val bottomNavScreens =
        listOf(
            BottomNavScreen.Home,
            BottomNavScreen.Search,
            BottomNavScreen.Library,
        )
    // All three tabs live in the bar. Search used to sit outside it in its own circular FAB, which
    // meant turning liquid glass on or off changed the app's navigation structure and not just its
    // material: two tabs plus a floating button in one mode, three equal tabs in the other. The
    // information architecture is not a styling choice, so it no longer moves with the toggle.
    val barTabs = bottomNavScreens
    var selectedIndex by rememberSaveable {
        mutableIntStateOf(
            when (startDestination) {
                is HomeDestination -> BottomNavScreen.Home.ordinal
                is SearchDestination -> BottomNavScreen.Search.ordinal
                is LibraryDestination -> BottomNavScreen.Library.ordinal
                else -> BottomNavScreen.Home.ordinal // Default to Home if not recognized
            },
        )
    }
    var isExpanded by rememberSaveable {
        mutableStateOf(true)
    }

    var isInSearchDestination by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(nowPlayingData) {
        isShowMiniPlayer = !(nowPlayingData?.mediaItem == null || nowPlayingData?.mediaItem == GenericMediaItem.EMPTY)
    }

    LaunchedEffect(currentBackStackEntry) {
        currentBackStackEntry?.destination?.let { current ->
            Logger.d(TAG, "LiquidGlassAppBottomNavigationBar: current route: ${current.route}")
            isInSearchDestination = current.hasRoute(SearchDestination::class)
            // Back from one tab can land on another without a tap, so the highlight follows the
            // destination. Screens opened inside a tab keep that tab highlighted.
            selectedIndex = navController.currentTab().ordinal
        }
    }

    var updateConstraints by remember {
        mutableStateOf(true)
    }

    var constraintSet by remember {
        mutableStateOf(
            decoupledConstraints(isShowMiniPlayer, isExpanded),
        )
    }

    LaunchedEffect(isShowMiniPlayer, isExpanded) {
        constraintSet = decoupledConstraints(isShowMiniPlayer, isExpanded)
        updateConstraints = false
    }

    LaunchedEffect(updateConstraints) {
        if (updateConstraints) {
            constraintSet = decoupledConstraints(isShowMiniPlayer, isExpanded)
            updateConstraints = false
        }
    }

    LaunchedEffect(isScrolledToTop) {
        Logger.d(TAG, "isScrolledToTop: $isScrolledToTop")
        // Search follows the scroll like every other tab, matching the plain bar.
        isExpanded = isScrolledToTop
    }

    fun selectTab(index: Int) {
        val screen = bottomNavScreens.find { it.ordinal == index } ?: return
        if (selectedIndex == index) {
            if (currentBackStackEntry?.destination?.hierarchy?.any {
                    it.hasRoute(screen.destination::class)
                } == true
            ) {
                reloadDestinationIfNeeded(screen.destination::class)
            } else {
                navController.returnToTab(screen.destination)
            }
        } else {
            selectedIndex = index
            navController.openTab(screen.destination)
        }
    }

    ConstraintLayout(
        constraintSet = constraintSet,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    WindowInsets.navigationBars.asPaddingValues(),
                ).padding(
                    bottom = 8.dp,
                ).imePadding(),
        animateChangesSpec = tween(300),
    ) {
        // Expanded, the bar spans the screen inside the same side margin as the mini player above
        // it, so the two line up as one column. Collapsed, it is a single button at the start.
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier =
                Modifier
                    .then(
                        if (isExpanded) {
                            Modifier.fillMaxWidth().padding(horizontal = BarSideMargin)
                        } else {
                            Modifier.padding(start = 16.dp).wrapContentSize()
                        },
                    ).layoutId("toolbar")
                    // Only a new size. A new constraint set places the bar again, so reacting to its
                    // position would lay out and draw the page on every frame.
                    .onSizeChanged { updateConstraints = true },
        ) {
            if (isExpanded) {
                LiquidGlassTabBar(
                    tabs = barTabs,
                    selectedTab = barTabs.indexOfFirst { it.ordinal == selectedIndex },
                    backdrop = backdrop,
                    layer = layer,
                    luminance = luminance,
                    onTabSelected = { position -> selectTab(barTabs[position].ordinal) },
                )
                // The separate Search FAB was retired when Search became a real tab. Keeping both
                // would have given Search two entry points sitting side by side.
            } else {
                // The collapsed bar offers somewhere to GO, never the screen already on display.
                //
                // It used to render whichever tab was selected, which made it a dead control every
                // time: a Home icon while on Home, a Search icon while on Search. Search is the
                // useful destination from anywhere else and is also what the FAB offered before the
                // bar collapsed, so that is what it shows; on Search itself it flips to Home, which
                // is the way back.
                val isSearch = isInSearchDestination
                val collapsedScreen =
                    if (isSearch) BottomNavScreen.Home else BottomNavScreen.Search
                // The button is an icon alone, so the tab's name is given to a screen reader here.
                val collapsedLabel = stringResource(collapsedScreen.title)
                Box(
                    modifier =
                        Modifier
                            .size(48.dp)
                            .drawInteractiveGlass(
                                LocalIsDarkTheme.current,
                                backdrop,
                                layer,
                                luminance,
                                CircleShape,
                                toolbarInteraction,
                                strength = glassStrength,
                                carriesText = true,
                            // Goes where the icon says it goes. The bar still re-expands on its own
                            // when the content scrolls back to the top, so nothing is lost by this
                            // button navigating instead of unfolding the bar.
                            ).clickable { selectTab(collapsedScreen.ordinal) }
                            .semantics { contentDescription = collapsedLabel },
                    contentAlignment = Alignment.Center,
                ) {
                    CompositionLocalProvider(
                        LocalContentColor provides
                            glassBarContentColor().copy(alpha = GLASS_BAR_INACTIVE_ALPHA),
                    ) {
                        collapsedScreen.icon(false)
                    }
                }
            }
        }
        MiniPlayer(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = BarSideMargin)
                .height(56.dp)
                .layoutId("miniPlayer"),
            backdrop = backdrop,
            onClick = {
                onOpenNowPlaying()
            },
            onClose = {
                viewModel.stopPlayer()
                viewModel.isServiceRunning = false
            },
        )
    }
}

private fun decoupledConstraints(
    isMiniplayerShow: Boolean = true,
    isExpanded: Boolean,
): ConstraintSet =
    ConstraintSet {
        val toolbar = createRefFor("toolbar")
        constrain(toolbar) {
            bottom.linkTo(parent.bottom)
            height = Dimension.wrapContent
            if (!isExpanded) {
                start.linkTo(parent.start)
                width = Dimension.wrapContent
            } else {
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                width = Dimension.fillToConstraints
            }
        }
        val miniPlayer = createRefFor("miniPlayer")
        constrain(miniPlayer) {
            if (!isExpanded) {
                start.linkTo(toolbar.end)
                end.linkTo(parent.end)
                top.linkTo(toolbar.top)
                bottom.linkTo(toolbar.bottom)
                width = if (isMiniplayerShow) Dimension.fillToConstraints else Dimension.wrapContent
            } else {
                start.linkTo(parent.start)
                end.linkTo(parent.end)
                bottom.linkTo(toolbar.top, margin = 12.dp)
                width = if (isMiniplayerShow) Dimension.matchParent else Dimension.wrapContent
            }
            visibility =
                if (isMiniplayerShow) {
                    Visibility.Visible
                } else {
                    Visibility.Gone
                }
        }
    }

@Composable
internal actual fun LiquidGlassSideTabs(
    tabs: List<BottomNavScreen>,
    selectedTab: Int,
    backdrop: PlatformBackdrop,
    onTabSelected: (Int) -> Unit,
) {
    val layer = rememberGraphicsLayer()
    LiquidGlassTabBar(
        tabs = tabs,
        selectedTab = selectedTab,
        backdrop = backdrop,
        layer = layer,
        luminance = rememberGlassLuminance(layer),
        vertical = true,
        onTabSelected = onTabSelected,
    )
}

/** How bright the page under a glass bar is, from 0 to 1. The bar records what it covers in [layer]. */
@Composable
private fun rememberGlassLuminance(layer: GraphicsLayer): Float {
    val luminanceAnimation = remember { Animatable(0f) }

    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(layer, lifecycle) {
        val buffer = IntBuffer.allocate(25)
        // Only while the app is on screen: nobody sees the bar otherwise.
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (isActive) {
                try {
                    // On the main thread: a layer whose recording was dropped, as with the screen off,
                    // draws the page again here, and Compose crashes when that runs on another thread.
                    val imageBitmap = layer.toImageBitmap()
                    withContext(Dispatchers.IO) {
                        val thumbnail =
                            imageBitmap
                                .asAndroidBitmap()
                                .scale(5, 5, false)
                                .copy(Bitmap.Config.ARGB_8888, false)
                        buffer.rewind()
                        thumbnail.copyPixelsToBuffer(buffer)
                    }
                } catch (e: Exception) {
                    Logger.e(TAG, "Error getting pixels from layer: ${e.localizedMessage}")
                }
                val averageLuminance =
                    (0 until 25).sumOf { index ->
                        val color = buffer.get(index)
                        val r = (color shr 16 and 0xFF) / 255f
                        val g = (color shr 8 and 0xFF) / 255f
                        val b = (color and 0xFF) / 255f
                        0.2126 * r + 0.7152 * g + 0.0722 * b
                    } / 25
                luminanceAnimation.followLuminance(averageLuminance.toFloat())
                delay(1.seconds)
            }
        }
    }
    return luminanceAnimation.value
}
