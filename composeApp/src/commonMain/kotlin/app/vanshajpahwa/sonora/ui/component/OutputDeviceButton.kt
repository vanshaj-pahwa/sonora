package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.change_output
import app.vanshajpahwa.sonora.resources.playing_on_device
import app.vanshajpahwa.sonora.resources.this_phone
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import org.jetbrains.compose.resources.stringResource
import app.vanshajpahwa.sonora.expect.OutputKind
import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import app.vanshajpahwa.sonora.expect.rememberOutputDevice

/**
 * Where the sound is going, next to the control for how you feel about it.
 *
 * Answers one question at a glance: is this playing where I meant it to. The failure worth catching
 * is specific and loud, music arriving from the phone speaker because a pair of earbuds dropped
 * without announcing it.
 *
 * The phone speaker is the icon alone. Any other output also carries its name, because Android
 * reports every Bluetooth route the same way and the icon cannot tell earbuds from a car.
 *
 * Always accented. It is the one control in the row reporting a fact rather than offering an action,
 * and the accent is what separates the two at a glance.
 *
 * [backdrop] draws the named capsule as glass in place of the accent fill. Pass it only while
 * liquid glass is on and supported, from a source this button is not inside of. The bare phone
 * speaker icon has no surface, so it is the same either way.
 */
@Composable
fun OutputDeviceButton(
    modifier: Modifier = Modifier,
    size: Int = 22,
    // Matches the footprint of whatever sits beside it. Equal gaps come from equal boxes, not from
    // equal spacers: a narrower box with the same spacer either side reads as a wider gap.
    box: Int = 30,
    backdrop: PlatformBackdrop? = null,
) {
    val device = rememberOutputDevice()
    var showSheet by remember { mutableStateOf(false) }
    if (showSheet) OutputSheet(onDismiss = { showSheet = false })
    val name =
        if (device.kind == OutputKind.Phone) {
            null
        } else {
            device.name.ifBlank { device.kind.label() }
        }
    val label = stringResource(Res.string.playing_on_device, name ?: stringResource(Res.string.this_phone))
    val accent = MaterialTheme.colorScheme.primary
    // interactive = false: the sheet this opens is the response to a tap, and the press animation
    // would scale the capsule into the heart beside it.
    val surface =
        when {
            name == null -> Modifier
            backdrop != null -> Modifier.liquidGlass(backdrop, SonoraShapes.Capsule, interactive = false)
            else -> Modifier.clip(SonoraShapes.Capsule).background(accent.copy(alpha = 0.14f))
        }
    Row(
        modifier =
            modifier
                .height(box.dp)
                .widthIn(min = box.dp)
                .then(surface)
                // Clipped after the surface as well, so the ripple stays inside the capsule.
                .clip(SonoraShapes.Capsule)
                .clickable(onClickLabel = stringResource(Res.string.change_output), role = Role.Button) { showSheet = true }
                .clearAndSetSemantics { contentDescription = label }
                .padding(horizontal = if (name != null) 10.dp else 0.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = device.kind.icon(),
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(size.dp),
        )
        if (name != null) {
            Spacer(Modifier.width(6.dp))
            // Capped so a long device name cannot take the row from the song title beside it.
            Text(
                text = name,
                style = typo().bodySmall,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 88.dp),
            )
        }
    }
}
