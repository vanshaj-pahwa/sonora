package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.vanshajpahwa.domain.data.entities.GoogleAccountEntity
import app.vanshajpahwa.domain.utils.LocalResource
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.account_add
import app.vanshajpahwa.sonora.resources.account_none
import app.vanshajpahwa.sonora.resources.account_sign_out
import app.vanshajpahwa.sonora.resources.account_sign_out_all
import app.vanshajpahwa.sonora.resources.account_sign_out_all_text
import app.vanshajpahwa.sonora.resources.account_sign_out_all_title
import app.vanshajpahwa.sonora.resources.account_sign_out_title
import app.vanshajpahwa.sonora.resources.log_out_confirm_message
import app.vanshajpahwa.sonora.resources.youtube_account
import app.vanshajpahwa.sonora.ui.icon.Add
import app.vanshajpahwa.sonora.ui.icon.Close
import app.vanshajpahwa.sonora.ui.icon.PeopleAlt
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import coil3.compose.AsyncImage
import org.jetbrains.compose.resources.stringResource

/**
 * The YouTube accounts kept on this phone: switch between them, add one, sign out of one, or use
 * the app without any.
 */
@Composable
fun YouTubeAccountSheet(
    viewModel: SettingsViewModel,
    onDismiss: () -> Unit,
) {
    val accounts by viewModel.googleAccounts.collectAsStateWithLifecycle()
    var signingOut by remember { mutableStateOf<GoogleAccountEntity?>(null) }
    var signingOutAll by remember { mutableStateOf(false) }

    SonoraSheet(onDismiss = onDismiss, title = stringResource(Res.string.youtube_account)) { sheet ->
        val loaded = accounts as? LocalResource.Success
        val list = accounts.data.orEmpty()
        if (loaded == null && list.isEmpty()) {
            Box(Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.Center) { SonoraSpinner() }
        }
        Column(Modifier.fillMaxWidth().selectableGroup()) {
            list.forEach { account ->
                SheetRow(
                    title = account.name,
                    subtitle = account.email,
                    selected = account.isUsed,
                    titleMaxLines = 1,
                    onClick = { viewModel.setUsedAccount(account) },
                    leading = {
                        AsyncImage(
                            model = account.thumbnailUrl,
                            contentDescription = null,
                            placeholder = rememberVectorPainter(SonoraIcons.PeopleAlt),
                            error = rememberVectorPainter(SonoraIcons.PeopleAlt),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(44.dp).clip(CircleShape),
                        )
                    },
                    trailing = {
                        QuietButton(
                            text = stringResource(Res.string.account_sign_out),
                            onClick = { signingOut = account },
                            size = SonoraButtonSize.Card,
                        )
                    },
                )
            }
            if (loaded != null) {
                SheetRow(
                    title = stringResource(Res.string.account_none),
                    icon = SonoraIcons.PeopleAlt,
                    selected = list.none { it.isUsed },
                    onClick = {
                        viewModel.setUsedAccount(null)
                        sheet.close()
                    },
                )
            }
        }
        SheetRow(
            title = stringResource(Res.string.account_add),
            icon = SonoraIcons.Add,
            onClick = { sheet.close { SignInIntro.open() } },
        )
        if (list.size > 1) {
            SheetRow(
                title = stringResource(Res.string.account_sign_out_all),
                icon = SonoraIcons.Close,
                danger = true,
                onClick = { signingOutAll = true },
            )
        }
    }

    signingOut?.let { account ->
        ConfirmDialog(
            title = stringResource(Res.string.account_sign_out_title, account.name),
            text = stringResource(Res.string.log_out_confirm_message),
            confirmText = stringResource(Res.string.account_sign_out),
            onConfirm = {
                viewModel.signOutAccount(account)
                signingOut = null
            },
            onDismiss = { signingOut = null },
            danger = true,
        )
    }
    if (signingOutAll) {
        ConfirmDialog(
            title = stringResource(Res.string.account_sign_out_all_title),
            text = stringResource(Res.string.account_sign_out_all_text),
            confirmText = stringResource(Res.string.account_sign_out),
            onConfirm = {
                viewModel.logOutAllYouTube()
                signingOutAll = false
                onDismiss()
            },
            onDismiss = { signingOutAll = false },
            danger = true,
        )
    }
}
