package app.vanshajpahwa.sonora.ui.screen.home

import app.vanshajpahwa.sonora.resources.look_classic_action
import app.vanshajpahwa.sonora.resources.look_classic_text
import app.vanshajpahwa.sonora.resources.look_classic_title
import app.vanshajpahwa.sonora.resources.look_glass_action
import app.vanshajpahwa.sonora.resources.look_glass_text
import app.vanshajpahwa.sonora.resources.look_glass_title
import app.vanshajpahwa.sonora.resources.glass_back_off
import app.vanshajpahwa.sonora.utils.LookOffer
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import app.vanshajpahwa.domain.data.entities.ArtistEntity
import app.vanshajpahwa.domain.data.entities.NotificationEntity
import app.vanshajpahwa.domain.extension.now
import app.vanshajpahwa.sonora.expect.ui.hasNotificationPermission
import app.vanshajpahwa.sonora.expect.ui.rememberNotificationPermissionRequest
import app.vanshajpahwa.sonora.extension.formatTimeAgo
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.album
import app.vanshajpahwa.sonora.resources.artist_following
import app.vanshajpahwa.sonora.resources.follow
import app.vanshajpahwa.sonora.resources.glass_promo_on
import app.vanshajpahwa.sonora.resources.go_to_log_in_page
import app.vanshajpahwa.sonora.resources.hide
import app.vanshajpahwa.sonora.resources.release_alerts_blocked
import app.vanshajpahwa.sonora.resources.release_alerts_description
import app.vanshajpahwa.sonora.resources.release_alerts_title
import app.vanshajpahwa.sonora.resources.sign_in_offer_text
import app.vanshajpahwa.sonora.resources.sign_in_offer_title
import app.vanshajpahwa.sonora.resources.undo
import app.vanshajpahwa.sonora.resources.whats_new_empty
import app.vanshajpahwa.sonora.resources.whats_new_find_artists
import app.vanshajpahwa.sonora.resources.whats_new_subtitle
import app.vanshajpahwa.sonora.resources.whats_new_title
import app.vanshajpahwa.sonora.resources.whats_new_today
import app.vanshajpahwa.sonora.resources.whats_new_type_single
import app.vanshajpahwa.sonora.resources.whats_new_yesterday
import app.vanshajpahwa.sonora.resources.your_top_artists
import app.vanshajpahwa.sonora.ui.component.AppSnackbar
import app.vanshajpahwa.sonora.ui.component.AppSnackbarMessage
import app.vanshajpahwa.sonora.ui.component.ArtworkGlow
import app.vanshajpahwa.sonora.ui.component.ArtworkGlowBackground
import app.vanshajpahwa.sonora.ui.component.CenterLoadingBox
import app.vanshajpahwa.sonora.ui.component.EndOfPage
import app.vanshajpahwa.sonora.ui.component.HomeArtistBubble
import app.vanshajpahwa.sonora.ui.component.HomeGutter
import app.vanshajpahwa.sonora.ui.component.HomeSectionHeader
import app.vanshajpahwa.sonora.ui.component.SignInCard
import app.vanshajpahwa.sonora.ui.component.SignInIntro
import app.vanshajpahwa.sonora.ui.component.glassPageCardFill
import app.vanshajpahwa.sonora.ui.component.rememberGlassTheme
import app.vanshajpahwa.sonora.ui.component.rememberHolderPainter
import app.vanshajpahwa.sonora.ui.icon.RssFeed
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.navigation.destination.list.AlbumDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.ArtistDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.search.SearchDestination
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.NotificationViewModel
import app.vanshajpahwa.sonora.viewModel.SharedViewModel
import app.vanshajpahwa.sonora.viewModel.WhatsNewBlogPost
import app.vanshajpahwa.sonora.viewModel.WhatsNewRelease
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.format
import kotlinx.datetime.format.MonthNames
import kotlinx.datetime.format.Padding
import kotlinx.datetime.format.char
import kotlinx.datetime.minus
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import app.vanshajpahwa.sonora.ui.component.SonoraTopBar
import app.vanshajpahwa.sonora.ui.component.BackButton
import app.vanshajpahwa.sonora.ui.component.SonoraProgressBar
import app.vanshajpahwa.sonora.ui.component.SonoraSwitch

/**
 * The What's new page: releases from followed artists, grouped by the day they were found.
 *
 * The list is filled by the followed-artist check, which runs once a day and again when this page
 * is opened, whether or not alerts are on. The card at the top only decides if the daily check may
 * also post a system notification.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    navController: NavController,
    viewModel: NotificationViewModel = koinViewModel(),
    sharedViewModel: SharedViewModel = koinInject(),
) {
    val days by viewModel.days.collectAsStateWithLifecycle()
    val followsNobody by viewModel.followsNobody.collectAsStateWithLifecycle()
    val suggestedArtists by viewModel.suggestedArtists.collectAsStateWithLifecycle()
    val followedSuggestions by viewModel.followedSuggestions.collectAsStateWithLifecycle()
    val checking by viewModel.checking.collectAsStateWithLifecycle()
    val alertsEnabled by viewModel.releaseAlertsEnabled.collectAsStateWithLifecycle()
    val signInOffer by viewModel.signInOfferVisible.collectAsStateWithLifecycle()

    // The stored setting alone is not enough to show the switch on: with the permission taken away
    // in system settings no alert can be posted, whatever was chosen here earlier.
    var permissionGranted by remember { mutableStateOf(hasNotificationPermission()) }
    var permissionRefused by remember { mutableStateOf(false) }
    val requestPermission =
        rememberNotificationPermissionRequest { granted ->
            permissionGranted = granted
            permissionRefused = !granted
            if (granted) viewModel.setReleaseAlertsEnabled(true)
        }

    val glassTheme = rememberGlassTheme()
    Box(Modifier.fillMaxSize()) {
        if (glassTheme) {
            ArtworkGlowBackground(ArtworkGlow.color, Modifier.matchParentSize())
        }
        Column {
            SonoraTopBar(
                // A fill would cover the glow behind the page.
                modifier = if (glassTheme) Modifier else Modifier.background(MaterialTheme.colorScheme.surface),
                contentColor = MaterialTheme.colorScheme.onSurface,
                title = {
                    Column {
                        Text(
                            text = stringResource(Res.string.whats_new_title),
                            style = typo().titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = stringResource(Res.string.whats_new_subtitle),
                            style = typo().bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                },
                navigation = { BackButton(onBack = { navController.navigateUp() }) },
            )
            // Shown while a release check runs. The strip keeps its height when idle, so the list
            // does not move when a check starts or ends.
            Box(Modifier.fillMaxWidth().height(2.dp)) {
                if (checking) {
                    SonoraProgressBar(
                        progress = null,
                        modifier = Modifier.fillMaxSize(),
                        trackColor = Color.Transparent,
                    )
                }
            }
            val loaded = days
            // Keyed on loading only. Keyed on the list, every new row would fade the whole page.
            Crossfade(targetState = loaded == null) { loading ->
                if (loading) {
                    Box(
                        Modifier.fillMaxSize(),
                    ) {
                        CenterLoadingBox(modifier = Modifier.align(Alignment.Center))
                    }
                } else {
                    val list = loaded.orEmpty()
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        item(key = "look") { LookOfferCard(sharedViewModel, glassTheme) }
                        item(key = "alerts") {
                            ReleaseAlertsCard(
                                glass = glassTheme,
                                checked = alertsEnabled && permissionGranted,
                                blocked = permissionRefused,
                                onCheckedChange = { wanted ->
                                    if (wanted) {
                                        requestPermission()
                                    } else {
                                        permissionRefused = false
                                        viewModel.setReleaseAlertsEnabled(false)
                                    }
                                },
                            )
                        }
                        if (list.isEmpty()) {
                            item(key = "empty") {
                                WhatsNewEmpty(
                                    showFindArtists = followsNobody,
                                    suggestions = suggestedArtists,
                                    followedIds = followedSuggestions,
                                    onOpenArtist = { artist ->
                                        navController.navigate(ArtistDestination(channelId = artist.channelId))
                                    },
                                    onFollowChange = viewModel::setSuggestionFollowed,
                                    onFindArtists = {
                                        navController.navigate(SearchDestination) {
                                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                )
                            }
                        }
                        list.forEach { day ->
                            item(key = "day-${day.date}") {
                                HomeSectionHeader(
                                    title = dayLabel(day.date),
                                    modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
                                )
                            }
                            items(day.entries, key = { it.key }) { entry ->
                                when (entry) {
                                    is WhatsNewRelease ->
                                        ReleaseRow(
                                            release = entry,
                                            onOpen = {
                                                navController.navigate(AlbumDestination(browseId = entry.browseId))
                                            },
                                            onOpenArtist = {
                                                navController.navigate(ArtistDestination(channelId = entry.artistChannelId))
                                            },
                                        )

                                    // The item insets itself by 5dp; this brings it to the 16dp gutter.
                                    is WhatsNewBlogPost ->
                                        Box(Modifier.padding(horizontal = 11.dp)) {
                                            BlogNotificationItem(entry.notification)
                                        }
                                }
                            }
                        }
                        if (signInOffer) {
                            item(key = "sign_in") {
                                SignInCard(
                                    title = stringResource(Res.string.sign_in_offer_title),
                                    text = stringResource(Res.string.sign_in_offer_text),
                                    actionLabel = stringResource(Res.string.go_to_log_in_page),
                                    onAction = { SignInIntro.open() },
                                    glass = glassTheme,
                                    hideLabel = stringResource(Res.string.hide),
                                    onHide = { viewModel.hideSignInOffer() },
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                )
                            }
                        }
                        item(key = "end") {
                            EndOfPage()
                        }
                    }
                }
            }
        }
    }
}

/** Says which look is on and offers the other one. Hidden, it stays away until the look changes. */
@Composable
private fun LookOfferCard(
    sharedViewModel: SharedViewModel,
    glass: Boolean,
) {
    val offer by sharedViewModel.lookOffer.collectAsStateWithLifecycle()
    val shown = offer ?: return
    val toClassic = shown == LookOffer.CLASSIC
    val message = stringResource(if (toClassic) Res.string.glass_back_off else Res.string.glass_promo_on)
    val undoLabel = stringResource(Res.string.undo)
    SignInCard(
        title = stringResource(if (toClassic) Res.string.look_glass_title else Res.string.look_classic_title),
        text = stringResource(if (toClassic) Res.string.look_glass_text else Res.string.look_classic_text),
        actionLabel = stringResource(if (toClassic) Res.string.look_glass_action else Res.string.look_classic_action),
        onAction = {
            sharedViewModel.switchLook(shown)
            AppSnackbar.show(
                AppSnackbarMessage(message, undoLabel) {
                    sharedViewModel.switchLook(if (toClassic) LookOffer.GLASS else LookOffer.CLASSIC)
                },
            )
        },
        glass = glass,
        hideLabel = stringResource(Res.string.hide),
        onHide = { sharedViewModel.hideLookOffer(shown) },
        // Glass is the look the app is made for, so leaving it is offered quietly.
        mainAction = !toClassic,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

private val whatsNewDateFormat =
    LocalDate.Format {
        day(Padding.NONE)
        char(' ')
        monthName(MonthNames.ENGLISH_ABBREVIATED)
        char(' ')
        year()
    }

/** Today and yesterday by name, any earlier day by its date. */
@Composable
private fun dayLabel(date: LocalDate): String {
    val today = remember { now().date }
    return when (date) {
        today -> stringResource(Res.string.whats_new_today)
        today.minus(DatePeriod(days = 1)) -> stringResource(Res.string.whats_new_yesterday)
        else -> date.format(whatsNewDateFormat)
    }
}

@Composable
private fun ReleaseAlertsCard(
    glass: Boolean,
    checked: Boolean,
    blocked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(SonoraShapes.Container)
                .background(if (glass) glassPageCardFill() else MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(Res.string.release_alerts_title),
                    style = typo().labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(Res.string.release_alerts_description),
                    style = typo().bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(12.dp))
            SonoraSwitch(
                checked = checked,
                onCheckedChange = onCheckedChange,
            )
        }
        if (blocked) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(Res.string.release_alerts_blocked),
                style = typo().bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

/**
 * The page with no releases to list. With nobody followed it also offers [suggestions], the
 * user's most played artists, to follow from here, and the way to Search under them.
 */
@Composable
private fun WhatsNewEmpty(
    showFindArtists: Boolean,
    suggestions: List<ArtistEntity>,
    followedIds: Set<String>,
    onOpenArtist: (ArtistEntity) -> Unit,
    onFollowChange: (ArtistEntity, Boolean) -> Unit,
    onFindArtists: () -> Unit,
) {
    // The side padding is on the text, not the column, so the row of artists runs edge to edge.
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.whats_new_empty),
            style = typo().bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp),
        )
        if (showFindArtists) {
            if (suggestions.isNotEmpty()) {
                Spacer(Modifier.height(28.dp))
                HomeSectionHeader(title = stringResource(Res.string.your_top_artists))
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = HomeGutter),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    suggestions.forEach { artist ->
                        val isFollowed = artist.channelId in followedIds
                        SuggestedArtist(
                            artist = artist,
                            isFollowed = isFollowed,
                            onOpen = { onOpenArtist(artist) },
                            onToggleFollow = { onFollowChange(artist, !isFollowed) },
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            Spacer(Modifier.height(16.dp))
            // typo() styles carry the on-background text colour, so the label states its own:
            // inside a stock Button it would be light text on the light accent fill.
            Text(
                text = stringResource(Res.string.whats_new_find_artists),
                style = typo().bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onPrimary,
                modifier =
                    Modifier
                        .clip(SonoraShapes.Capsule)
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable(onClick = onFindArtists)
                        .padding(horizontal = 20.dp, vertical = 12.dp),
            )
        }
    }
}

private val SuggestedArtistSize = 96.dp

/** One suggested artist: the portrait and name open their page, the capsule under them follows. */
@Composable
private fun SuggestedArtist(
    artist: ArtistEntity,
    isFollowed: Boolean,
    onOpen: () -> Unit,
    onToggleFollow: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HomeArtistBubble(
            name = artist.name,
            thumbnail = artist.thumbnails,
            size = SuggestedArtistSize,
            onClick = onOpen,
        )
        Spacer(Modifier.height(8.dp))
        // Filled with the accent once followed, as on the artist page. The label states its own
        // colour on both fills, since typo() carries the on-background colour.
        Text(
            text = stringResource(if (isFollowed) Res.string.artist_following else Res.string.follow),
            style = typo().bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color =
                if (isFollowed) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            modifier =
                Modifier
                    .clip(SonoraShapes.Capsule)
                    .background(
                        if (isFollowed) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
                        },
                    ).clickable(onClick = onToggleFollow)
                    .padding(horizontal = 14.dp, vertical = 7.dp),
        )
    }
}

/**
 * One release. The row opens the album or single; the artist's picture at the end opens the
 * artist, which is the only way from this page to their profile.
 */
@Composable
private fun ReleaseRow(
    release: WhatsNewRelease,
    onOpen: () -> Unit,
    onOpenArtist: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(onClick = onOpen)
                .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model =
                ImageRequest
                    .Builder(LocalPlatformContext.current)
                    .data(release.thumbnail)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .diskCacheKey(release.thumbnail)
                    .crossfade(true)
                    .build(),
            placeholder = rememberHolderPainter(),
            error = rememberHolderPainter(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier =
                Modifier
                    .size(56.dp)
                    .clip(SonoraShapes.Media),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = release.title,
                style = typo().titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            val type =
                stringResource(if (release.isAlbum) Res.string.album else Res.string.whats_new_type_single)
            Text(
                text = "$type, ${release.artistName}",
                style = typo().bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier =
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onOpenArtist),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model =
                    ImageRequest
                        .Builder(LocalPlatformContext.current)
                        .data(release.artistThumbnail)
                        .diskCachePolicy(CachePolicy.ENABLED)
                        .diskCacheKey(release.artistThumbnail)
                        .crossfade(true)
                        .build(),
                placeholder = rememberHolderPainter(),
                error = rememberHolderPainter(),
                contentDescription = release.artistName,
                contentScale = ContentScale.Crop,
                modifier =
                    Modifier
                        .size(36.dp)
                        .clip(CircleShape),
            )
        }
    }
}

@Composable
fun BlogNotificationItem(notification: NotificationEntity) {
    val uriHandler = LocalUriHandler.current
    val link = notification.link
    Box(
        modifier =
            Modifier
                .padding(5.dp)
                .fillMaxWidth(),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .clickable(enabled = !link.isNullOrEmpty()) {
                    link?.let { uriHandler.openUri(it) }
                },
        ) {
            Box(
                modifier =
                    Modifier
                        .align(Alignment.Top)
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = SonoraIcons.RssFeed,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(Modifier.padding(end = 56.dp)) {
                Text(text = "New blog post", style = typo().titleSmall)
                Spacer(modifier = Modifier.height(3.dp))
                Text(text = notification.name, style = typo().titleMedium)
                notification.description?.takeIf { it.isNotBlank() }?.let { desc ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = desc,
                        style = typo().bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Text(
            text = notification.time.formatTimeAgo(),
            style = typo().titleSmall,
            modifier =
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 15.dp),
        )
    }
}
