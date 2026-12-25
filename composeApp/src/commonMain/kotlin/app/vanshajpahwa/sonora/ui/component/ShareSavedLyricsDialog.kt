package app.vanshajpahwa.sonora.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.contributor_email
import app.vanshajpahwa.sonora.resources.contributor_name
import app.vanshajpahwa.sonora.resources.help_build_lyrics_database
import app.vanshajpahwa.sonora.resources.help_build_lyrics_database_description
import app.vanshajpahwa.sonora.resources.later
import app.vanshajpahwa.sonora.resources.share
import app.vanshajpahwa.sonora.resources.use_anonymous

@Composable
@ExperimentalMaterial3Api
fun ShareSavedLyricsDialog(
    onDismissRequest: () -> Unit,
    onConfirm: (
        contributor: Pair<String, String>?,
    ) -> Unit, // contributor name and email, null if anonymous
) {
    var useAnonymous by remember {
        mutableStateOf(true)
    }
    var contributorName by remember {
        mutableStateOf("")
    }
    var contributorEmail by remember {
        mutableStateOf("")
    }

    SonoraSheet(
        onDismiss = onDismissRequest,
        title = stringResource(Res.string.help_build_lyrics_database),
        mainButton =
            SheetButton(stringResource(Res.string.share)) {
                onConfirm(
                    if (useAnonymous) {
                        null
                    } else {
                        Pair(contributorName, contributorEmail)
                    },
                )
            },
        quietButton = SheetButton(stringResource(Res.string.later)) {},
    ) {
        SheetText(stringResource(Res.string.help_build_lyrics_database_description))
        AnimatedVisibility(
            modifier = Modifier.padding(horizontal = SheetPadding, vertical = 12.dp),
            visible = !useAnonymous,
            enter = fadeIn() + slideInHorizontally(),
            exit = fadeOut() + slideOutHorizontally(),
        ) {
            Column {
                SonoraTextField(
                    value = contributorName,
                    onValueChange = { contributorName = it },
                    label = stringResource(Res.string.contributor_name),
                    placeholder = stringResource(Res.string.contributor_name),
                )
                Spacer(Modifier.height(8.dp))
                SonoraTextField(
                    value = contributorEmail,
                    onValueChange = { contributorEmail = it },
                    label = stringResource(Res.string.contributor_email),
                    placeholder = stringResource(Res.string.contributor_email),
                    isError = contributorEmail.isNotEmpty() && !contributorEmail.contains("@"),
                )
            }
        }
        SheetRow(
            title = stringResource(Res.string.use_anonymous),
            onClick = null,
            modifier = Modifier.toggleable(value = useAnonymous, role = Role.Checkbox) { useAnonymous = it },
            trailing = { CheckMark(checked = useAnonymous) },
        )
    }
}
