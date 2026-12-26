package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.cancel
import app.vanshajpahwa.sonora.resources.loading
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import org.jetbrains.compose.resources.stringResource

/**
 * A yes or no question on a small centred card. Anything that is picked, typed or managed belongs
 * on a [SonoraSheet] instead.
 *
 * @param text one sentence that says what will happen.
 * @param confirmText what the button does, such as "Delete playlist". Never "OK" or "Yes".
 * @param danger whether [onConfirm] deletes something, which makes the words of its button red.
 */
@Composable
fun ConfirmDialog(
    title: String,
    text: String?,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    danger: Boolean = false,
    dismissText: String = stringResource(Res.string.cancel),
    // For a second button that does something. Closing the dialog another way is still [onDismiss].
    onDismissButton: () -> Unit = onDismiss,
) {
    DialogCard(onDismiss = onDismiss) {
        DialogTitle(title)
        if (!text.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(text = text, style = typo().bodyMedium, color = rememberSurfaceDarkColors().subtitle)
        }
        Spacer(Modifier.height(20.dp))
        ButtonPair(
            quietText = dismissText,
            onQuiet = onDismissButton,
            mainText = confirmText,
            onMain = onConfirm,
            danger = danger,
        )
    }
}

/**
 * Something the app is busy with and that cannot be left half done, on the same card as
 * [ConfirmDialog]. It cannot be closed while [onDismiss] is null.
 *
 * @param progress how far along it is, 0 to 1, or null when that is not known.
 * @param showProgress false once the work has ended and the card only tells the outcome.
 */
@Composable
fun ProgressDialog(
    title: String,
    text: String?,
    progress: (() -> Float)? = null,
    showProgress: Boolean = true,
    closeText: String? = null,
    onDismiss: (() -> Unit)? = null,
) {
    DialogCard(onDismiss = onDismiss) {
        DialogTitle(title)
        if (!text.isNullOrBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(text = text, style = typo().bodyMedium, color = rememberSurfaceDarkColors().subtitle)
        }
        if (showProgress) {
            Spacer(Modifier.height(16.dp))
            SonoraProgressBar(progress = progress, modifier = Modifier.fillMaxWidth())
        }
        if (closeText != null && onDismiss != null) {
            Spacer(Modifier.height(20.dp))
            QuietButton(text = closeText, onClick = onDismiss, modifier = Modifier.fillMaxWidth())
        }
    }
}

/** The app is waiting for something short. Drawn over the page while [loading]. */
@Composable
fun LoadingDialog(
    loading: Boolean,
    message: String,
) {
    if (!loading) return
    DialogCard(onDismiss = null) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SonoraSpinner()
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                DialogTitle(stringResource(Res.string.loading))
                Text(text = message, style = typo().bodyMedium, color = rememberSurfaceDarkColors().subtitle)
            }
        }
    }
}

@Composable
private fun DialogTitle(text: String) {
    Text(
        text = text,
        style = typo().titleMedium,
        color = rememberSurfaceDarkColors().content,
        modifier = Modifier.semantics { heading() },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogCard(
    onDismiss: (() -> Unit)?,
    content: @Composable ColumnScope.() -> Unit,
) {
    BasicAlertDialog(
        onDismissRequest = { onDismiss?.invoke() },
        properties = DialogProperties(dismissOnBackPress = onDismiss != null, dismissOnClickOutside = onDismiss != null),
    ) {
        GlassSheetCard(modifier = Modifier.fillMaxWidth().widthIn(max = 360.dp), shape = SonoraShapes.Dialog) {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp), content = content)
        }
    }
}

/** Side by side while both labels fit on one line, otherwise under each other with the main one first. */
@Composable
private fun ButtonPair(
    quietText: String,
    onQuiet: () -> Unit,
    mainText: String,
    onMain: () -> Unit,
    danger: Boolean,
) {
    val main: @Composable (Modifier) -> Unit = { modifier ->
        if (danger) {
            QuietButton(text = mainText, onClick = onMain, modifier = modifier, contentColor = dangerColor())
        } else {
            MainButton(text = mainText, onClick = onMain, modifier = modifier)
        }
    }
    FitOrStack(
        side = {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(SonoraButtonGap)) {
                QuietButton(text = quietText, onClick = onQuiet, modifier = Modifier.weight(1f))
                main(Modifier.weight(1f))
            }
        },
        stacked = {
            Column(verticalArrangement = Arrangement.spacedBy(SonoraButtonGap)) {
                main(Modifier.fillMaxWidth())
                QuietButton(text = quietText, onClick = onQuiet, modifier = Modifier.fillMaxWidth())
            }
        },
        labels = listOf(quietText, mainText),
    )
}
