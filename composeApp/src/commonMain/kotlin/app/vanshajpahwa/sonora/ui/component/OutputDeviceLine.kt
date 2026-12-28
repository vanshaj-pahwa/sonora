package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.expect.OutputKind
import app.vanshajpahwa.sonora.expect.rememberOutputDevice
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.big_controls
import app.vanshajpahwa.sonora.resources.playing_on_device
import app.vanshajpahwa.sonora.resources.this_phone
import app.vanshajpahwa.sonora.ui.icon.HandTap
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.theme.SonoraColors
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import org.jetbrains.compose.resources.stringResource

private val TOUCH_HEIGHT = 48.dp

/** Between the icon or text and the thin line. */
private val LINE_GAP = 13.dp

/** Widens an icon on its own to a 48dp target. */
private val LONE_ICON_EDGE = 18.dp

/**
 * Where the sound is going and the way into Big controls, as one group in the middle of the screen.
 * The two touch areas meet at the thin line. A group too wide for the screen first shows Big
 * controls as its icon, then shortens the device name.
 *
 * @param onBigControls opens Big controls. Null leaves it and the thin line out.
 */
@Composable
fun OutputDeviceLine(
    modifier: Modifier = Modifier,
    onBigControls: (() -> Unit)? = null,
) {
    val device = rememberOutputDevice()
    var showSheet by remember { mutableStateOf(false) }
    if (showSheet) OutputSheet(onDismiss = { showSheet = false })
    val name = device.title()
    val spokenName = if (device.kind == OutputKind.Phone) stringResource(Res.string.this_phone) else name
    val bigControls = stringResource(Res.string.big_controls)
    val scheme = MaterialTheme.colorScheme
    val content = if (scheme.surface.luminance() > 0.5f) scheme.onSurface else SonoraColors.OnArtwork

    Layout(
        modifier = modifier.fillMaxWidth(),
        content = {
            LinePart(
                icon = device.kind.icon(),
                text = name,
                label = stringResource(Res.string.playing_on_device, spokenName),
                color = content,
                end = LINE_GAP,
                onClick = { showSheet = true },
            )
            if (onBigControls != null) {
                Box(Modifier.size(width = 1.dp, height = 16.dp).background(content.copy(alpha = 0.3f)))
                LinePart(SonoraIcons.HandTap, bigControls, bigControls, content, LINE_GAP, onBigControls)
                LinePart(SonoraIcons.HandTap, null, bigControls, content, LONE_ICON_EDGE, onBigControls)
            }
        },
    ) { parts, constraints ->
        val room = constraints.maxWidth
        val free = Constraints(maxWidth = room)
        val line = parts.getOrNull(1)?.measure(free)
        val rest = room - (line?.width ?: 0)
        val tall = TOUCH_HEIGHT.roundToPx()
        val named = parts.getOrNull(2)?.takeIf { parts[0].maxIntrinsicWidth(tall) + it.maxIntrinsicWidth(tall) <= rest }
        val big = (named ?: parts.getOrNull(3))?.measure(free)
        val output = parts[0].measure(Constraints(maxWidth = (rest - (big?.width ?: 0)).coerceAtLeast(0)))

        // What is seen is centred, so an end widened only for touch does not count.
        val bigEdge = if (big == null || named != null) LINE_GAP else LONE_ICON_EDGE
        val width = output.width + (line?.width ?: 0) + (big?.width ?: 0)
        val seen = width - LINE_GAP.roundToPx() - bigEdge.roundToPx()
        val left = ((room - seen) / 2 - LINE_GAP.roundToPx()).coerceIn(0, (room - width).coerceAtLeast(0))
        val tallest = maxOf(output.height, big?.height ?: 0)
        layout(room, tallest) {
            output.place(left, (tallest - output.height) / 2)
            line?.place(left + output.width, (tallest - line.height) / 2)
            big?.place(left + output.width + (line?.width ?: 0), (tallest - big.height) / 2)
        }
    }
}

@Composable
private fun LinePart(
    icon: ImageVector,
    text: String?,
    label: String,
    color: Color,
    end: Dp,
    onClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .heightIn(min = TOUCH_HEIGHT)
                .clip(SonoraShapes.Tile)
                .clickable(role = Role.Button, onClick = onClick)
                .clearAndSetSemantics { contentDescription = label }
                .padding(start = LINE_GAP, end = end),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = color.copy(alpha = 0.9f), modifier = Modifier.size(17.dp))
        if (text != null) {
            Spacer(Modifier.width(6.dp))
            Text(
                text = text,
                style = typo().bodyMedium,
                color = color.copy(alpha = 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
    }
}

/**
 * Moves a 48dp button at the edge of the player's 16dp margin outwards, which puts the middle of its
 * icon under the middle of the heart beside the title.
 */
internal val PLAYER_EDGE_OFFSET = 8.dp
