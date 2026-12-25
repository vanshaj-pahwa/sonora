package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.expect.OutputKind
import app.vanshajpahwa.sonora.expect.rememberOutputDevice
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.playing_on_device
import app.vanshajpahwa.sonora.resources.this_phone
import app.vanshajpahwa.sonora.ui.theme.SonoraColors
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import org.jetbrains.compose.resources.stringResource

internal const val DEVICE_LINE_DP = 48

/** The line without its name. A tap still reaches 48dp, which Compose adds around a small target. */
internal const val DEVICE_ICON_LINE_DP = 28

/**
 * Where the sound is going, centred under the player controls. A tap opens the "Playing on" sheet.
 *
 * @param showName false on a screen too short for the whole line, which keeps the icon only.
 */
@Composable
fun OutputDeviceLine(
    modifier: Modifier = Modifier,
    showName: Boolean = true,
) {
    val device = rememberOutputDevice()
    var showSheet by remember { mutableStateOf(false) }
    if (showSheet) OutputSheet(onDismiss = { showSheet = false })
    val name = device.title()
    val spokenName = if (device.kind == OutputKind.Phone) stringResource(Res.string.this_phone) else name
    val label = stringResource(Res.string.playing_on_device, spokenName)
    val scheme = MaterialTheme.colorScheme
    val color = (if (scheme.surface.luminance() > 0.5f) scheme.onSurface else SonoraColors.OnArtwork).copy(alpha = 0.9f)
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .heightIn(min = (if (showName) DEVICE_LINE_DP else DEVICE_ICON_LINE_DP).dp)
                .clip(SonoraShapes.Capsule)
                .clickable(role = Role.Button) { showSheet = true }
                .clearAndSetSemantics { contentDescription = label }
                .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = device.kind.icon(),
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(17.dp),
        )
        if (showName) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = name,
                style = typo().bodyMedium,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
        }
    }
}
