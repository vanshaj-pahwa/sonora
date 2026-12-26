package app.vanshajpahwa.sonora.ui.screen.home

import app.vanshajpahwa.sonora.resources.storage_played_songs_offline
import app.vanshajpahwa.sonora.resources.storage_clear_played_songs_offline
import org.jetbrains.compose.resources.pluralStringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.sonora.extension.bytesToMB
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.cancel
import app.vanshajpahwa.sonora.resources.clear
import app.vanshajpahwa.sonora.resources.downloaded_cache
import app.vanshajpahwa.sonora.resources.glass_promo_dismiss
import app.vanshajpahwa.sonora.resources.limit_player_cache
import app.vanshajpahwa.sonora.resources.player_cache
import app.vanshajpahwa.sonora.resources.spotify_canvas_cache
import app.vanshajpahwa.sonora.resources.storage_canvas
import app.vanshajpahwa.sonora.resources.storage_clear_canvas_message
import app.vanshajpahwa.sonora.resources.storage_clear_canvas_title
import app.vanshajpahwa.sonora.resources.storage_clear_downloads_message
import app.vanshajpahwa.sonora.resources.storage_clear_downloads_title
import app.vanshajpahwa.sonora.resources.storage_clear_pictures_message
import app.vanshajpahwa.sonora.resources.storage_clear_pictures_title
import app.vanshajpahwa.sonora.resources.storage_clear_played_songs_message
import app.vanshajpahwa.sonora.resources.storage_clear_played_songs_title
import app.vanshajpahwa.sonora.resources.storage_downloads
import app.vanshajpahwa.sonora.resources.storage_downloads_none
import app.vanshajpahwa.sonora.resources.storage_limit_footer
import app.vanshajpahwa.sonora.resources.storage_limit_group
import app.vanshajpahwa.sonora.resources.storage_limit_hint
import app.vanshajpahwa.sonora.resources.storage_limit_none
import app.vanshajpahwa.sonora.resources.storage_limit_title
import app.vanshajpahwa.sonora.resources.storage_pictures
import app.vanshajpahwa.sonora.resources.storage_played_songs
import app.vanshajpahwa.sonora.resources.storage_played_songs_size
import app.vanshajpahwa.sonora.resources.storage_size_gb
import app.vanshajpahwa.sonora.resources.storage_size_mb
import app.vanshajpahwa.sonora.resources.storage_used_by_sonora
import app.vanshajpahwa.sonora.resources.thumbnail_cache
import app.vanshajpahwa.sonora.ui.component.LocalSettingsSearchQuery
import app.vanshajpahwa.sonora.ui.component.QuietButton
import app.vanshajpahwa.sonora.ui.component.SonoraButtonSize
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.SettingBasicAlertState
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.LocalPlatformContext
import org.jetbrains.compose.resources.stringResource
import app.vanshajpahwa.sonora.ui.component.PickerOption

private const val NO_LIMIT = -1

/** The limits offered for played songs, in MB as they are stored. */
private val LIMIT_CHOICES = listOf(1000, 2000, 5000, 10000, NO_LIMIT)

/** Played songs above this, with no limit set, are worth pointing out once. */
private const val LIMIT_HINT_BYTES = 5L * 1024 * 1024 * 1024

/** A size as the settings pages show it: whole MB up to 1000 MB, GB with one decimal above. */
@Composable
internal fun storageSizeText(bytes: Long): String {
    val mb = bytes.bytesToMB()
    if (mb <= 1000) return stringResource(Res.string.storage_size_mb, mb.toInt())
    val tenths = (mb * 10 + 512) / 1024
    return stringResource(Res.string.storage_size_gb, "${tenths / 10}.${tenths % 10}")
}

/**
 * A stored limit in words. The choices are round thousands of MB and read as whole GB; any other
 * stored value is shown as the size it is.
 */
@Composable
private fun limitText(mb: Int): String =
    when {
        mb == NO_LIMIT -> stringResource(Res.string.storage_limit_none)
        mb < 1000 -> stringResource(Res.string.storage_size_mb, mb)
        mb % 1000 == 0 -> stringResource(Res.string.storage_size_gb, (mb / 1000).toString())
        else -> stringResource(Res.string.storage_size_gb, "${mb / 1000}.${mb % 1000 / 100}")
    }

@OptIn(ExperimentalCoilApi::class)
@Composable
internal fun SettingsStorageSection(
    viewModel: SettingsViewModel,
    translucentCards: Boolean,
    onOpenDownloads: (() -> Unit)? = null,
) {
    val platformContext = LocalPlatformContext.current
    val searching = LocalSettingsSearchQuery.current.isNotBlank()
    val spotifyLoggedIn by viewModel.spotifyLogIn.collectAsStateWithLifecycle()
    val playerCache by viewModel.cacheSize.collectAsStateWithLifecycle()
    val downloadedCache by viewModel.downloadedCacheSize.collectAsStateWithLifecycle()
    val thumbnailCache by viewModel.thumbCacheSize.collectAsStateWithLifecycle()
    val canvasCache by viewModel.canvasCacheSize.collectAsStateWithLifecycle()
    val limit by viewModel.playerCacheLimit.collectAsStateWithLifecycle()
    val limitHint by viewModel.playerCacheLimitHint.collectAsStateWithLifecycle()
    val fraction by viewModel.fraction.collectAsStateWithLifecycle()
    val offlineSongs by viewModel.playedOfflineSongs.collectAsStateWithLifecycle()

    val played = playerCache ?: 0L
    val pictures = thumbnailCache ?: 0L
    val downloads = downloadedCache ?: 0L
    val canvas = canvasCache ?: 0L
    val rest = fraction.otherBytes
    val total = played + pictures + downloads + canvas + rest

    val primary = MaterialTheme.colorScheme.primary
    val restColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f)
    val playedColor = primary
    val picturesColor = primary.copy(alpha = 0.6f)
    val downloadsColor = primary.copy(alpha = 0.38f)
    val canvasColor = primary.copy(alpha = 0.22f)

    val playedSize = storageSizeText(played)
    val picturesSize = storageSizeText(pictures)
    val downloadsSize = storageSizeText(downloads)
    val canvasSize = storageSizeText(canvas)

    val clearLabel = stringResource(Res.string.clear)
    val cancelLabel = stringResource(Res.string.cancel)
    val askBeforeClearing: (String, String, () -> Unit) -> Unit = { title, message, clear ->
        viewModel.setBasicAlertData(
            SettingBasicAlertState(
                title = title,
                message = message,
                confirm = clearLabel to clear,
                dismiss = cancelLabel,
                danger = true,
            ),
        )
    }

    Column(Modifier.fillMaxWidth().padding(top = 6.dp)) {
        // The total, the bar and the hint are not settings, so a search has nothing to match in them.
        if (!searching) {
            Text(
                text = storageSizeText(total),
                style = typo().titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = 4.dp, top = 8.dp),
            )
            Text(
                text = stringResource(Res.string.storage_used_by_sonora),
                style = typo().bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 4.dp, top = 2.dp),
            )
            StorageBar(
                parts =
                    listOf(
                        played to playedColor,
                        pictures to picturesColor,
                        downloads to downloadsColor,
                        canvas to canvasColor,
                        rest to restColor,
                    ),
                emptyColor = restColor,
                modifier = Modifier.padding(top = 12.dp, bottom = 20.dp),
            )
            if (limitHint && limit == NO_LIMIT && played > LIMIT_HINT_BYTES) {
                SettingsGroup(title = null, translucentCards = translucentCards) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(Res.string.storage_limit_hint, playedSize),
                            style = typo().bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f).padding(vertical = 8.dp),
                        )
                        Box(
                            modifier =
                                Modifier
                                    .clip(SonoraShapes.Capsule)
                                    .clickable(role = Role.Button) { viewModel.dismissPlayerCacheLimitHint() }
                                    .heightIn(min = 48.dp)
                                    .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(Res.string.glass_promo_dismiss),
                                style = typo().labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }

        SettingsGroup(title = null, translucentCards = translucentCards) {
            val clearPlayedTitle = stringResource(Res.string.storage_clear_played_songs_title)
            val clearPlayedMessage =
                listOfNotNull(
                    stringResource(Res.string.storage_clear_played_songs_message, playedSize),
                    offlineSongs.takeIf { it > 0 }?.let { pluralStringResource(Res.plurals.storage_clear_played_songs_offline, it, it) },
                ).joinToString(" ")
            StorageRow(
                title = stringResource(Res.string.storage_played_songs),
                sizeText =
                    stringResource(Res.string.storage_played_songs_size, playedSize) + "\n" +
                        stringResource(Res.string.storage_played_songs_offline),
                dotColor = if (played > 0L) playedColor else restColor,
                searchTerms = stringResource(Res.string.player_cache),
                clearLabel = clearLabel,
                clearDescription = clearPlayedTitle,
                onClear =
                    if (played > 0L) {
                        { askBeforeClearing(clearPlayedTitle, clearPlayedMessage) { viewModel.clearPlayerCache() } }
                    } else {
                        null
                    },
            )

            val clearPicturesTitle = stringResource(Res.string.storage_clear_pictures_title)
            val clearPicturesMessage = stringResource(Res.string.storage_clear_pictures_message, picturesSize)
            StorageRow(
                title = stringResource(Res.string.storage_pictures),
                sizeText = picturesSize,
                dotColor = if (pictures > 0L) picturesColor else restColor,
                searchTerms = stringResource(Res.string.thumbnail_cache),
                clearLabel = clearLabel,
                clearDescription = clearPicturesTitle,
                onClear =
                    if (pictures > 0L) {
                        {
                            askBeforeClearing(clearPicturesTitle, clearPicturesMessage) {
                                viewModel.clearThumbnailCache(platformContext)
                            }
                        }
                    } else {
                        null
                    },
            )

            val clearDownloadsTitle = stringResource(Res.string.storage_clear_downloads_title)
            val clearDownloadsMessage = stringResource(Res.string.storage_clear_downloads_message, downloadsSize)
            StorageRow(
                title = stringResource(Res.string.storage_downloads),
                sizeText = if (downloads > 0L) downloadsSize else stringResource(Res.string.storage_downloads_none),
                dotColor = if (downloads > 0L) downloadsColor else restColor,
                searchTerms = stringResource(Res.string.downloaded_cache),
                clearLabel = clearLabel,
                clearDescription = clearDownloadsTitle,
                onClear =
                    if (downloads > 0L) {
                        {
                            askBeforeClearing(clearDownloadsTitle, clearDownloadsMessage) {
                                viewModel.clearDownloadedCache()
                            }
                        }
                    } else {
                        null
                    },
                onOpen = onOpenDownloads,
            )

            // Canvas videos come from Spotify, so the row is for someone who has linked an account
            // or still has some of them stored.
            if (spotifyLoggedIn || canvas > 0L) {
                val clearCanvasTitle = stringResource(Res.string.storage_clear_canvas_title)
                val clearCanvasMessage = stringResource(Res.string.storage_clear_canvas_message, canvasSize)
                StorageRow(
                    title = stringResource(Res.string.storage_canvas),
                    sizeText = canvasSize,
                    dotColor = if (canvas > 0L) canvasColor else restColor,
                    searchTerms = stringResource(Res.string.spotify_canvas_cache),
                    clearLabel = clearLabel,
                    clearDescription = clearCanvasTitle,
                    onClear =
                        if (canvas > 0L) {
                            { askBeforeClearing(clearCanvasTitle, clearCanvasMessage) { viewModel.clearCanvasCache() } }
                        } else {
                            null
                        },
                )
            }
        }

        SettingsGroup(
            title = stringResource(Res.string.storage_limit_group),
            translucentCards = translucentCards,
            footer = stringResource(Res.string.storage_limit_footer),
        ) {
            // A stored limit that is not one of the choices stays selectable until another is picked.
            val stored = limit
            val values =
                if (stored != null && stored !in LIMIT_CHOICES) {
                    (LIMIT_CHOICES + stored).sortedBy { if (it == NO_LIMIT) Int.MAX_VALUE else it }
                } else {
                    LIMIT_CHOICES
                }
            val options = values.map { PickerOption(value = it, label = limitText(it)) }
            SettingPickerRow(
                title = stringResource(Res.string.storage_limit_title),
                options = options,
                selected = stored ?: NO_LIMIT,
                onSelect = { viewModel.setPlayerCacheLimit(it) },
                value = if (stored != null) limitText(stored) else "",
                searchTerms = stringResource(Res.string.limit_player_cache),
            )
        }
    }
}

/** One bar split in proportion to [parts]. A part of zero bytes takes no room. */
@Composable
private fun StorageBar(
    parts: List<Pair<Long, Color>>,
    emptyColor: Color,
    modifier: Modifier = Modifier,
) {
    val shown = parts.filter { it.first > 0L }
    Row(
        modifier = modifier.fillMaxWidth().height(8.dp).clip(SonoraShapes.Capsule),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        if (shown.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxHeight().background(emptyColor))
        }
        shown.forEach { (bytes, color) ->
            Box(Modifier.weight(bytes.toFloat()).fillMaxHeight().background(color))
        }
    }
}

/**
 * One kind of stored data: a dot in its shade of the bar, the name, the size, and a Clear button
 * when [onClear] is given. [onOpen] makes the row itself a link, with an arrow at the end.
 */
@Composable
private fun StorageRow(
    title: String,
    sizeText: String,
    dotColor: Color,
    searchTerms: String,
    clearLabel: String,
    clearDescription: String,
    onClear: (() -> Unit)?,
    onOpen: (() -> Unit)? = null,
) {
    val clearButton: (@Composable () -> Unit)? =
        if (onClear != null) {
            {
                QuietButton(
                    text = clearLabel,
                    onClick = onClear,
                    modifier = Modifier.semantics { onClick(label = clearDescription, action = null) },
                    size = SonoraButtonSize.Card,
                )
            }
        } else {
            null
        }
    SettingRow(
        title = title,
        description = sizeText,
        searchTerms = searchTerms,
        onClick = onOpen,
        showArrow = onOpen != null,
        leading = { Box(Modifier.size(8.dp).clip(CircleShape).background(dotColor)) },
        trailing = clearButton,
    )
}
