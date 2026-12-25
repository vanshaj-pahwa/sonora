package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.extension.shimmer
import app.vanshajpahwa.sonora.ui.theme.LocalAppColors
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes

// Placeholder shapes drawn while a page loads. Each one takes the size and padding of the real
// thing it stands in for, so the content replaces it without moving anything around it.

/** One placeholder shape in the app's shimmer fill. The caller's [modifier] gives it its size. */
@Composable
fun SkeletonBlock(
    modifier: Modifier = Modifier,
    shape: Shape = SonoraShapes.Media,
) {
    Box(
        modifier
            .clip(shape)
            .background(LocalAppColors.current.shimmerBackground)
            .shimmer(),
    )
}

/**
 * A list row: artwork in the fixed thumbnail slot, then a title bar over a shorter one. The same
 * 60dp as a song, album or artist row; [circle] rounds the artwork for an artist.
 */
@Composable
fun SkeletonRow(
    modifier: Modifier = Modifier,
    circle: Boolean = false,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 6.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.width(ThumbnailSlotWidth).height(48.dp),
            contentAlignment = Alignment.Center,
        ) {
            SkeletonBlock(Modifier.size(40.dp), if (circle) CircleShape else SonoraShapes.Media)
        }
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp, end = 10.dp)) {
            SkeletonBlock(Modifier.fillMaxWidth(0.6f).height(14.dp))
            Spacer(Modifier.height(8.dp))
            SkeletonBlock(Modifier.fillMaxWidth(0.4f).height(12.dp))
        }
    }
}

/** A card: square artwork as wide as [modifier] makes the card, then two bars under it. */
@Composable
fun SkeletonCard(modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        SkeletonBlock(Modifier.fillMaxWidth().aspectRatio(1f), SonoraShapes.Container)
        Spacer(Modifier.height(8.dp))
        SkeletonBlock(Modifier.fillMaxWidth(0.8f).height(12.dp))
        Spacer(Modifier.height(6.dp))
        SkeletonBlock(Modifier.fillMaxWidth(0.55f).height(10.dp))
    }
}

/** A wide tile or card with no detail inside it. The caller's [modifier] gives it its size. */
@Composable
fun SkeletonWideTile(modifier: Modifier = Modifier) {
    SkeletonBlock(modifier, SonoraShapes.Container)
}

/** An artist: a round portrait of [size] with the name bar centred under it. */
@Composable
fun SkeletonArtist(
    size: Dp,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        SkeletonBlock(Modifier.size(size), CircleShape)
        Spacer(Modifier.height(7.dp))
        SkeletonBlock(Modifier.width(size * 0.75f).height(10.dp))
    }
}

/**
 * The top of an artist, album or playlist page: the artwork with the title and details bars over
 * its lower edge, then the action row of a pill between two round buttons.
 *
 * [artModifier] sizes the artwork as the page does. [actionsOverlap] is how far the action row
 * rides up over the artwork, which the artist page does and the other two do not.
 */
@Composable
fun SkeletonDetailHeader(
    artModifier: Modifier,
    modifier: Modifier = Modifier,
    actionsOverlap: Dp = 0.dp,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(-actionsOverlap),
    ) {
        Box(modifier = artModifier) {
            SkeletonBlock(Modifier.fillMaxSize(), RectangleShape)
            Column(
                modifier =
                    Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = -actionsOverlap)
                        .padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SkeletonBlock(Modifier.width(200.dp).height(24.dp))
                Spacer(Modifier.height(8.dp))
                SkeletonBlock(Modifier.width(130.dp).height(14.dp))
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SkeletonBlock(Modifier.size(48.dp), CircleShape)
            SkeletonBlock(Modifier.width(110.dp).height(48.dp), CircleShape)
            SkeletonBlock(Modifier.size(48.dp), CircleShape)
        }
    }
}

/**
 * A whole artist, album or playlist page while it loads: the header, then [rows] list rows. It
 * does not scroll, and rows past the bottom of the screen are simply cut off.
 */
@Composable
fun SkeletonDetailPage(
    artModifier: Modifier,
    modifier: Modifier = Modifier,
    actionsOverlap: Dp = 0.dp,
    rows: Int = 6,
) {
    Column(modifier = modifier.fillMaxSize()) {
        SkeletonDetailHeader(artModifier = artModifier, actionsOverlap = actionsOverlap)
        Spacer(Modifier.height(12.dp))
        repeat(rows) { SkeletonRow() }
    }
}

/**
 * One shelf of the Home feed: its heading, then a row of cards that runs off the end of the
 * screen the way the real carousel does.
 */
@Composable
fun SkeletonShelf(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        SkeletonBlock(Modifier.padding(horizontal = HomeGutter).width(150.dp).height(20.dp))
        Spacer(Modifier.height(12.dp))
        // The carousel pads each card by 8dp, so the first one starts 8dp in from the edge too.
        // Unbounded, so the cards keep their width and the last one is cut by the screen edge.
        Row(
            modifier =
                Modifier
                    .padding(start = 8.dp)
                    .wrapContentWidth(align = Alignment.Start, unbounded = true),
        ) {
            repeat(4) {
                SkeletonCard(
                    Modifier
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .width(160.dp)
                        .heightIn(min = 212.dp),
                )
            }
        }
    }
}
