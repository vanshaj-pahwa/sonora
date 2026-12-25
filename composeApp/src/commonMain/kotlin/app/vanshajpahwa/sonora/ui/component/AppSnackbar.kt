package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import app.vanshajpahwa.sonora.ui.component.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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

@Composable
fun AppSnackbarHost(modifier: Modifier = Modifier) {
    SnackbarHost(hostState = AppSnackbar.hostState, modifier = modifier) { data ->
        val colors = MaterialTheme.colorScheme
        // The app's bodyMedium carries its own grey, which beats the snackbar's content colour
        // and leaves the message unreadable on the inverse surface, so the text sets it directly.
        Snackbar(
            modifier = Modifier.padding(12.dp),
            containerColor = colors.inverseSurface,
            action =
                data.visuals.actionLabel?.let { label ->
                    {
                        TextButton(onClick = { data.performAction() }) {
                            Text(label, color = colors.inversePrimary)
                        }
                    }
                },
        ) {
            Text(data.visuals.message, color = colors.inverseOnSurface)
        }
    }
}
