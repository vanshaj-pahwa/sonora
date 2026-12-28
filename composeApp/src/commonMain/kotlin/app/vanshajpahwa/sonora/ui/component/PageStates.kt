package app.vanshajpahwa.sonora.ui.component

import app.vanshajpahwa.domain.mediaservice.handler.OfflineMusic
import app.vanshajpahwa.domain.mediaservice.handler.NetworkKind
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.downloaded
import app.vanshajpahwa.sonora.resources.state_error_body
import app.vanshajpahwa.sonora.resources.state_error_retry
import app.vanshajpahwa.sonora.resources.state_error_title
import app.vanshajpahwa.sonora.resources.state_no_results_body
import app.vanshajpahwa.sonora.resources.state_no_results_title
import app.vanshajpahwa.sonora.resources.state_offline_body
import app.vanshajpahwa.sonora.resources.state_offline_title
import app.vanshajpahwa.sonora.ui.icon.CloudOff
import app.vanshajpahwa.sonora.ui.icon.Search
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.ConnectionStatus
import app.vanshajpahwa.sonora.viewModel.RemoteFeedHealth
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import app.vanshajpahwa.sonora.ui.theme.SonoraColors

/** True while the phone has no connection, or has one and every request over it fails. */
@Composable
fun rememberIsOffline(
    remoteFeedHealth: RemoteFeedHealth = koinInject(),
    offlineMusic: OfflineMusic = koinInject(),
): Boolean {
    val status by remoteFeedHealth.status.collectAsStateWithLifecycle()
    val network by offlineMusic.network.collectAsStateWithLifecycle()
    return status == ConnectionStatus.Offline || network == NetworkKind.None
}

/**
 * The card a page shows at its top while the app is offline: what is wrong, what still works,
 * and the way to it. The caller decides when it is shown.
 *
 * [glass] is true on a page with the artwork glow behind it, where a card takes the page card
 * veil instead of a surface colour.
 *
 * @param quiet draws the button as a Quiet one, for a page that shows another Main action.
 */
@Composable
fun OfflineCard(
    onOpenDownloaded: () -> Unit,
    modifier: Modifier = Modifier,
    glass: Boolean = false,
    quiet: Boolean = false,
) {
    OfflineNotice(text = stringResource(Res.string.state_offline_body), modifier = modifier, glass = glass) {
        val label = stringResource(Res.string.downloaded)
        if (quiet) {
            QuietButton(text = label, onClick = onOpenDownloaded, size = SonoraButtonSize.Card)
        } else {
            MainButton(text = label, onClick = onOpenDownloaded, size = SonoraButtonSize.Card)
        }
    }
}

/** The card behind [OfflineCard], for a page with its own line of text or its own [button]. */
@Composable
fun OfflineNotice(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = SonoraIcons.CloudOff,
    glass: Boolean = false,
    onClick: (() -> Unit)? = null,
    button: (@Composable () -> Unit)? = null,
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
                ).then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
                .padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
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
                text = text,
                style = typo().bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (button != null) {
            Spacer(Modifier.width(10.dp))
            button()
        }
    }
}

/**
 * What a page shows in place of content that failed to load. The wording is fixed: whatever the
 * server or the exception said belongs in the log, not on screen. [onRetry] runs the page's own
 * reload. [quiet] draws the button as a Quiet one, for a page that shows another Main action.
 */
@Composable
fun ErrorState(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    quiet: Boolean = false,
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
        val label = stringResource(Res.string.state_error_retry)
        if (quiet) {
            QuietButton(text = label, onClick = onRetry)
        } else {
            MainButton(text = label, onClick = onRetry)
        }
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
 * [actionLabel] and [onAction] are given, the one button that leads to it. [title] goes above it.
 */
@Composable
fun EmptyListState(
    message: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    glass: Boolean = false,
    // The icon on the button, for an action that is not a search.
    actionIcon: ImageVector = SonoraIcons.Search,
    title: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (title != null) {
            Text(
                text = title,
                style = typo().titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
        }
        Text(
            text = message,
            style = typo().bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(16.dp))
            MainButton(text = actionLabel, onClick = onAction, icon = actionIcon)
        }
    }
}

/** The button under a list that sends the user to Search to find more for it. */
@Composable
fun FindCapsuleButton(
    label: String,
    glass: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = SonoraIcons.Search,
) {
    QuietButton(text = label, onClick = onClick, modifier = modifier, icon = icon)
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
    Box(modifier = modifier.fillMaxSize().then(if (glass) Modifier else Modifier.background(SonoraColors.Shade))) {
        if (glass) ArtworkGlowBackground(ArtworkGlow.color, Modifier.matchParentSize())
        content()
        DetailBackButton(onBack = onBack, modifier = Modifier.align(Alignment.TopStart))
    }
}
