package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.common.LibraryPlaylistFilter
import app.vanshajpahwa.domain.data.entities.AlbumEntity
import app.vanshajpahwa.domain.data.entities.LocalPlaylistEntity
import app.vanshajpahwa.domain.data.entities.PlaylistEntity
import app.vanshajpahwa.domain.data.model.searchResult.playlists.PlaylistsResult
import app.vanshajpahwa.domain.data.type.PlaylistType
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.album
import app.vanshajpahwa.sonora.resources.downloaded
import app.vanshajpahwa.sonora.resources.library_playlist_menu
import app.vanshajpahwa.sonora.resources.library_playlist_type_and_count
import app.vanshajpahwa.sonora.resources.library_playlists_mine
import app.vanshajpahwa.sonora.resources.library_playlists_youtube
import app.vanshajpahwa.sonora.resources.n_song
import app.vanshajpahwa.sonora.resources.new_playlist
import app.vanshajpahwa.sonora.resources.saved
import app.vanshajpahwa.sonora.ui.icon.Add
import app.vanshajpahwa.sonora.ui.icon.CheckCircle
import app.vanshajpahwa.sonora.ui.icon.MoreVert
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.LibraryPlaylistRow
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource

private val CoverSize = 56.dp

/** The name of a playlist item, whichever of the playlist types it is. */
fun PlaylistType.libraryRowTitle(): String =
    when (this) {
        is LocalPlaylistEntity -> title
        is PlaylistEntity -> title
        is AlbumEntity -> title
        is PlaylistsResult -> title
        else -> ""
    }

private fun PlaylistType.libraryRowThumbnail(): String? =
    when (this) {
        is LocalPlaylistEntity -> thumbnail
        is PlaylistEntity -> thumbnails
        is AlbumEntity -> thumbnails
        is PlaylistsResult -> thumbnails.lastOrNull()?.url
        else -> null
    }

/** The first row of the Library playlists list: a plus tile and its label. */
@Composable
fun LibraryNewPlaylistRow(
    glass: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = interactionSource,
                    indication = pageCardIndication(glass),
                    role = Role.Button,
                    onClick = onClick,
                ).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(CoverSize)
                    .clip(SonoraShapes.Media)
                    .then(
                        if (glass) {
                            Modifier.glassPageCardBackground(interactionSource)
                        } else {
                            Modifier.background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        },
                    ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = SonoraIcons.Add,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(24.dp),
            )
        }
        Text(
            text = stringResource(Res.string.new_playlist),
            style = typo().titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = 12.dp),
        )
    }
}

/**
 * One playlist of the Library playlists list: cover, name, then its type and song count.
 *
 * [filter] is the chip being shown. It picks which of the row's items is drawn and what the row is
 * called. [collageCovers] are the song covers of a local playlist. With [onMenu] null the row has
 * no menu button. [styledTitle] replaces the plain name, to stress a part of it.
 */
@Composable
fun LibraryPlaylistListRow(
    row: LibraryPlaylistRow,
    filter: LibraryPlaylistFilter,
    collageCovers: List<String>,
    onClick: (PlaylistType) -> Unit,
    modifier: Modifier = Modifier,
    onMenu: ((PlaylistType) -> Unit)? = null,
    styledTitle: AnnotatedString? = null,
) {
    val shown = row.shownAs(filter)
    val item = row.sources[shown] ?: return
    val title = item.libraryRowTitle()
    val type =
        when {
            row.isAlbum -> stringResource(Res.string.album)
            shown == LibraryPlaylistFilter.MINE -> stringResource(Res.string.library_playlists_mine)
            shown == LibraryPlaylistFilter.YOUTUBE -> stringResource(Res.string.library_playlists_youtube)
            shown == LibraryPlaylistFilter.SAVED -> stringResource(Res.string.saved)
            else -> stringResource(Res.string.downloaded)
        }
    val count = row.songCount
    val subtitle =
        if (count != null) {
            stringResource(
                Res.string.library_playlist_type_and_count,
                type,
                pluralStringResource(Res.plurals.n_song, count, count),
            )
        } else {
            type
        }
    val namedDownloaded = !row.isAlbum && shown == LibraryPlaylistFilter.DOWNLOADED
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable { onClick(item) }
                .padding(start = 16.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        LibraryPlaylistCover(item, collageCovers, Modifier.size(CoverSize).clip(SonoraShapes.Media))
        Column(
            modifier =
                Modifier
                    .weight(1f)
                    .heightIn(min = CoverSize)
                    .padding(start = 12.dp, end = 8.dp),
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
        ) {
            Text(
                text = styledTitle ?: AnnotatedString(title),
                style = typo().titleSmall,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (row.downloaded) {
                    Icon(
                        imageVector = SonoraIcons.CheckCircle,
                        // Spoken only where the text beside it does not already say so.
                        contentDescription = if (namedDownloaded) null else stringResource(Res.string.downloaded),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    text = subtitle,
                    style = typo().bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (onMenu != null) {
            RippleIconButton(
                imageVector = SonoraIcons.MoreVert,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                contentDescription = stringResource(Res.string.library_playlist_menu, title),
                onClick = { onMenu(item) },
            )
        } else {
            Spacer(Modifier.width(16.dp))
        }
    }
}

@Composable
private fun LibraryPlaylistCover(
    item: PlaylistType,
    collageCovers: List<String>,
    modifier: Modifier,
) {
    val thumbnail = item.libraryRowThumbnail()?.takeIf { it.isNotBlank() }
    if (item is LocalPlaylistEntity) {
        // A cover picked from the device is a content uri; one copied from a song is a web url.
        // Only the picked one outranks the collage.
        val picked = thumbnail?.takeIf { !it.startsWith("http") }
        if (picked == null && collageCovers.size >= 4) {
            PlaylistCollageArtwork(customCover = null, covers = collageCovers, modifier = modifier)
            return
        }
        if (picked == null && collageCovers.isEmpty()) {
            PlaylistPlainCover(modifier = modifier)
            return
        }
    }
    val cover =
        if (item is LocalPlaylistEntity) {
            thumbnail?.takeIf { !it.startsWith("http") } ?: collageCovers.firstOrNull() ?: thumbnail
        } else {
            thumbnail
        }
    AsyncImage(
        model =
            ImageRequest
                .Builder(LocalPlatformContext.current)
                .data(cover)
                .diskCachePolicy(CachePolicy.ENABLED)
                .diskCacheKey(cover)
                .crossfade(true)
                .build(),
        placeholder = rememberHolderPainter(),
        error = rememberHolderPainter(),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier,
    )
}

/** A line inside the playlists list about one part that is not there, with the way to ask again. */
@Composable
fun LibraryPlaylistsNotice(
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = message,
            style = typo().bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = actionLabel,
            style = typo().labelLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier =
                Modifier
                    .clip(SonoraShapes.Capsule)
                    .clickable(role = Role.Button, onClick = onAction)
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 12.dp, vertical = 14.dp),
        )
    }
}
