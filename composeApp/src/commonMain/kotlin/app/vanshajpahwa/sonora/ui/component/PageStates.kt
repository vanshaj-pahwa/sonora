package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import app.vanshajpahwa.sonora.ui.component.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.navigate_back
import app.vanshajpahwa.sonora.resources.downloaded
import app.vanshajpahwa.sonora.resources.state_error_body
import app.vanshajpahwa.sonora.resources.state_error_retry
import app.vanshajpahwa.sonora.resources.state_error_title
import app.vanshajpahwa.sonora.resources.state_no_results_body
import app.vanshajpahwa.sonora.resources.state_no_results_title
import app.vanshajpahwa.sonora.resources.state_offline_body
import app.vanshajpahwa.sonora.resources.state_offline_title
import app.vanshajpahwa.sonora.ui.icon.ArrowBackIosNew
import app.vanshajpahwa.sonora.ui.icon.CloudOff
import app.vanshajpahwa.sonora.ui.icon.Search
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.ConnectionStatus
import app.vanshajpahwa.sonora.viewModel.RemoteFeedHealth
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

/** True while the app has no connection, by the same signal the rest of the app reports it with. */
@Composable
fun rememberIsOffline(remoteFeedHealth: RemoteFeedHealth = koinInject()): Boolean {
    val status by remoteFeedHealth.status.collectAsStateWithLifecycle()
    return status == ConnectionStatus.Offline
}

/**
 * The card a page shows at its top while the app is offline: what is wrong, what still works,
 * and the way to it. The caller decides when it is shown.
 *
 * [glass] is true on a page with the artwork glow behind it, where a card takes the page card
 * veil instead of a surface colour.
 */
@Composable
fun OfflineCard(
    onOpenDownloaded: () -> Unit,
    modifier: Modifier = Modifier,
    glass: Boolean = false,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(SonoraShapes.Container)
                .background(
                    if (glass) {
                        glassPageCardFill()
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    },
                ).padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = SonoraIcons.CloudOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(Res.string.state_offline_title),
                style = typo().titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(Res.string.state_offline_body),
                style = typo().bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(10.dp))
        FilledCapsuleButton(label = stringResource(Res.string.downloaded), onClick = onOpenDownloaded)
    }
}

/**
 * What a page shows in place of content that failed to load. The wording is fixed: whatever the
 * server or the exception said belongs in the log, not on screen. [onRetry] runs the page's own
 * reload.
 */
@Composable
fun ErrorState(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.state_error_title),
            style = typo().titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(Res.string.state_error_body),
            style = typo().bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(16.dp))
        FilledCapsuleButton(label = stringResource(Res.string.state_error_retry), onClick = onRetry)
    }
}

/** The two lines a search shows when nothing matched [query]. Recent searches go under it. */
@Composable
fun NoResultsState(
    query: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(Res.string.state_no_results_title, query),
            style = typo().titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(Res.string.state_no_results_body),
            style = typo().bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * What a list shows when it has nothing in it: one line saying what goes here and, when
 * [actionLabel] and [onAction] are given, the one button that leads to it.
 */
@Composable
fun EmptyListState(
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    glass: Boolean = false,
    // The icon on the button, for an action that is not a search.
    actionIcon: ImageVector = SonoraIcons.Search,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message,
            style = typo().bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(16.dp))
            FindCapsuleButton(label = actionLabel, glass = glass, onClick = onAction, icon = actionIcon)
        }
    }
}

/**
 * The button that sends the user to Search to find something for a list. Outlined, or a soft
 * fill with [glass], where nothing on the page carries an outline.
 */
@Composable
fun FindCapsuleButton(
    label: String,
    glass: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = SonoraIcons.Search,
) {
    Row(
        modifier =
            modifier
                .clip(SonoraShapes.Capsule)
                .then(
                    if (glass) {
                        Modifier.background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                    } else {
                        Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, SonoraShapes.Capsule)
                    },
                ).clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = typo().labelLarge,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
        )
    }
}

// typo() styles carry the on-background text colour, so a label on the accent fill states its own.
@Composable
private fun FilledCapsuleButton(
    label: String,
    onClick: () -> Unit,
) {
    Text(
        text = label,
        style = typo().bodyMedium.copy(fontWeight = FontWeight.SemiBold),
        color = MaterialTheme.colorScheme.onPrimary,
        maxLines = 1,
        modifier =
            Modifier
                .clip(SonoraShapes.Capsule)
                .background(MaterialTheme.colorScheme.primary)
                .clickable(role = Role.Button, onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 10.dp),
    )
}

/**
 * The page behind the loading and failed states of an artist, album or playlist page. Those
 * pages are always dark, so this paints black, or the artwork glow with [glass], and never the
 * theme background. [onBack] puts the page's back button at the top start.
 */
@Composable
fun DetailPageStateBox(
    glass: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(modifier = modifier.fillMaxSize().then(if (glass) Modifier else Modifier.background(Color.Black))) {
        if (glass) ArtworkGlowBackground(ArtworkGlow.color, Modifier.matchParentSize())
        content()
        IconButton(
            onClick = onBack,
            modifier =
                Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .size(48.dp)
                    .artworkControlScrim(),
        ) {
            Icon(
                imageVector = SonoraIcons.ArrowBackIosNew,
                contentDescription = stringResource(Res.string.navigate_back),
                tint = Color.White,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
