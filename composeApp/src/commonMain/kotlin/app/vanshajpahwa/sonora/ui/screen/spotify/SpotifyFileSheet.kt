package app.vanshajpahwa.sonora.ui.screen.spotify

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.expect.openUrl
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.spotify_file_choose
import app.vanshajpahwa.sonora.resources.spotify_file_open_page
import app.vanshajpahwa.sonora.resources.spotify_file_step_ask
import app.vanshajpahwa.sonora.resources.spotify_file_step_confirm
import app.vanshajpahwa.sonora.resources.spotify_file_step_download
import app.vanshajpahwa.sonora.resources.spotify_file_step_open
import app.vanshajpahwa.sonora.resources.spotify_file_step_page
import app.vanshajpahwa.sonora.resources.spotify_import_file
import app.vanshajpahwa.sonora.ui.component.SheetButton
import app.vanshajpahwa.sonora.ui.component.SheetPadding
import app.vanshajpahwa.sonora.ui.component.SonoraSheet
import app.vanshajpahwa.sonora.ui.component.rememberSurfaceDarkColors
import app.vanshajpahwa.sonora.ui.theme.typo
import org.jetbrains.compose.resources.stringResource

private const val PRIVACY_PAGE = "https://www.spotify.com/account/privacy/"

/** How to get the data file from Spotify, and the way to open it once it is here. */
@Composable
internal fun SpotifyFileSheet(
    onChoose: () -> Unit,
    onDismiss: () -> Unit,
) {
    val steps =
        listOf(
            Res.string.spotify_file_step_page,
            Res.string.spotify_file_step_ask,
            Res.string.spotify_file_step_confirm,
            Res.string.spotify_file_step_download,
            Res.string.spotify_file_step_open,
        )
    SonoraSheet(
        onDismiss = onDismiss,
        title = stringResource(Res.string.spotify_import_file),
        solid = true,
        box = true,
        mainButton = SheetButton(text = stringResource(Res.string.spotify_file_choose), onClick = onChoose),
        quietButton = SheetButton(text = stringResource(Res.string.spotify_file_open_page), closes = false, onClick = { openUrl(PRIVACY_PAGE) }),
    ) {
        steps.forEachIndexed { index, step -> Step(index + 1, stringResource(step)) }
    }
}

@Composable
private fun Step(
    number: Int,
    text: String,
) {
    val colors = rememberSurfaceDarkColors()
    Row(Modifier.fillMaxWidth().padding(horizontal = SheetPadding, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.sizeIn(minWidth = 32.dp, minHeight = 32.dp).background(colors.content.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text("$number", style = typo().titleSmall, color = colors.content)
        }
        Spacer(Modifier.width(16.dp))
        Text(text, style = typo().bodyMedium, color = colors.content, modifier = Modifier.weight(1f))
    }
}
