package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.domain.data.entities.DownloadState
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.download
import app.vanshajpahwa.sonora.resources.downloaded
import app.vanshajpahwa.sonora.resources.downloading
import app.vanshajpahwa.sonora.resources.pause
import app.vanshajpahwa.sonora.resources.play
import app.vanshajpahwa.sonora.ui.icon.Download
import app.vanshajpahwa.sonora.ui.icon.PauseFilled
import app.vanshajpahwa.sonora.ui.icon.PlayArrowFilled
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import org.jetbrains.compose.resources.stringResource
import app.vanshajpahwa.sonora.ui.theme.SonoraColors

/**
 * The dark floor under a white control that sits on artwork or on a tinted bar, so it stays
 * readable over a pale cover. Pages with liquid glass on draw the glass in its place.
 */
fun Modifier.artworkControlScrim(shape: Shape = CircleShape): Modifier =
    clip(shape).background(SonoraColors.Shade.copy(alpha = 0.35f))

/**
 * The buttons of a detail page: Play as the Main button, then [actions] as Quiet ones, in a row
 * that starts at the page margin, or sits in the middle under a centred title. Play has a floor
 * under its width, so it does not change size between Play and Pause.
 *
 * @param centered true on a page whose title is centred above the row.
 * @param playModifier goes on the Play button itself, for a page that follows its position.
 * @param contentPadding the page margin, for a page whose content is already inset.
 * @param actions the Quiet buttons after Play, in the order they are read. Use [QuietIconButton],
 * [QuietButton] and [DetailDownloadButton].
 */
@Composable
fun DetailActionRow(
    isPlaying: Boolean,
    onPlayPause: () -> Unit,
    modifier: Modifier = Modifier,
    playModifier: Modifier = Modifier,
    playEnabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    centered: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(contentPadding),
        horizontalArrangement =
            Arrangement.spacedBy(
                SonoraButtonGap,
                if (centered) Alignment.CenterHorizontally else Alignment.Start,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MainButton(
            text = stringResource(if (isPlaying) Res.string.pause else Res.string.play),
            onClick = onPlayPause,
            modifier = playModifier.widthIn(min = 120.dp),
            enabled = playEnabled,
        ) { tint ->
            PlayPauseIcon(
                isPlaying = isPlaying,
                modifier = Modifier.size(22.dp),
                tint = tint,
                playIcon = SonoraIcons.PlayArrowFilled,
                pauseIcon = SonoraIcons.PauseFilled,
                contentDescription = null,
            )
        }
        actions()
    }
}

/**
 * The download button of a [DetailActionRow]. It downloads while there is something left to
 * download; while a download runs, or once it is complete, it shows that and a tap only says so
 * through [onMessage].
 *
 * @param downloadState one of the [DownloadState] values.
 * @param backdrop as for [QuietIconButton].
 */
@Composable
fun DetailDownloadButton(
    downloadState: Int,
    onDownload: () -> Unit,
    onMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    backdrop: PlatformBackdrop? = null,
) {
    val label =
        stringResource(
            when (downloadState) {
                DownloadState.STATE_DOWNLOADED -> Res.string.downloaded
                DownloadState.STATE_DOWNLOADING -> Res.string.downloading
                else -> Res.string.download
            },
        )
    QuietIconButton(
        icon = SonoraIcons.Download,
        contentDescription = label,
        onClick = {
            val busy = downloadState == DownloadState.STATE_DOWNLOADED || downloadState == DownloadState.STATE_DOWNLOADING
            if (busy) onMessage(label) else onDownload()
        },
        modifier = modifier,
        enabled = enabled,
        backdrop = backdrop,
    ) { tint ->
        when (downloadState) {
            DownloadState.STATE_DOWNLOADING -> {
                SonoraSpinner(size = 22.dp, strokeWidth = 2.dp)
            }

            else -> {
                Icon(
                    imageVector = SonoraIcons.Download,
                    contentDescription = null,
                    tint = if (downloadState == DownloadState.STATE_DOWNLOADED) MaterialTheme.colorScheme.primary else tint,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}
