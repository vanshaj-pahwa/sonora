package app.vanshajpahwa.sonora.expect.ui

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember

interface WebViewCookieManager {
    fun getCookie(url: String): String

    fun removeAllCookies()
}

expect fun createWebViewCookieManager(): WebViewCookieManager

sealed class WebViewState {
    data class Loading(
        val progress: Int,
    ) : WebViewState()

    object Finished : WebViewState()
}

@Composable
fun rememberWebViewState(): MutableState<WebViewState> =
    remember {
        mutableStateOf(WebViewState.Loading(0))
    }

/** Why the page itself did not load. A failed image or script inside a page is not reported. */
enum class WebViewLoadError {
    NoConnection,
    Other,
}

/**
 * @param onUrlChange the address the view is on, called again on every redirect and navigation.
 * @param onPageFinished not called for a page that failed to load; [onLoadError] is instead.
 */
@Composable
expect fun PlatformWebView(
    state: MutableState<WebViewState> = rememberWebViewState(),
    initUrl: String,
    aboveContent: @Composable (BoxScope.() -> Unit) = {},
    onUrlChange: (String) -> Unit = {},
    onLoadError: (WebViewLoadError) -> Unit = {},
    onPageFinished: (String) -> Unit,
)

@Composable
expect fun DiscordWebView(
    state: MutableState<WebViewState> = rememberWebViewState(),
    aboveContent: @Composable (BoxScope.() -> Unit) = {},
    onLoginDone: (token: String) -> Unit
)