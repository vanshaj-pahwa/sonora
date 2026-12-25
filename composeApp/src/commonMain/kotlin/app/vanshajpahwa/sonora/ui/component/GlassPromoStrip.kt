package app.vanshajpahwa.sonora.ui.component

import app.vanshajpahwa.sonora.expect.ui.PlatformBackdrop
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.glass_promo_dismiss
import app.vanshajpahwa.sonora.ui.icon.ArrowForwardIos
import app.vanshajpahwa.sonora.ui.icon.Close
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.icon.WaterDrop
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import org.jetbrains.compose.resources.stringResource
import app.vanshajpahwa.sonora.ui.theme.PromptColors

/**
 * A one line capsule that offers a change of look, liquid glass or back to classic. Tapping it
 * makes the change; the cross or a swipe in either direction dismisses it.
 */
@Composable
fun GlassPromoStrip(
    title: String,
    onTry: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    backdrop: PlatformBackdrop? = null,
) {
    val latestDismiss by rememberUpdatedState(onDismiss)
    val swipeState = rememberSwipeToDismissBoxState()
    LaunchedEffect(swipeState.currentValue) {
        if (swipeState.currentValue != SwipeToDismissBoxValue.Settled) latestDismiss()
    }
    // Picked by the page colour rather than the system setting, so it follows the app's own theme.
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val container = if (dark) PromptColors.DarkContainer else PromptColors.LightContainer
    val border = if (dark) PromptColors.DarkBorder else PromptColors.LightBorder
    val content = if (dark) PromptColors.DarkContent else PromptColors.DarkContainer
    val accent = if (dark) MaterialTheme.colorScheme.primary else PromptColors.LightAccent
    SwipeToDismissBox(
        state = swipeState,
        backgroundContent = {},
        modifier = modifier,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .then(
                        if (backdrop != null) {
                            // With glass on, the strip is glass like the rest of Home, tinted so it still reads as an offer.
                            Modifier.liquidGlass(backdrop, SonoraShapes.Capsule, interactive = false)
                        } else {
                            Modifier
                        },
                    ).clip(SonoraShapes.Capsule)
                    .background(if (backdrop != null) container.copy(alpha = 0.45f) else container)
                    .border(1.dp, if (backdrop != null) border.copy(alpha = 0.5f) else border, SonoraShapes.Capsule)
                    .clickable(onClick = onTry)
                    .padding(start = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(SonoraIcons.WaterDrop, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(12.dp))
            Text(
                text = title,
                style = typo().bodyMedium,
                color = content,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(SonoraIcons.ArrowForwardIos, contentDescription = null, tint = content, modifier = Modifier.size(14.dp))
            Box(
                modifier =
                    Modifier
                        .padding(start = 4.dp)
                        .size(40.dp)
                        .clip(SonoraShapes.Capsule)
                        .clickable(onClick = onDismiss),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    SonoraIcons.Close,
                    contentDescription = stringResource(Res.string.glass_promo_dismiss),
                    tint = content.copy(alpha = 0.8f),
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
