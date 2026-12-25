package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.domain.data.model.browse.album.Track
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import app.vanshajpahwa.sonora.ui.theme.SonoraColors

/** The shape says what a row is: a circle is an artist, a square a song or album, a wide frame a video. */
enum class ThumbnailShape {
    Circle,
    Square,
    Video,
}

/**
 * The shape a track's own artwork asks for. A video's artwork is wider than it is tall, or is one
 * of YouTube's 16:9 frame files; a song's is square.
 */
fun Track.thumbnailShape(): ThumbnailShape {
    val art = thumbnails?.lastOrNull()
    val isVideoArt =
        art != null &&
            (
                art.width > art.height ||
                    art.url.contains("hq720") ||
                    art.url.contains("maxresdefault")
            )
    return if (isVideoArt) ThumbnailShape.Video else ThumbnailShape.Square
}

/** Every shape sits in a slot this wide, so titles in a mixed list start at the same x. */
val ThumbnailSlotWidth = 56.dp

private val ThumbnailArtSize = 40.dp

/**
 * Row artwork in a fixed slot. Circles and squares are centred in it; a video fills its width at
 * 16:9. [isPlaying] lays the now playing bars over the art.
 */
@Composable
fun ThumbnailSlot(
    url: String?,
    shape: ThumbnailShape,
    modifier: Modifier = Modifier,
    isPlaying: Boolean = false,
) {
    Box(
        modifier = modifier.width(ThumbnailSlotWidth).height(ThumbnailArtSize),
        contentAlignment = Alignment.Center,
    ) {
        val artModifier =
            when (shape) {
                ThumbnailShape.Circle -> Modifier.size(ThumbnailArtSize).clip(CircleShape)
                ThumbnailShape.Square -> Modifier.size(ThumbnailArtSize).clip(SonoraShapes.Media)
                ThumbnailShape.Video -> Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(SonoraShapes.Media)
            }
        val holder = rememberHolderPainter(isVideo = shape == ThumbnailShape.Video)
        AsyncImage(
            model =
                ImageRequest
                    .Builder(LocalPlatformContext.current)
                    .data(url)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .diskCacheKey(url)
                    .crossfade(true)
                    .build(),
            placeholder = holder,
            error = holder,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = artModifier,
        )
        if (isPlaying) NowPlayingArtOverlay(artModifier)
    }
}

/** The now playing bars over a dimmed copy of the art's own shape; [modifier] carries the size and clip. */
@Composable
internal fun NowPlayingArtOverlay(modifier: Modifier) {
    Box(
        modifier = modifier.background(SonoraColors.Shade.copy(alpha = 0.5f)),
        contentAlignment = Alignment.Center,
    ) {
        NowPlayingIndicator(modifier = Modifier.size(24.dp))
    }
}

/** A glyph in a circle, standing where artwork would be on a row that has none, such as a typed query. */
@Composable
fun ThumbnailSlotGlyph(
    imageVector: ImageVector,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.width(ThumbnailSlotWidth).height(ThumbnailArtSize),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier =
                Modifier
                    .size(ThumbnailArtSize)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = imageVector,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
