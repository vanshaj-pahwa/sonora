package app.vanshajpahwa.sonora.ui.screen.spotify

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.domain.spotify.FoundSong
import app.vanshajpahwa.domain.spotify.ImportStatus
import app.vanshajpahwa.domain.spotify.ImportStatus.Phase
import app.vanshajpahwa.sonora.ui.component.mainButtonColors
import app.vanshajpahwa.sonora.ui.component.rememberHolderPainter
import app.vanshajpahwa.sonora.ui.icon.Check
import app.vanshajpahwa.sonora.ui.icon.PauseFilled
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.screen.other.largerArtwork
import app.vanshajpahwa.sonora.ui.theme.LocalReduceMotion
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import coil3.SingletonImageLoader
import coil3.compose.AsyncImage
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.absoluteValue

private const val PILE_SIZE = 5
private const val NEXT_COVER_MS = 260L
private const val COVER_WAIT_MS = 1500L
private val CoverSize = 152.dp

/** The covers on the pile. Kept outside [FoundCovers], so a page that is laid out anew goes on where it was. */
@Stable
internal class CoverPile {
    val songs = mutableStateListOf<FoundSong>()

    /** The covers that have landed, which do not drop a second time. */
    val landed = mutableSetOf<String>()
}

/**
 * The covers of the songs found so far. Each one drops onto a pile as it is found, and the pile
 * opens like a hand of cards once the import is done.
 */
@Composable
internal fun FoundCovers(
    status: ImportStatus,
    covers: CoverPile,
    glass: Boolean,
    modifier: Modifier = Modifier,
) {
    val reduceMotion = LocalReduceMotion.current
    val context = LocalPlatformContext.current
    val pile = covers.songs
    // Songs are found in pairs, so they are put down one after the other.
    LaunchedEffect(status.latest) {
        for (song in status.latest) {
            if (song.cover == null || pile.any { it.key == song.key }) continue
            // A cover lands with its picture on it, unless the picture takes too long.
            withTimeoutOrNull(COVER_WAIT_MS) {
                SingletonImageLoader.get(context).execute(ImageRequest.Builder(context).data(largerArtwork(song.cover)).build())
            }
            pile += song
            if (pile.size > PILE_SIZE) pile.removeAt(0)
            if (!reduceMotion) delay(NEXT_COVER_MS)
        }
    }
    val finished = status.phase == Phase.Finished
    val open by animateFloatAsState(
        targetValue = if (finished && pile.size > 1) 1f else 0f,
        animationSpec = if (reduceMotion) snap() else spring(Spring.DampingRatioLowBouncy, Spring.StiffnessLow),
    )

    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.fillMaxWidth().height(208.dp), contentAlignment = Alignment.Center) {
            if (pile.isEmpty()) {
                CoverTile(null, CoverSize, glass)
            }
            pile.forEachIndexed { index, song ->
                key(song.key) {
                    PiledCover(
                        song = song,
                        landedBefore = covers.landed,
                        depth = pile.lastIndex - index,
                        place = index - pile.lastIndex / 2f,
                        open = { open },
                    )
                }
            }
            Badge(status.phase, Modifier.align(Alignment.Center).offset(y = 84.dp))
        }
        if (status.phase == Phase.Running) {
            Spacer(Modifier.height(12.dp))
            JustFound(pile.lastOrNull())
        }
    }
}

/** [depth] counts the covers on top of this one, [place] is where it stands once the pile is open. */
@Composable
private fun PiledCover(
    song: FoundSong,
    landedBefore: MutableSet<String>,
    depth: Int,
    place: Float,
    open: () -> Float,
) {
    val reduceMotion = LocalReduceMotion.current
    val landed = remember { Animatable(if (reduceMotion || song.key in landedBefore) 1f else 0f) }
    LaunchedEffect(Unit) {
        landedBefore += song.key
        landed.animateTo(1f, spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMediumLow))
    }
    val sunk by animateFloatAsState(
        targetValue = depth.toFloat(),
        animationSpec = if (reduceMotion) snap() else spring(stiffness = Spring.StiffnessMediumLow),
    )
    // A little askew, and always the same way for the same song.
    val tilt = remember(song.key) { (song.key.hashCode() % 9).absoluteValue - 4f }
    AsyncImage(
        model = largerArtwork(song.cover),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        placeholder = rememberHolderPainter(),
        error = rememberHolderPainter(),
        modifier =
            Modifier
                .size(CoverSize)
                .graphicsLayer {
                    val fall = 1f - landed.value
                    val spread = open()
                    val pile = 1f - spread
                    alpha = (landed.value * 2f).coerceIn(0f, 1f)
                    translationX = place * 44.dp.toPx() * spread
                    translationY =
                        -fall * 96.dp.toPx() - sunk * 9.dp.toPx() * pile + place * place * 5.dp.toPx() * spread
                    rotationZ = tilt * pile + place * 7f * spread + fall * 10f
                    val size = (1f + fall * 0.22f) * (1f - sunk * 0.05f * pile) * (1f - 0.18f * spread)
                    scaleX = size
                    scaleY = size
                    shadowElevation = 10.dp.toPx() * landed.value.coerceIn(0f, 1f)
                    shape = SonoraShapes.Media
                    clip = true
                },
    )
}

/** The tick or the pause sign that lands on the pile when the import ends or stops. */
@Composable
private fun Badge(
    phase: Phase,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val (fill, tick) = mainButtonColors()
    val finished = phase == Phase.Finished
    AnimatedVisibility(
        visible = phase != Phase.Running,
        enter = scaleIn(spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow)) + fadeIn(),
        exit = scaleOut() + fadeOut(),
        modifier = modifier,
    ) {
        Box(
            Modifier.size(48.dp).clip(CircleShape).background(if (finished) fill else scheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (finished) SonoraIcons.Check else SonoraIcons.PauseFilled,
                contentDescription = null,
                tint = if (finished) tick else scheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

/** The name of the cover that landed last. Keeps its height while there is none yet. */
@Composable
private fun JustFound(song: FoundSong?) {
    Box(Modifier.fillMaxWidth().heightIn(min = 44.dp), contentAlignment = Alignment.Center) {
        AnimatedContent(
            targetState = song,
            transitionSpec = {
                (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 2 }) togetherWith
                    (fadeOut(tween(140)) + slideOutVertically(tween(140)) { -it / 2 }) using
                    // Clipped, the size change cuts the lower line while it grows.
                    SizeTransform(clip = false)
            },
            contentKey = { it?.key },
        ) { shown ->
            if (shown == null) return@AnimatedContent
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = shown.title,
                    style = typo().titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = shown.artist,
                    style = typo().bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
