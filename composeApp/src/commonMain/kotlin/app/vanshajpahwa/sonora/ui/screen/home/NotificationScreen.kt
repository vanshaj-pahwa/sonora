package app.vanshajpahwa.sonora.ui.screen.home

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import app.vanshajpahwa.domain.data.entities.NotificationEntity
import app.vanshajpahwa.domain.extension.now
import app.vanshajpahwa.sonora.expect.ui.hasNotificationPermission
import app.vanshajpahwa.sonora.expect.ui.rememberNotificationPermissionRequest
import app.vanshajpahwa.sonora.extension.formatTimeAgo
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.album
import app.vanshajpahwa.sonora.resources.release_alerts_blocked
import app.vanshajpahwa.sonora.resources.release_alerts_description
import app.vanshajpahwa.sonora.resources.release_alerts_title
import app.vanshajpahwa.sonora.resources.whats_new_empty
import app.vanshajpahwa.sonora.resources.whats_new_find_artists
import app.vanshajpahwa.sonora.resources.whats_new_subtitle
import app.vanshajpahwa.sonora.resources.whats_new_title
import app.vanshajpahwa.sonora.resources.whats_new_today
import app.vanshajpahwa.sonora.resources.whats_new_type_single
import app.vanshajpahwa.sonora.resources.whats_new_yesterday
import app.vanshajpahwa.sonora.ui.component.CenterLoadingBox
import app.vanshajpahwa.sonora.ui.component.EndOfPage
import app.vanshajpahwa.sonora.ui.component.HomeSectionHeader
import app.vanshajpahwa.sonora.ui.component.RippleIconButton
import app.vanshajpahwa.sonora.ui.component.rememberHolderPainter
import app.vanshajpahwa.sonora.ui.icon.ArrowBackIosNew
import app.vanshajpahwa.sonora.ui.icon.RssFeed
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.navigation.destination.list.AlbumDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.list.ArtistDestination
import app.vanshajpahwa.sonora.ui.navigation.destination.search.SearchDestination
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.NotificationViewModel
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
import org.koin.compose.viewmodel.koinViewModel

/**
 * The What's new page: releases from followed artists, grouped by the day they were found.
 *
 * The list is filled by the daily followed-artist check whether or not alerts are on. The card at
 * the top only decides if that check may also post a system notification.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    navController: NavController,
    viewModel: NotificationViewModel = koinViewModel(),
) {
    val days by viewModel.days.collectAsStateWithLifecycle()
    val followsNobody by viewModel.followsNobody.collectAsStateWithLifecycle()
    val alertsEnabled by viewModel.releaseAlertsEnabled.collectAsStateWithLifecycle()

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

    Column {
        TopAppBar(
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
            navigationIcon = {
                RippleIconButton(
                    imageVector = SonoraIcons.ArrowBackIosNew,
                    tint = MaterialTheme.colorScheme.onSurface,
                ) {
                    navController.navigateUp()
                }
            },
        )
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
                    item(key = "alerts") {
                        ReleaseAlertsCard(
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
                    item(key = "end") {
                        EndOfPage()
                    }
                }
            }
        }
    }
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
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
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
            Switch(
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

@Composable
private fun WhatsNewEmpty(
    showFindArtists: Boolean,
    onFindArtists: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.whats_new_empty),
            style = typo().bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (showFindArtists) {
            Spacer(Modifier.height(16.dp))
            Button(onClick = onFindArtists) {
                Text(
                    text = stringResource(Res.string.whats_new_find_artists),
                    style = typo().labelSmall,
                )
            }
        }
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
