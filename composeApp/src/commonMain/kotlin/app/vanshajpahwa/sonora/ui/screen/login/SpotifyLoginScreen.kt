package app.vanshajpahwa.sonora.ui.screen.login

import androidx.compose.runtime.CompositionLocalProvider
import app.vanshajpahwa.sonora.ui.component.LocalSideBarInset
import app.vanshajpahwa.sonora.ui.component.underSideBar
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import app.vanshajpahwa.common.Config
import app.vanshajpahwa.sonora.expect.ui.PlatformWebView
import app.vanshajpahwa.sonora.expect.ui.createWebViewCookieManager
import app.vanshajpahwa.sonora.expect.ui.rememberWebViewState
import app.vanshajpahwa.sonora.extension.getStringBlocking
import app.vanshajpahwa.sonora.ui.component.DevCookieLogInBottomSheet
import app.vanshajpahwa.sonora.ui.component.DevLogInBottomSheet
import app.vanshajpahwa.sonora.ui.component.DevLogInType
import app.vanshajpahwa.sonora.ui.icon.Cookie
import app.vanshajpahwa.sonora.ui.icon.LogoDev
import app.vanshajpahwa.sonora.ui.icon.SonoraIcons
import app.vanshajpahwa.sonora.viewModel.LogInViewModel
import app.vanshajpahwa.sonora.viewModel.SettingsViewModel
import dev.chrisbanes.haze.hazeEffect
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.materials.ExperimentalHazeMaterialsApi
import dev.chrisbanes.haze.materials.HazeMaterials
import dev.chrisbanes.haze.rememberHazeState
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import app.vanshajpahwa.sonora.resources.Res
import app.vanshajpahwa.sonora.resources.log_in_to_spotify
import app.vanshajpahwa.sonora.resources.login_success
import app.vanshajpahwa.sonora.ui.component.SonoraTopBar
import app.vanshajpahwa.sonora.ui.component.PlainIconButton
import app.vanshajpahwa.sonora.ui.component.MainIconButton

@OptIn(ExperimentalMaterial3Api::class, ExperimentalHazeMaterialsApi::class)
@Composable
fun SpotifyLoginScreen(
    innerPadding: PaddingValues,
    navController: NavController,
    viewModel: LogInViewModel = koinViewModel(),
    settingsViewModel: SettingsViewModel = koinViewModel(),
    hideBottomNavigation: () -> Unit,
    showBottomNavigation: () -> Unit,
) {
    val hazeState = rememberHazeState()
    val spotifyStatus by viewModel.spotifyStatus.collectAsStateWithLifecycle()

    val fullSpotifyCookies by viewModel.fullSpotifyCookies.collectAsStateWithLifecycle()

    var devLoginSheet by rememberSaveable {
        mutableStateOf(false)
    }

    var showCookiesBottomSheet by rememberSaveable {
        mutableStateOf(false)
    }

    // Hide bottom navigation when entering this screen
    LaunchedEffect(Unit) {
        hideBottomNavigation()
    }

    // Show bottom navigation when leaving this screen
    DisposableEffect(Unit) {
        onDispose {
            showBottomNavigation()
        }
    }

    // Handle login success
    LaunchedEffect(spotifyStatus) {
        if (spotifyStatus) {
            settingsViewModel.setSpotifyLogIn(true)
            viewModel.makeToast(getString(Res.string.login_success))
            navController.navigateUp()
        }
    }

    val state = rememberWebViewState()
    val cookieManager = createWebViewCookieManager()

    Box(modifier = Modifier.fillMaxSize().hazeSource(state = hazeState)) {
        Column {
            Spacer(
                Modifier
                    .size(
                        innerPadding.calculateTopPadding() + 64.dp,
                    ),
            )
            // WebView for Spotify login
            PlatformWebView(
                state,
                Config.SPOTIFY_LOG_IN_URL,
                aboveContent = {
                    MainIconButton(
                        icon = SonoraIcons.Cookie,
                        contentDescription = "Cookies",
                        onClick = {
                            showCookiesBottomSheet = true
                        },
                        modifier =
                            Modifier
                                .align(
                                    Alignment.BottomStart,
                                ).padding(innerPadding)
                                .padding(
                                    25.dp,
                                ),
                        diameter = 48.dp,
                    )
                    if (devLoginSheet) {
                        DevLogInBottomSheet(
                            onDismiss = {
                                devLoginSheet = false
                            },
                            onDone = { spdc ->
                                devLoginSheet = false
                                val spdcText = "sp_dc=$spdc"
                                viewModel.saveSpotifySpdc(spdcText)
                                viewModel.makeToast(getStringBlocking(Res.string.login_success))
                                navController.navigateUp()
                            },
                            type = DevLogInType.Spotify,
                        )
                    }

                    if (showCookiesBottomSheet) {
                        DevCookieLogInBottomSheet(
                            onDismiss = {
                                showCookiesBottomSheet = false
                            },
                            type = DevLogInType.Spotify,
                            cookies = fullSpotifyCookies,
                        )
                    }
                },
            ) { url ->
                val cookie = cookieManager.getCookie(url)
                cookie.takeIf {
                    it.isNotEmpty()
                }?.let { cookie ->
                    val cookies =
                        cookie.split("; ").map {
                            it.substringBefore('=') to it.substringAfter('=', "")
                        }
                    viewModel.setFullSpotifyCookies(cookies)
                }
                // Some login flows land on the status page with a query string appended
                // (e.g. /en/status?flow_ctx=...). Anchoring right after `status` made those
                // URLs fail the match silently, so sp_dc was never saved and auto-login
                // appeared to do nothing.
                val statusUrl = Regex("^https://accounts\\.spotify\\.com/(?:[^/]+/)?status(?:\\?.*)?$")
                if (statusUrl.matches(url)) {
                    cookie
                        .takeIf {
                            it.isNotEmpty()
                        }?.let {
                            viewModel.saveSpotifySpdc(it)
                        }
                    cookieManager.removeAllCookies()
                }
            }
        }

        // Top App Bar with haze effect
        SonoraTopBar(
            title = stringResource(Res.string.log_in_to_spotify),
            onBack = { navController.navigateUp() },
            modifier =
                Modifier
                    .align(Alignment.TopCenter)
                    .underSideBar()
                    .hazeEffect(state = hazeState, style = HazeMaterials.ultraThin()) {
                        blurEnabled = true
                    }.padding(start = LocalSideBarInset.current),
            actions = {
                PlainIconButton(
                    onClick = {
                        devLoginSheet = true
                    },
                ) {
                    Icon(
                        SonoraIcons.LogoDev,
                        "Developer Mode",
                    )
                }
            },
        )
    }
}