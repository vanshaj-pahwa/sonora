package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.sonora.ui.theme.LocalAccentFill
import app.vanshajpahwa.sonora.ui.theme.LocalForceDarkText
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.collectLatest

data class AppSnackbarMessage(
    val message: String,
    val actionLabel: String? = null,
    val onAction: (() -> Unit)? = null,
)

/**
 * One snackbar for the whole app, so a view model can offer an action such as Undo without
 * owning UI. The full player is its own window, so it renders the same state again; whichever
 * host is on top is the one the user sees.
 */
object AppSnackbar {
    val hostState = SnackbarHostState()
    private val messages = MutableSharedFlow<AppSnackbarMessage>(extraBufferCapacity = 8)

    fun show(message: AppSnackbarMessage) {
        messages.tryEmit(message)
    }

    /** Runs for the life of the app. A newer message replaces the one on screen. */
    suspend fun collect() {
        messages.collectLatest { message ->
            hostState.currentSnackbarData?.dismiss()
            val result =
                hostState.showSnackbar(
                    message = message.message,
                    actionLabel = message.actionLabel,
                    duration = SnackbarDuration.Short,
                )
            if (result == SnackbarResult.ActionPerformed) message.onAction?.invoke()
        }
    }
}

/**
 * Shows the message of [AppSnackbar] on a card: tinted glass on the glass theme, otherwise a solid
 * card of the current theme with a shadow that lifts it off the page.
 */
@Composable
fun AppSnackbarHost(modifier: Modifier = Modifier) {
    SnackbarHost(hostState = AppSnackbar.hostState, modifier = modifier) { data ->
        val colors = rememberSurfaceDarkColors()
        val forcedDark = LocalForceDarkText.current
        val glass = rememberGlassTheme()
        val shape = SonoraShapes.Container
        Row(
            modifier =
                Modifier
                    .padding(12.dp)
                    .fillMaxWidth()
                    // A shadow shows through the glass as a grey smear, so only the solid card has one.
                    .then(if (glass) Modifier else Modifier.shadow(6.dp, shape))
                    .glassSheetBackground(
                        shape = shape,
                        solidColor = if (forcedDark) colors.container else MaterialTheme.colorScheme.surfaceContainerHighest,
                        glass = glass,
                    ).defaultMinSize(minHeight = 48.dp)
                    .padding(start = 16.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = data.visuals.message,
                style = typo().bodyMedium,
                color = colors.content,
                modifier = Modifier.weight(1f).padding(top = 12.dp, bottom = 12.dp, end = 12.dp),
            )
            data.visuals.actionLabel?.let { label ->
                TextLink(
                    text = label,
                    onClick = { data.performAction() },
                    color = if (forcedDark) LocalAccentFill.current.fill else MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
