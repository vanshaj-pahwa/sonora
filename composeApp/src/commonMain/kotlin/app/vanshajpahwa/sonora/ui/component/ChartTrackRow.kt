package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.domain.utils.connectArtists
import app.vanshajpahwa.domain.utils.toListName
import app.vanshajpahwa.sonora.ui.icon.MoreVert
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.theme.typo

/**
 * One numbered track of a chart: rank, art, title, artists and the item menu.
 *
 * Chart playlists are mostly music videos, whose art is 16:9, so the art shape follows the
 * thumbnail's own proportions instead of assuming a square.
 */
@Composable
fun ChartTrackRow(
    rank: Int,
    track: Track,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val thumbnail = track.thumbnails?.lastOrNull()
    val wide = thumbnail != null && thumbnail.width > thumbnail.height
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .songClickable(onClick = onClick, onLongClick = onMore)
                .padding(start = HomeGutter, end = 4.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = rank.toString(),
            style = typo().bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            // A floor, so a two or three digit rank is not cut at a large system font size.
            modifier = Modifier.widthIn(min = 26.dp),
        )
        ThumbnailSlot(
            url = thumbnail?.url,
            shape = if (wide) ThumbnailShape.Video else ThumbnailShape.Square,
            isPlaying = isPlaying,
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                style = typo().titleSmall,
                color = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = track.artists.toListName().connectArtists(),
                style = typo().bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        RippleIconButton(
            imageVector = SonoraIcons.MoreVert,
            tint = MaterialTheme.colorScheme.onSurface,
            onClick = onMore,
        )
    }
}
