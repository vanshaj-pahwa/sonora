package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun RippleIconButton(
    imageVector: ImageVector,
    modifier: Modifier = Modifier,
    fillMaxSize: Boolean = false,
    tint: Color = Color.White,
    contentDescription: String? = iconLabel(imageVector),
    iconSize: Dp = 24.dp,
    onClick: () -> Unit,
) {
    IconButton(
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
    tint: Color = Color.White,
    iconSize: Dp = 24.dp,
    onClick: () -> Unit,
) {
    RippleIconButton(
        if (!isPlaying) {
            SonoraIcons.PlayArrow
        } else {
            SonoraIcons.Pause
        },
        modifier = modifier,
        tint = tint,
        iconSize = iconSize,
        onClick = onClick,
    )
}
