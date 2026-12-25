package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import app.vanshajpahwa.sonora.expect.ui.rememberGoogleAccountPicker
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.sign_in_continue
import app.vanshajpahwa.sonora.resources.sign_in_intro_library
import app.vanshajpahwa.sonora.resources.sign_in_intro_note
import app.vanshajpahwa.sonora.resources.sign_in_intro_title
import app.vanshajpahwa.sonora.resources.update_not_now
import app.vanshajpahwa.sonora.ui.icon.PlaylistPlay
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.navigation.destination.login.LoginDestination
import app.vanshajpahwa.sonora.ui.theme.SonoraShapes
import app.vanshajpahwa.sonora.ui.theme.typo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.jetbrains.compose.resources.stringResource

/**
 * The one way into signing in. Every sign-in button calls [open], which shows the intro sheet;
 * only its main button goes on to Google's page. The sheet is drawn by [SignInIntroHost] in the
 * app scaffold, so a screen needs no sheet of its own.
 */
object SignInIntro {
    private val _visible = MutableStateFlow(false)
    val visible: StateFlow<Boolean> = _visible.asStateFlow()

    fun open() {
        _visible.value = true
    }

    fun close() {
        _visible.value = false
    }

    // Kept out of the navigation arguments, which are written to disk with the back stack.
    private var pickedEmail: String? = null

    internal fun pick(email: String?) {
        pickedEmail = email
    }

    /** The account tapped in the system's list, once. Null opens the sign-in page with no address. */
    fun takePickedEmail(): String? = pickedEmail.also { pickedEmail = null }
}

@Composable
fun SignInIntroHost(navController: NavController) {
    val visible by SignInIntro.visible.collectAsStateWithLifecycle()
    val pickAccount =
        rememberGoogleAccountPicker { email ->
            SignInIntro.pick(email)
            navController.navigate(LoginDestination) { launchSingleTop = true }
        }
    if (visible) {
        SignInIntroSheet(
            onDismiss = { SignInIntro.close() },
            onContinue = pickAccount,
        )
    }
}

/**
 * Says what signing in gives and where the password is typed, before anything from Google loads.
 *
 * @param onContinue runs once the sheet has closed.
 */
@Composable
private fun SignInIntroSheet(
    onDismiss: () -> Unit,
    onContinue: () -> Unit,
) {
    SonoraSheet(
        onDismiss = onDismiss,
        title = stringResource(Res.string.sign_in_intro_title),
        mainButton = SheetButton(stringResource(Res.string.sign_in_continue), onClick = onContinue),
        quietButton = SheetButton(stringResource(Res.string.update_not_now)) {},
    ) {
        SheetRow(
            title = stringResource(Res.string.sign_in_intro_library),
            onClick = null,
            icon = SonoraIcons.PlaylistPlay,
            iconTint = MaterialTheme.colorScheme.primary,
            titleMaxLines = Int.MAX_VALUE,
        )
        SheetText(stringResource(Res.string.sign_in_intro_note))
    }
}

/**
 * A card with one action: the offer to sign in, the notice that a sign-in has expired, or the offer
 * of the other look. [onHide] adds the quiet button that puts the card away.
 *
 * @param glass whether the page under the card is drawn in the glass theme.
 * @param mainAction false draws the action as a quiet button, for an offer that should not stand out.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SignInCard(
    title: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    text: String? = null,
    glass: Boolean = rememberGlassTheme(),
    hideLabel: String? = null,
    onHide: (() -> Unit)? = null,
    mainAction: Boolean = true,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(SonoraShapes.Container)
                .background(if (glass) glassPageCardFill() else MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(
            text = title,
            style = typo().labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (text != null) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = text,
                style = typo().bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(12.dp))
        // Wraps, so the second button drops to its own line when the two do not fit side by side.
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(SonoraButtonGap),
            verticalArrangement = Arrangement.spacedBy(SonoraButtonGap),
        ) {
            if (mainAction) {
                MainButton(text = actionLabel, onClick = onAction, size = SonoraButtonSize.Card)
            } else {
                QuietButton(text = actionLabel, onClick = onAction, size = SonoraButtonSize.Card)
            }
            if (hideLabel != null && onHide != null) {
                QuietButton(
                    text = hideLabel,
                    onClick = onHide,
                    size = SonoraButtonSize.Card,
                )
            }
        }
    }
}
