package app.vanshajpahwa.sonora.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import kotlinx.coroutines.launch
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

private val SheetSidePadding = 24.dp

/**
 * Says what signing in gives and where the password is typed, before anything from Google loads.
 * The content scrolls, so both buttons stay reachable at the largest font sizes.
 *
 * @param onContinue runs once the sheet has closed.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SignInIntroSheet(
    onDismiss: () -> Unit,
    onContinue: () -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var closing by remember { mutableStateOf(false) }

    val close: (then: () -> Unit) -> Unit = { then ->
        if (!closing) {
            closing = true
            coroutineScope.launch {
                try {
                    sheetState.hide()
                } finally {
                    onDismiss()
                    then()
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.Transparent,
        contentColor = Color.Transparent,
        dragHandle = null,
        scrimColor = Color.Black.copy(alpha = .5f),
    ) {
        GlassSheetCard(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .wrapContentHeight(),
            shape = SonoraShapes.SheetTop,
            solidColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Column(
                modifier =
                    Modifier
                        .navigationBarsPadding()
                        .verticalScroll(rememberScrollState()),
            ) {
                Spacer(modifier = Modifier.height(10.dp))
                Card(
                    modifier =
                        Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(36.dp)
                            .height(4.dp),
                    colors =
                        CardDefaults.cardColors().copy(
                            containerColor = MaterialTheme.colorScheme.outline,
                        ),
                    shape = SonoraShapes.Capsule,
                ) {}
                Text(
                    text = stringResource(Res.string.sign_in_intro_title),
                    style = typo().titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier =
                        Modifier.padding(
                            start = SheetSidePadding,
                            end = SheetSidePadding,
                            top = 16.dp,
                            bottom = 16.dp,
                        ),
                )
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = SheetSidePadding),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = SonoraIcons.PlaylistPlay,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = stringResource(Res.string.sign_in_intro_library),
                        style = typo().bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                }
                Text(
                    text = stringResource(Res.string.sign_in_intro_note),
                    style = typo().bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier =
                        Modifier.padding(
                            start = SheetSidePadding,
                            end = SheetSidePadding,
                            top = 16.dp,
                        ),
                )
                MainButton(
                    text = stringResource(Res.string.sign_in_continue),
                    onClick = { close(onContinue) },
                    modifier =
                        Modifier
                            .padding(start = SheetSidePadding, end = SheetSidePadding, top = 20.dp)
                            .fillMaxWidth(),
                )
                QuietButton(
                    text = stringResource(Res.string.update_not_now),
                    onClick = { close {} },
                    modifier =
                        Modifier
                            .padding(
                                start = SheetSidePadding,
                                end = SheetSidePadding,
                                top = SonoraButtonGap,
                                bottom = 16.dp,
                            ).fillMaxWidth(),
                )
            }
        }
    }
}

/**
 * A card about the account with one main action: the offer to sign in, or the notice that a
 * sign-in has expired. [onHide] adds the quiet button that puts the card away.
 *
 * @param glass whether the page under the card is drawn in the glass theme.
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
            MainButton(
                text = actionLabel,
                onClick = onAction,
                size = SonoraButtonSize.Card,
            )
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
