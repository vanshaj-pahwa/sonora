package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.ui.theme.typo
import androidx.compose.ui.unit.Dp
import app.vanshajpahwa.sonora.utils.VersionManager
import org.jetbrains.compose.resources.stringResource
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.app_name
import app.vanshajpahwa.sonora.resources.copyright
import app.vanshajpahwa.sonora.resources.version_format

@Composable
fun EndOfPage(
    withoutCredit: Boolean = false,
    // Most lists rely on this height to clear the mini player and bar. Screens that already pad
    // for them pass a smaller one.
    height: Dp = 280.dp,
) {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(height),
        contentAlignment = Alignment.TopCenter,
    ) {
        if (!withoutCredit) {
            // Reads the copyright string rather than assembling a notice from the device clock, so
            // the year and the name are stated in one place and do not change on their own.
            Text(
                stringResource(Res.string.app_name) + " " +
                    stringResource(
                        Res.string.version_format,
                        VersionManager.getVersionName(),
                    ) + "\n" + stringResource(Res.string.copyright),
                style = typo().bodySmall,
                textAlign = TextAlign.Center,
                modifier =
                    Modifier
                        .padding(
                            top = 20.dp,
                        ).alpha(0.8f),
            )
        }
    }
}