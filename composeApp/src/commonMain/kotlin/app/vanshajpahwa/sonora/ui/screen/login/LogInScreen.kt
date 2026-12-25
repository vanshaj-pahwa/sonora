package app.vanshajpahwa.sonora.ui.screen.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import app.vanshajpahwa.common.Config
import app.vanshajpahwa.sonora.expect.ui.PlatformWebView
import app.vanshajpahwa.sonora.expect.ui.WebViewLoadError
import app.vanshajpahwa.sonora.expect.ui.WebViewState
import app.vanshajpahwa.sonora.expect.ui.createWebViewCookieManager
import app.vanshajpahwa.sonora.expect.ui.rememberWebViewState
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.close
import app.vanshajpahwa.sonora.resources.sign_in_address_not_secure
import app.vanshajpahwa.sonora.resources.sign_in_address_secure
import app.vanshajpahwa.sonora.resources.sign_in_done
import app.vanshajpahwa.sonora.resources.sign_in_failed_account
import app.vanshajpahwa.sonora.resources.sign_in_failed_no_connection
import app.vanshajpahwa.sonora.resources.sign_in_failed_page
import app.vanshajpahwa.sonora.resources.sign_in_finishing
import app.vanshajpahwa.sonora.resources.signed_in
import app.vanshajpahwa.sonora.resources.state_error_retry
import app.vanshajpahwa.sonora.ui.component.AppSnackbar
import app.vanshajpahwa.sonora.ui.component.AppSnackbarMessage
import app.vanshajpahwa.sonora.ui.component.DevLogInBottomSheet
import app.vanshajpahwa.sonora.ui.component.DevLogInType
import app.vanshajpahwa.sonora.ui.component.IconButton
import app.vanshajpahwa.sonora.ui.component.MainButton
import app.vanshajpahwa.sonora.ui.component.QuietIconButton
import app.vanshajpahwa.sonora.ui.component.SignInIntro
import app.vanshajpahwa.sonora.ui.icon.Close
import app.vanshajpahwa.sonora.ui.icon.Error
import app.vanshajpahwa.sonora.ui.icon.Lock
import app.vanshajpahwa.sonora.ui.icon.LogoDev
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.ui.theme.typo
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import io.ktor.http.encodeURLParameter
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

private enum class SignInFailure {
    NoConnection,
    Page,
    Account,
}

/**
 * Google's sign-in page in a web view, under a bar that shows the address the view is really on.
 *
 * The account is only written once Google has sent the view on to YouTube Music. Leaving before
 * that changes nothing: the stored sign-in is not in the web view, and the view's own cookies are
 * cleared when the page opens and again when it closes.
 */
@Composable
fun LoginScreen(
    innerPadding: PaddingValues,
    navController: NavController,
    settingsViewModel: SettingsViewModel = koinViewModel(),
    hideBottomNavigation: () -> Unit,
    showBottomNavigation: () -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    var devLoginSheet by rememberSaveable { mutableStateOf(false) }

    // Cleared here and not in an effect, so it happens before the view loads its first page. A
    // Google session left by an earlier attempt would otherwise be signed in again unasked.
    val cookies = remember { createWebViewCookieManager().also { it.removeAllCookies() } }
    val state = rememberWebViewState()
    // Only held in memory. It reaches the database with the account, after Google has signed it in.
    var pickedEmail by remember { mutableStateOf(SignInIntro.takePickedEmail()) }
    val startUrl = loginUrl(pickedEmail)
    var address by remember { mutableStateOf(startUrl) }
    var failure by remember { mutableStateOf<SignInFailure?>(null) }
    var finishing by remember { mutableStateOf(false) }
    // A new number builds a new web view, which starts again from the sign-in address.
    var attempt by remember { mutableIntStateOf(0) }
    var closed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        hideBottomNavigation()
    }

    DisposableEffect(Unit) {
        onDispose {
            closed = true
            showBottomNavigation()
            // While an account is being written its cookies are still being read, and that
            // step clears them itself when it is done.
            if (!finishing) cookies.removeAllCookies()
        }
    }

    val finish: (cookie: String) -> Unit = { cookie ->
        if (!finishing) {
            finishing = true
            failure = null
            coroutineScope.launch {
                var announced = false
                var doneMessage: String? = null
                // Not cancelled by leaving the page: once Google has signed the account in, it
                // is either written completely or not at all.
                val added =
                    withContext(NonCancellable) {
                        val ok = cookie.isNotEmpty() && settingsViewModel.addAccount(cookie)
                        if (ok || closed) cookies.removeAllCookies()
                        if (ok) {
                            val name = settingsViewModel.activeAccountName()
                            doneMessage =
                                if (name != null) {
                                    getString(Res.string.sign_in_done, name)
                                } else {
                                    getString(Res.string.signed_in)
                                }
                            if (closed) {
                                doneMessage?.let { AppSnackbar.show(AppSnackbarMessage(it)) }
                                announced = true
                            }
                        }
                        ok
                    }
                if (closed) return@launch
                finishing = false
                if (added) {
                    navController.navigateUp()
                    if (!announced) doneMessage?.let { AppSnackbar.show(AppSnackbarMessage(it)) }
                } else {
                    failure = SignInFailure.Account
                }
            }
        }
    }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(top = innerPadding.calculateTopPadding(), bottom = innerPadding.calculateBottomPadding()),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            QuietIconButton(
                icon = SonoraIcons.Close,
                contentDescription = stringResource(Res.string.close),
                onClick = { navController.navigateUp() },
            )
            Spacer(Modifier.width(8.dp))
            AddressLine(url = address, modifier = Modifier.weight(1f))
            IconButton(onClick = { devLoginSheet = true }) {
                Icon(
                    imageVector = SonoraIcons.LogoDev,
                    contentDescription = "Developer Mode",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        // The strip keeps its height when idle, so the page does not move when loading ends.
        Box(Modifier.fillMaxWidth().height(2.dp)) {
            val loading = state.value as? WebViewState.Loading
            if (loading != null && failure == null && !finishing) {
                LinearProgressIndicator(
                    progress = { loading.progress.coerceIn(0, 100) / 100f },
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = Color.Transparent,
                )
            }
        }
        Box(Modifier.fillMaxSize()) {
            val failed = failure
            if (failed != null) {
                SignInFailed(
                    failure = failed,
                    onRetry = {
                        // An address Google's page did not accept is not tried twice.
                        if (failed == SignInFailure.Page) pickedEmail = null
                        failure = null
                        address = loginUrl(pickedEmail)
                        state.value = WebViewState.Loading(0)
                        attempt++
                    },
                )
            } else {
                key(attempt) {
                    PlatformWebView(
                        state = state,
                        initUrl = startUrl,
                        onUrlChange = { address = it },
                        onLoadError = { error ->
                            failure =
                                if (error == WebViewLoadError.NoConnection) {
                                    SignInFailure.NoConnection
                                } else {
                                    SignInFailure.Page
                                }
                        },
                    ) { url ->
                        if (url == Config.YOUTUBE_MUSIC_MAIN_URL) finish(cookies.getCookie(url))
                    }
                }
                if (finishing) {
                    Column(
                        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Spacer(Modifier.height(96.dp))
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            text = stringResource(Res.string.sign_in_finishing),
                            style = typo().bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 32.dp),
                        )
                    }
                }
            }
        }
    }

    if (devLoginSheet) {
        DevLogInBottomSheet(
            onDismiss = { devLoginSheet = false },
            onDone = { cookie -> finish(cookie) },
            type = DevLogInType.YouTube,
        )
    }
}

/** Google's sign-in page, with [email] already filled in when there is one. */
internal fun loginUrl(email: String?): String =
    if (email == null) Config.LOG_IN_URL else "${Config.LOG_IN_URL}&Email=${email.encodeURLParameter()}"

/**
 * The address the web view is on. The host has a line to itself and wraps instead of being cut,
 * so its start and its end can both be read; only the path under it is shortened.
 */
@Composable
private fun AddressLine(
    url: String,
    modifier: Modifier = Modifier,
) {
    val secure = url.startsWith("https://")
    val afterScheme = url.substringAfter("://", url)
    val authority = afterScheme.takeWhile { it != '/' && it != '?' && it != '#' }
    // Anything before an @ is a user name, which a hostile address can dress up as a host.
    val host = authority.substringAfterLast('@')
    // The query is left out: it is unreadable at this size and can hold the account's address.
    val path = afterScheme.drop(authority.length).substringBefore('?')
    // Only https is shown without its scheme, the way a browser shortens a secure address.
    val shownHost = if (secure) host else url.dropLast(afterScheme.length) + host
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (secure) SonoraIcons.Lock else SonoraIcons.Error,
            contentDescription =
                stringResource(
                    if (secure) Res.string.sign_in_address_secure else Res.string.sign_in_address_not_secure,
                ),
            tint = if (secure) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
            modifier = Modifier.size(16.dp),
        )
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f).padding(vertical = 6.dp)) {
            Text(
                text = shownHost,
                style = typo().labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (path.length > 1) {
                Text(
                    text = path,
                    style = typo().bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun SignInFailed(
    failure: SignInFailure,
    onRetry: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 32.dp, vertical = 64.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text =
                stringResource(
                    when (failure) {
                        SignInFailure.NoConnection -> Res.string.sign_in_failed_no_connection
                        SignInFailure.Page -> Res.string.sign_in_failed_page
                        SignInFailure.Account -> Res.string.sign_in_failed_account
                    },
                ),
            style = typo().bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        MainButton(
            text = stringResource(Res.string.state_error_retry),
            onClick = onRetry,
        )
    }
}
