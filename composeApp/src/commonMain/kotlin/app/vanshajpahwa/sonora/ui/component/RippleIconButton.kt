package app.vanshajpahwa.sonora.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.add
import app.vanshajpahwa.sonora.resources.close
import app.vanshajpahwa.sonora.resources.download
import app.vanshajpahwa.sonora.resources.favorite
import app.vanshajpahwa.sonora.resources.grid_view
import app.vanshajpahwa.sonora.resources.list_view
import app.vanshajpahwa.sonora.resources.more
import app.vanshajpahwa.sonora.resources.navigate_back
import app.vanshajpahwa.sonora.resources.pause
import app.vanshajpahwa.sonora.resources.play
import app.vanshajpahwa.sonora.resources.rotate_screen
import app.vanshajpahwa.sonora.resources.search
import app.vanshajpahwa.sonora.resources.settings
import app.vanshajpahwa.sonora.resources.share
import app.vanshajpahwa.sonora.resources.shuffle
import app.vanshajpahwa.sonora.resources.skip_next
import app.vanshajpahwa.sonora.resources.skip_previous
import app.vanshajpahwa.sonora.ui.icon.Pause
import app.vanshajpahwa.sonora.ui.icon.PlayArrow
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.theme.LocalReduceMotion
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import app.vanshajpahwa.sonora.ui.theme.SonoraColors

@Composable
fun RippleIconButton(
    imageVector: ImageVector,
    modifier: Modifier = Modifier,
    fillMaxSize: Boolean = false,
    tint: Color = SonoraColors.OnArtwork,
    contentDescription: String? = iconLabel(imageVector),
    iconSize: Dp = 24.dp,
    onClick: () -> Unit,
) {
    PlainIconButton(
        onClick = onClick,
        modifier = modifier,
    ) {
        Icon(
            imageVector,
            contentDescription,
            tint = tint,
            modifier = if (fillMaxSize) Modifier.fillMaxSize().padding(4.dp) else Modifier.size(iconSize),
        )
    }
}

// Most call sites pass a stock icon whose meaning is fixed, so TalkBack gets a label without each
// caller repeating it. Icons outside this map need an explicit contentDescription.
private val iconLabels: Map<String, StringResource> =
    mapOf(
        "ArrowBackIosNew" to Res.string.navigate_back,
        "MoreVert" to Res.string.more,
        "PlayArrow" to Res.string.play,
        "PlayCircle" to Res.string.play,
        "Pause" to Res.string.pause,
        "PauseCircle" to Res.string.pause,
        "SkipNext" to Res.string.skip_next,
        "SkipPrevious" to Res.string.skip_previous,
        "Shuffle" to Res.string.shuffle,
        "Search" to Res.string.search,
        "Settings" to Res.string.settings,
        "Share" to Res.string.share,
        "DownloadForOffline" to Res.string.download,
        "Close" to Res.string.close,
        "Add" to Res.string.add,
        "Favorite" to Res.string.favorite,
        "GridView" to Res.string.grid_view,
        "ViewList" to Res.string.list_view,
        "ScreenRotation" to Res.string.rotate_screen,
    )

@Composable
private fun iconLabel(imageVector: ImageVector): String? = iconLabels[imageVector.name]?.let { stringResource(it) }

@Composable
fun PlayPauseButton(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    tint: Color = SonoraColors.OnArtwork,
    iconSize: Dp = 24.dp,
    onClick: () -> Unit,
) {
    PlainIconButton(
        onClick = onClick,
        modifier = modifier,
    ) {
        PlayPauseIcon(
            isPlaying = isPlaying,
            modifier = Modifier.size(iconSize),
            tint = tint,
        )
    }
}

private const val PLAY_PAUSE_FADE_MILLIS = 140

/**
 * The play glyph or the pause glyph, with a short crossfade between them when [isPlaying] flips.
 *
 * Both glyphs stay composed and only their alpha moves, read in the layer, so the fade recomposes
 * nothing. [modifier] sizes the pair. The label for TalkBack is on the pair and follows the state.
 */
@Composable
fun PlayPauseIcon(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    playIcon: ImageVector = SonoraIcons.PlayArrow,
    pauseIcon: ImageVector = SonoraIcons.Pause,
    contentDescription: String? = stringResource(if (isPlaying) Res.string.pause else Res.string.play),
) {
    val labelled =
        if (contentDescription == null) {
            modifier
        } else {
            modifier.semantics {
                this.contentDescription = contentDescription
                role = Role.Image
            }
        }
    if (LocalReduceMotion.current) {
        Icon(
            imageVector = if (isPlaying) pauseIcon else playIcon,
            contentDescription = null,
            modifier = labelled,
            tint = tint,
        )
        return
    }
    val pauseAlpha =
        animateFloatAsState(
            targetValue = if (isPlaying) 1f else 0f,
            animationSpec = tween(PLAY_PAUSE_FADE_MILLIS),
            label = "PlayPause",
        )
    // Min constraints are passed down so a sized pair fills its box, and an unsized one keeps the
    // size an Icon takes on its own.
    Box(modifier = labelled, propagateMinConstraints = true) {
        Icon(
            imageVector = playIcon,
            contentDescription = null,
            modifier = Modifier.graphicsLayer { alpha = 1f - pauseAlpha.value },
            tint = tint,
        )
        Icon(
            imageVector = pauseIcon,
            contentDescription = null,
            modifier = Modifier.graphicsLayer { alpha = pauseAlpha.value },
            tint = tint,
        )
    }
}
