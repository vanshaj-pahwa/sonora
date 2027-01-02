package app.vanshajpahwa.sonora.ui.component

import androidx.compose.animation.animateColorAsState
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.navigation.currentTab
import app.vanshajpahwa.sonora.ui.navigation.openTab
import app.vanshajpahwa.sonora.ui.navigation.returnToTab
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.movableContentOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import app.vanshajpahwa.sonora.ui.navigation.destination.home.HomeDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.library.LibraryDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.search.SearchDestination
import app.vanshajpahwa.sonora.ui.theme.LocalReduceMotion
import app.vanshajpahwa.sonora.ui.theme.typo
import org.jetbrains.compose.resources.stringResource
import kotlin.reflect.KClass
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import app.vanshajpahwa.sonora.resources.*
import app.vanshajpahwa.sonora.ui.theme.SonoraColors

/**
 * Opacity of the capsule when the translucent setting is on, which it is by default.
 *
 * Kept below opaque on purpose: seeing content through the bar is the effect. Sharpness rather
 * than brightness is what competes with the labels, so the fix for legibility is [translucentFade]
 * behind the bar, not a higher value here.
 */
private const val TRANSLUCENT_BAR_ALPHA = 0.85f

/**
 * A fade from clear to the page colour behind the bar and mini player, so artwork and text
 * scrolling underneath are dimmed before they reach the labels.
 */
@Composable
private fun translucentFade(enabled: Boolean): Modifier {
    if (!enabled) return Modifier
    val bg = MaterialTheme.colorScheme.background
    return Modifier.background(
        Brush.verticalGradient(
            0f to Color.Transparent,
            0.3f to bg.copy(alpha = 0.85f),
            1f to bg.copy(alpha = 0.95f),
        ),
    )
}

/**
 * The floating capsule nav bar.
 *
 * Detached from the screen edge rather than spanning it. That is the whole point of the shape: an
 * edge-to-edge bar is the Material default and reads as "an Android app", while a capsule reads as
 * a deliberate one. The glass variant on the other side of the `isLiquidGlass` toggle is already
 * shaped this way, so this also stops the two variants looking like different apps.
 *
 * The active tab takes a filled accent pill behind icon and label together, not a tint on the icon
 * alone. A colour-only cue has to compete with album art bleeding through a translucent bar; a
 * filled shape does not, and it survives the artwork behind it changing on every track.
 *
 * All three tabs keep their labels. Icon-only inactive tabs look cleaner in a screenshot and cost
 * real discoverability on the control people press most, so the trade is not worth taking here.
 */
@Composable
fun AppBottomNavigationBar(
    startDestination: Any = HomeDestination,
    navController: NavController,
    isTranslucentBackground: Boolean = false,
    isScrolledToTop: Boolean = true,
    // Drawn by this bar rather than stacked above it by the caller, because where it belongs
    // depends on the collapse state: beside the button when collapsed, above the capsule when not.
    // The modifier passed in carries the width, so the caller only decides height and padding.
    miniPlayer: (@Composable (Modifier) -> Unit)? = null,
    reloadDestinationIfNeeded: (KClass<*>) -> Unit = { _ -> },
) {
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val bottomNavScreens =
        listOf(
            BottomNavScreen.Home,
            BottomNavScreen.Search,
            BottomNavScreen.Library,
        )
    var selectedIndex by rememberSaveable {
        mutableIntStateOf(
            when (startDestination) {
                is HomeDestination -> BottomNavScreen.Home.ordinal
                is SearchDestination -> BottomNavScreen.Search.ordinal
                is LibraryDestination -> BottomNavScreen.Library.ordinal
                else -> BottomNavScreen.Home.ordinal
            },
        )
    }

    // The bar follows the scroll on every tab, Search included: expanded at the top and collapsed
    // once you move, so the tabs never change shape between screens. The collapsed button offers
    // somewhere to GO rather than the screen already on display, which is why it shows Search
    // everywhere except on Search itself, where it shows Home as the way back.
    var isInSearchDestination by remember { mutableStateOf(false) }
    LaunchedEffect(currentBackStackEntry) {
        currentBackStackEntry?.destination?.let { current ->
            isInSearchDestination = current.hasRoute(SearchDestination::class)
            // Back from one tab can land on another without a tap, so the highlight follows the
            // destination. Screens opened inside a tab keep that tab highlighted.
            selectedIndex = navController.currentTab().ordinal
        }
    }
    var isExpanded by remember { mutableStateOf(true) }
    LaunchedEffect(isScrolledToTop) { isExpanded = isScrolledToTop }

    // Moved between the two layouts rather than rebuilt in each. Collapsed and expanded are
    // different subtrees, so the player would otherwise be disposed and recomposed every time the
    // bar changes shape, re-reading its artwork and re-extracting its palette in the middle of a
    // scroll. movableContentOf carries the state across instead, which is what makes the change of
    // shape free rather than the most expensive frame in the gesture.
    val latestMiniPlayer by rememberUpdatedState(miniPlayer)
    val movableMiniPlayer =
        remember {
            movableContentOf<Modifier> { widthModifier ->
                latestMiniPlayer?.invoke(widthModifier)
            }
        }

    if (!isExpanded) {
        val collapsedScreen =
            if (isInSearchDestination) BottomNavScreen.Home else BottomNavScreen.Search
        // One line, not two. Collapsed leaves a single small button, and a full width mini player
        // stacked over it reads as a row with almost nothing in it, so the player takes the space
        // the tabs gave up and the two sit together.
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .then(translucentFade(isTranslucentBackground))
                    .navigationBarsPadding()
                    .padding(start = 16.dp, top = 24.dp, end = 16.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val collapsedSource = remember { MutableInteractionSource() }
            // The button is an icon alone, so the tab's name is given to a screen reader here.
            val collapsedLabel = stringResource(collapsedScreen.title)
            Box(
                modifier =
                    Modifier
                        .pressScale(collapsedSource)
                        // 56dp rather than the 48dp floor: this is the only navigation control on
                        // screen while collapsed, and a dark circle on a dark page is easy to lose.
                        .size(56.dp)
                        .shadow(elevation = 8.dp, shape = CircleShape)
                        .clip(CircleShape)
                        .background(
                            if (isTranslucentBackground) {
                                MaterialTheme.colorScheme.surfaceContainer.copy(alpha = TRANSLUCENT_BAR_ALPHA)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                        ).selectable(
                            selected = false,
                            onClick = {
                                selectedIndex = collapsedScreen.ordinal
                                navController.openTab(collapsedScreen.destination)
                            },
                            role = Role.Tab,
                            interactionSource = collapsedSource,
                            indication = null,
                        ).semantics { contentDescription = collapsedLabel },
                contentAlignment = Alignment.Center,
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides MaterialTheme.colorScheme.onSurfaceVariant,
                ) {
                    collapsedScreen.icon(false)
                }
            }
            if (miniPlayer != null) {
                Spacer(Modifier.width(12.dp))
                movableMiniPlayer(Modifier.weight(1f))
            }
        }
        return
    }

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .then(translucentFade(isTranslucentBackground))
                .navigationBarsPadding()
                .padding(start = 16.dp, top = 24.dp, end = 16.dp, bottom = 12.dp),
    ) {
        if (miniPlayer != null) movableMiniPlayer(Modifier.fillMaxWidth())
        BoxWithConstraints(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .shadow(elevation = 8.dp, shape = SonoraShapes.Capsule)
                    .clip(SonoraShapes.Capsule)
                    .background(
                        // Translucent mode still needs a floor under the text. Album art scrolling
                        // behind a fully transparent capsule made the labels unreadable on light
                        // covers, which is the "looks like a bug" case rather than a glass effect.
                        if (isTranslucentBackground) {
                            MaterialTheme.colorScheme.surfaceContainer.copy(alpha = TRANSLUCENT_BAR_ALPHA)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainer
                        },
                    ).padding(horizontal = 6.dp, vertical = 6.dp),
        ) {
            // One pill that travels, rather than a pill fading out under the old tab while another
            // fades in under the new one. A cross fade reads as two separate shapes blinking; a
            // single moving indicator reads as one object being carried to where you pointed, and
            // it is the thing that tells you the tabs are siblings. The glass variant already
            // slides its blob, so this also stops the two nav bars behaving differently.
            //
            // Every tab takes weight(1f), so each is exactly this wide and the offset is a plain
            // multiple of the index. No measurement of individual children is needed.
            val itemWidth = maxWidth / bottomNavScreens.size
            val pillOffset by animateDpAsState(
                targetValue = itemWidth * selectedIndex,
                animationSpec = if (LocalReduceMotion.current) snap() else tween(PILL_SLIDE_MILLIS),
                label = "navPillOffset",
            )
            // matchParentSize keeps the pill out of the parent's own size calculation, so the row of
            // tabs still decides the capsule height and the pill just fills whatever that turns out
            // to be. Declared before the Row so it paints behind the icons and labels.
            Box(Modifier.matchParentSize()) {
                Box(
                    Modifier
                        .offset(x = pillOffset)
                        .width(itemWidth)
                        .fillMaxHeight()
                        .clip(SonoraShapes.Capsule)
                        .background(MaterialTheme.colorScheme.primary),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                bottomNavScreens.forEach { screen ->
                    val selected = selectedIndex == screen.ordinal
                    NavCapsuleItem(
                        screen = screen,
                        selected = selected,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (selected) {
                                if (currentBackStackEntry?.destination?.hierarchy?.any {
                                        it.hasRoute(screen.destination::class)
                                    } == true
                                ) {
                                    reloadDestinationIfNeeded(screen.destination::class)
                                } else {
                                    navController.returnToTab(screen.destination)
                                }
                            } else {
                                selectedIndex = screen.ordinal
                                navController.openTab(screen.destination)
                            }
                        },
                    )
                }
            }
        }
    }
}

private const val PILL_SLIDE_MILLIS = 200

@Composable
private fun NavCapsuleItem(
    screen: BottomNavScreen,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // The accent is light in the dark theme and dark in the light one, and the user can pick it, so
    // the text on it is whichever of black and white reads better.
    val accent = MaterialTheme.colorScheme.primary
    val onAccent =
        if (contrastRatio(SonoraColors.Shade, accent) >= contrastRatio(SonoraColors.OnArtwork, accent)) {
            SonoraColors.Shade
        } else {
            SonoraColors.OnArtwork
        }
    val content by animateColorAsState(
        targetValue =
            if (selected) onAccent else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = tween(220),
        label = "navContent",
    )
    val interaction = remember { MutableInteractionSource() }

    Column(
        modifier =
            modifier
                // 48dp is the floor for a comfortable target; the capsule's own padding sits
                // outside it so the touch area is not eaten by the rounded shape.
                .heightIn(min = 48.dp)
                .clip(SonoraShapes.Capsule)
                .pressScale(interaction)
                .selectable(
                    selected = selected,
                    onClick = onClick,
                    role = Role.Tab,
                    interactionSource = interaction,
                    indication = null,
                ).padding(vertical = 8.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // BottomNavScreen.icon is a pre-baked composable with no tint parameter, so the colour has
        // to arrive through LocalContentColor, which is what Icon falls back to.
        CompositionLocalProvider(LocalContentColor provides content) {
            screen.icon(selected)
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = stringResource(screen.title),
            style = typo().bodySmall,
            color = content,
        )
    }
}

private val SideTabHeight = 64.dp
private val SideTabPadding = 4.dp

/** From this window height there is room for the logo above the bar. */
private val LogoFrom = 400.dp

/** The side bar is narrow, so its labels stop growing before they are cut off. */
private const val SIDE_BAR_FONT_SCALE = 1.5f

/**
 * The tabs of a wide window: the capsule of the bottom bar turned upright, floating over the page,
 * with the logo above it.
 *
 * @param backdrop the page under the bar for the glass theme, which must not hold the bar itself.
 * Null draws the plain capsule.
 * @param showsLogo false while the page says the name of the app in the same place.
 */
@Composable
fun AppSideBar(
    navController: NavController,
    backdrop: PlatformBackdrop?,
    isTranslucentBackground: Boolean,
    showsLogo: Boolean,
    modifier: Modifier = Modifier,
    reloadDestinationIfNeeded: (KClass<*>) -> Unit = { _ -> },
) {
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val tabs = listOf(BottomNavScreen.Home, BottomNavScreen.Search, BottomNavScreen.Library)
    var selectedIndex by rememberSaveable { mutableIntStateOf(BottomNavScreen.Home.ordinal) }
    LaunchedEffect(currentBackStackEntry) {
        if (currentBackStackEntry != null) selectedIndex = navController.currentTab().ordinal
    }
    val select = { index: Int ->
        val screen = tabs[index]
        if (selectedIndex != index) {
            selectedIndex = index
            navController.openTab(screen.destination)
        } else if (currentBackStackEntry?.destination?.hierarchy?.any { it.hasRoute(screen.destination::class) } == true) {
            reloadDestinationIfNeeded(screen.destination::class)
        } else {
            navController.returnToTab(screen.destination)
        }
    }
    val density = LocalDensity.current
    BoxWithConstraints(modifier.fillMaxHeight().padding(start = sideBarEdge() + SideBarMargin).width(SideBarWidth)) {
        if (maxHeight >= LogoFrom) {
            AnimatedVisibility(
                visible = showsLogo,
                enter = fadeIn(tween(300)),
                exit = fadeOut(tween(300)),
                modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding(),
            ) {
                Box(Modifier.height(64.dp), contentAlignment = Alignment.Center) { LogoMark(Modifier.width(30.dp)) }
            }
        }
        CompositionLocalProvider(
            LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(SIDE_BAR_FONT_SCALE)),
        ) {
            Box(Modifier.align(Alignment.Center)) {
                if (backdrop != null) {
                    LiquidGlassSideTabs(tabs, selectedIndex, backdrop, select)
                } else {
                    PlainSideTabs(tabs, selectedIndex, isTranslucentBackground, select)
                }
            }
        }
    }
}

@Composable
private fun PlainSideTabs(
    tabs: List<BottomNavScreen>,
    selectedIndex: Int,
    isTranslucentBackground: Boolean,
    onSelect: (Int) -> Unit,
) {
    val pillOffset by animateDpAsState(
        targetValue = SideTabHeight * selectedIndex,
        animationSpec = if (LocalReduceMotion.current) snap() else tween(PILL_SLIDE_MILLIS),
        label = "sidePillOffset",
    )
    Box(
        Modifier
            .width(SideBarWidth)
            .shadow(elevation = 8.dp, shape = SonoraShapes.Capsule)
            .clip(SonoraShapes.Capsule)
            .background(MaterialTheme.colorScheme.surfaceContainer.copy(alpha = if (isTranslucentBackground) TRANSLUCENT_BAR_ALPHA else 1f))
            .padding(SideTabPadding),
    ) {
        Box(
            Modifier
                .offset(y = pillOffset)
                .fillMaxWidth()
                .height(SideTabHeight)
                .clip(SonoraShapes.Capsule)
                .background(MaterialTheme.colorScheme.primary),
        )
        Column {
            tabs.forEach { screen ->
                NavCapsuleItem(
                    screen = screen,
                    selected = selectedIndex == screen.ordinal,
                    onClick = { onSelect(screen.ordinal) },
                    modifier = Modifier.fillMaxWidth().height(SideTabHeight),
                )
            }
        }
    }
}
