package app.vanshajpahwa.sonora.ui.screen.player

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.vanshajpahwa.domain.data.model.metadata.Lyrics
import app.vanshajpahwa.domain.utils.editableText
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.lyrics_edit
import app.vanshajpahwa.sonora.resources.lyrics_edit_help
import app.vanshajpahwa.sonora.resources.lyrics_edit_hint
import app.vanshajpahwa.sonora.resources.lyrics_use_original
import app.vanshajpahwa.sonora.resources.save
import app.vanshajpahwa.sonora.ui.component.SheetButton
import app.vanshajpahwa.sonora.ui.component.SonoraSheet
import app.vanshajpahwa.sonora.ui.component.SonoraTextField
import org.jetbrains.compose.resources.stringResource

/**
 * The lyrics of one song as text to correct, or an empty page to write them on. [edited] is true
 * when the ones shown are already the listener's own, which can then be given up again.
 */
@Composable
internal fun EditLyricsSheet(
    lyrics: Lyrics?,
    edited: Boolean,
    onSave: (String) -> Unit,
    onUseOriginal: () -> Unit,
    onDismiss: () -> Unit,
) {
    // Lyrics can still arrive while the sheet is open, and must not replace what is being typed.
    val before = remember { lyrics?.editableText().orEmpty() }
    var text by rememberSaveable { mutableStateOf(before) }
    SonoraSheet(
        onDismiss = onDismiss,
        title = stringResource(Res.string.lyrics_edit),
        mainButton =
            SheetButton(
                text = stringResource(Res.string.save),
                enabled = text.isNotBlank() && text.trim() != before.trim(),
                onClick = { onSave(text) },
            ),
        quietButton =
            if (edited) SheetButton(text = stringResource(Res.string.lyrics_use_original), onClick = onUseOriginal) else null,
    ) {
        SonoraTextField(
            value = text,
            onValueChange = { text = it },
            modifier = Modifier.padding(horizontal = 20.dp),
            placeholder = stringResource(Res.string.lyrics_edit_hint),
            help = stringResource(Res.string.lyrics_edit_help),
            singleLine = false,
            minLines = 6,
        )
    }
}
