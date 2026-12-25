package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.background
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import app.vanshajpahwa.domain.data.entities.SongEntity
import app.vanshajpahwa.sonora.ui.icon.Album
import app.vanshajpahwa.sonora.ui.icon.Downloading
import app.vanshajpahwa.sonora.ui.icon.Favorite
import app.vanshajpahwa.sonora.ui.icon.PeopleAlt
import app.vanshajpahwa.sonora.ui.icon.Podcasts
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.icon.TrendingUp
import app.vanshajpahwa.sonora.ui.theme.typo
import org.jetbrains.compose.resources.stringResource
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.albums
import app.vanshajpahwa.sonora.resources.downloaded
import app.vanshajpahwa.sonora.resources.favorite
import app.vanshajpahwa.sonora.resources.followed
import app.vanshajpahwa.sonora.resources.most_played
import app.vanshajpahwa.sonora.resources.podcasts

// Shape and fill come from SonoraCard, shared with the Home mood and genre tiles.
private val CardShape = SonoraCardShape
private const val STACK_COVERS = 3

/**
 * The shortcut block at the top of Library.
 *
 * Downloaded and Most Played lead because Library is their only entry point in the app. Favorite is
 * deliberately not among them: it already has a permanent home in the Home header, so a second
 * oversized entrance here would spend space without adding a way in.
 *
 * With [translucent] the card fill is the page card veil, so a glow behind the page tints the
 * cards instead of stopping at their edges.
 */
@Composable
fun LibraryShortcuts(
    downloaded: List<SongEntity>,
    mostPlayed: List<SongEntity>,
    favoriteCount: Int,
    followedCount: Int,
    onDownloaded: () -> Unit,
    onMostPlayed: () -> Unit,
    onFavorite: () -> Unit,
    onFollowed: () -> Unit,
    onAlbums: () -> Unit,
    onPodcasts: () -> Unit,
    translucent: Boolean = false,
) {
    val fill = if (translucent) glassPageCardFill() else sonoraCardFill()
    // One accented entry and five neutral ones. The icons tell the categories apart, so colour is
    // left to mark a single card instead of competing across all six.
    val brand = MaterialTheme.colorScheme.primary
    val neutral = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LibraryPrimaryCard(
            label = stringResource(Res.string.downloaded),
            icon = SonoraIcons.Downloading,
            accent = brand,
            songs = downloaded,
            fill = fill,
            glass = translucent,
            showCount = true,
            onClick = onDownloaded,
        )
        LibraryPrimaryCard(
            label = stringResource(Res.string.most_played),
            icon = SonoraIcons.TrendingUp,
            accent = neutral,
            songs = mostPlayed,
            fill = fill,
            glass = translucent,
            showCount = false,
            onClick = onMostPlayed,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LibraryCompactCard(
                label = stringResource(Res.string.favorite),
                icon = SonoraIcons.Favorite,
                accent = neutral,
                trailing = favoriteCount.takeIf { it > 0 }?.toString(),
                modifier = Modifier.weight(1f),
                fill = fill,
                glass = translucent,
                onClick =onFavorite,
            )
            LibraryCompactCard(
                label = stringResource(Res.string.followed),
                icon = SonoraIcons.PeopleAlt,
                accent = neutral,
                trailing = followedCount.takeIf { it > 0 }?.toString(),
                modifier = Modifier.weight(1f),
                fill = fill,
                glass = translucent,
                onClick =onFollowed,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LibraryCompactCard(
                label = stringResource(Res.string.albums),
                icon = SonoraIcons.Album,
                accent = neutral,
                trailing = null,
                modifier = Modifier.weight(1f),
                fill = fill,
                glass = translucent,
                onClick =onAlbums,
            )
            LibraryCompactCard(
                label = stringResource(Res.string.podcasts),
                icon = SonoraIcons.Podcasts,
                accent = neutral,
                trailing = null,
                modifier = Modifier.weight(1f),
                fill = fill,
                glass = translucent,
                onClick =onPodcasts,
            )
        }
    }
}

/**
 * A leading shortcut, showing the covers of what is inside as a stack on the trailing edge.
 *
 * This started as artwork bled behind the label under a gradient scrim, which is the shape the
 * design called for and the shape it could not survive. At this card size the result reads as a
 * rendering fault rather than a decision: a hard vertical seam where the ramp gives out, and covers
 * desaturated into grey by the very scrim protecting the text.
 *
 * Discrete covers fix the cause instead of tuning the symptom. There is no scrim, so nothing can go
 * muddy and no text ever sits on artwork. The covers keep their real colour, the stack reads as
 * deliberate, and the card still answers "what is in here" before it is opened.
 */
@Composable
private fun LibraryPrimaryCard(
    label: String,
    icon: ImageVector,
    accent: Color,
    songs: List<SongEntity>,
    fill: Color,
    glass: Boolean,
    showCount: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val covers =
        remember(songs) {
            songs.mapNotNull { it.thumbnails?.takeIf { url -> url.isNotBlank() } }.take(STACK_COVERS)
        }
    val names = remember(songs) { songs.take(3).joinToString(", ") { it.title } }

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 68.dp)
                .clip(CardShape)
                .then(
                    if (glass) Modifier.glassPageCardBackground(interactionSource) else Modifier.background(fill),
                ).clickable(
                    interactionSource = interactionSource,
                    indication = pageCardIndication(glass),
                    onClick = onClick,
                )
                .padding(start = 14.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AccentIcon(icon = icon, accent = accent, size = 36.dp, glyph = 19.dp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            // The count sits beside the label as a badge, not in front of the track names.
            //
            // Run together as one string it read as "1. 52 Bars", where the separator floats and
            // the leading digit looks like it belongs to the title that follows it. They answer two
            // different questions, how many and what is inside, so they are two different objects.
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = label,
                    style = typo().bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    // Shrinks before the count does, so the badge is never pushed off the card.
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (showCount && songs.isNotEmpty()) {
                    Spacer(Modifier.width(7.dp))
                    CountBadge(count = songs.size, accent = accent)
                }
            }
            if (names.isNotBlank()) {
                Text(
                    text = names,
                    style = typo().bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (covers.isNotEmpty()) {
            Spacer(Modifier.width(10.dp))
            CoverStack(covers = covers, borderColor = fill)
        }
    }
}

/**
 * Covers drawn as an overlapping stack, most recent on top.
 *
 * The border is painted in the card's own fill rather than a translucent white, so each cover is
 * separated by a clean edge that belongs to the surface instead of a grey halo sitting on top of it.
 */
@Composable
private fun CoverStack(
    covers: List<String>,
    borderColor: Color,
) {
    val shape = SonoraShapes.Media
    Row(horizontalArrangement = Arrangement.spacedBy((-10).dp)) {
        // Reversed so the first cover, the one the destination actually leads with, draws last and
        // therefore sits on top of the stack.
        covers.reversed().forEach { url ->
            AsyncImage(
                model = url,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                placeholder = rememberHolderPainter(),
                error = rememberHolderPainter(),
                modifier =
                    Modifier
                        .size(40.dp)
                        .clip(shape)
                        .border(width = 2.dp, color = borderColor, shape = shape),
            )
        }
    }
}

/**
 * The count, as a quiet badge tinted with the category's own accent.
 *
 * Tinting rather than filling keeps it readable as a secondary detail: at full accent it would
 * outweigh the label it sits beside, which is the wrong way round for a number nobody navigates by.
 */
@Composable
private fun CountBadge(
    count: Int,
    accent: Color,
) {
    Box(
        modifier =
            Modifier
                .clip(SonoraShapes.Container)
                .background(accent.copy(alpha = 0.16f))
                .padding(horizontal = 6.dp, vertical = 1.dp),
    ) {
        Text(
            text = count.toString(),
            style = typo().bodySmall.copy(fontWeight = FontWeight.Medium),
            color = accent,
            maxLines = 1,
        )
    }
}

@Composable
private fun LibraryCompactCard(
    label: String,
    icon: ImageVector,
    accent: Color,
    trailing: String?,
    modifier: Modifier = Modifier,
    fill: Color,
    glass: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier =
            modifier
                .height(54.dp)
                .clip(CardShape)
                .then(
                    if (glass) Modifier.glassPageCardBackground(interactionSource) else Modifier.background(fill),
                ).clickable(
                    interactionSource = interactionSource,
                    indication = pageCardIndication(glass),
                    onClick = onClick,
                )
                .padding(start = 14.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AccentIcon(icon = icon, accent = accent, size = 28.dp, glyph = 15.dp)
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            style = typo().bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (trailing != null) {
            Spacer(Modifier.width(6.dp))
            Text(
                text = trailing,
                style = typo().bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AccentIcon(
    icon: ImageVector,
    accent: Color,
    size: Dp,
    glyph: Dp,
) {
    Box(
        modifier = Modifier.size(size).clip(CircleShape).background(accent.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(glyph),
        )
    }
}
