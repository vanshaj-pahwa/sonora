package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.settings
import app.vanshajpahwa.sonora.ui.icon.Settings
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import coil3.compose.AsyncImage
import org.jetbrains.compose.resources.stringResource

/**
 * The way into Settings from a top level tab: the account photo when signed in, a gear in the same
 * spot when there is no photo to show.
 */
@Composable
fun AccountSettingsButton(
    avatarUrl: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    if (avatarUrl.isNullOrBlank()) {
        RippleIconButton(
            imageVector = SonoraIcons.Settings,
            modifier = modifier,
            tint = MaterialTheme.colorScheme.onBackground,
            onClick = onClick,
        )
    } else {
        // The photo is 32dp; the box around it carries the 48dp touch target.
        Box(
            modifier =
                modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = avatarUrl,
                contentDescription = stringResource(Res.string.settings),
                contentScale = ContentScale.Crop,
                placeholder = rememberHolderPainter(),
                error = rememberHolderPainter(),
                modifier = Modifier.size(32.dp).clip(CircleShape),
            )
        }
    }
}
