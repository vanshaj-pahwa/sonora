package app.vanshajpahwa.sonora.expect.ui

import android.graphics.Bitmap
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JsResult
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

actual fun createWebViewCookieManager(): WebViewCookieManager =
    object : WebViewCookieManager {
        override fun getCookie(url: String): String {
            val cookie = CookieManager.getInstance()
            return if (cookie.hasCookies()) {
                cookie.getCookie(url)
            } else {
                ""
            }
        }

        override fun removeAllCookies() {
            CookieManager.getInstance().removeAllCookies(null)
            CookieManager.getInstance().flush()
        }
    }

@Composable
actual fun PlatformWebView(
    state: MutableState<WebViewState>,
    initUrl: String,
    aboveContent: @Composable (BoxScope.() -> Unit),
    onUrlChange: (String) -> Unit,
    onLoadError: (WebViewLoadError) -> Unit,
    onPageFinished: (String) -> Unit,
) {
    // The view is built once, so its clients read the latest callbacks through these.
    val latestUrlChange by rememberUpdatedState(onUrlChange)
    val latestLoadError by rememberUpdatedState(onLoadError)
    val latestPageFinished by rememberUpdatedState(onPageFinished)
    Box {
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams =
                        ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT,
                        )
                    webViewClient =
                        object : WebViewClient() {
                            // A failed page still ends with onPageFinished, which must not be
                            // taken for the page having arrived.
                            private var failed = false

                            override fun onPageStarted(
                                view: WebView?,
                                url: String?,
                                favicon: Bitmap?,
                            ) {
                                failed = false
                                state.value = WebViewState.Loading(0)
                                url?.let { latestUrlChange(it) }
                            }

                            override fun doUpdateVisitedHistory(
                                view: WebView?,
                                url: String?,
                                isReload: Boolean,
                            ) {
                                super.doUpdateVisitedHistory(view, url, isReload)
                                url?.let { latestUrlChange(it) }
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?,
                            ) {
                                if (request?.isForMainFrame != true) return
                                failed = true
                                latestLoadError(
                                    when (error?.errorCode) {
                                        WebViewClient.ERROR_HOST_LOOKUP,
                                        WebViewClient.ERROR_CONNECT,
                                        WebViewClient.ERROR_TIMEOUT,
                                        WebViewClient.ERROR_IO,
                                        ->
                                            WebViewLoadError.NoConnection

                                        else -> WebViewLoadError.Other
                                    },
                                )
                            }

                            override fun onPageFinished(
                                view: WebView?,
                                url: String?,
                            ) {
                                state.value = WebViewState.Finished
                                if (failed) return
                                url?.let {
                                    latestUrlChange(view?.url ?: it)
                                    latestPageFinished(it)
                                }
                            }
                        }
                    webChromeClient =
                        object : WebChromeClient() {
                            override fun onProgressChanged(
                                view: WebView?,
                                newProgress: Int,
                            ) {
                                state.value =
                                    if (newProgress >= 100) WebViewState.Finished else WebViewState.Loading(newProgress)
                            }
                        }
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    // Lets the phone's password manager offer a saved password on the page.
                    importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_YES

                    loadUrl(initUrl)
                }
            },
            modifier = Modifier.fillMaxSize(),
            onRelease = { it.stopLoading() },
        )
        aboveContent()
    }
}

@Composable
actual fun DiscordWebView(
    state: MutableState<WebViewState>,
    aboveContent: @Composable (BoxScope.() -> Unit),
    onLoginDone: (String) -> Unit
) {
    val url = "https://discord.com/login"
    Box {
        AndroidView(factory = {
            WebView(it).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
                )
                webViewClient = object : WebViewClient() {

                    @Deprecated("Deprecated in Java")
                    override fun shouldOverrideUrlLoading(
                        webView: WebView,
                        url: String,
                    ): Boolean {
                        stopLoading()
                        if (url.endsWith("/app")) {
                            loadUrl(JS_SNIPPET)
                        }
                        return false
                    }
                }
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true

                if (android.os.Build.MANUFACTURER.equals(MOTOROLA, ignoreCase = true)) {
                    settings.userAgentString = SAMSUNG_USER_AGENT
                }
                webChromeClient = object : WebChromeClient() {
                    override fun onJsAlert(
                        view: WebView,
                        url: String,
                        message: String,
                        result: JsResult,
                    ): Boolean {
                        onLoginDone(message)
                        return true
                    }
                }
                loadUrl(url)
            }
        })
        aboveContent()
    }
}

const val JS_SNIPPET =
    "javascript:(function()%7Bvar%20i%3Ddocument.createElement('iframe')%3Bdocument.body.appendChild(i)%3Balert(i.contentWindow.localStorage.token.slice(1,-1))%7D)()"
private const val MOTOROLA = "motorola"
private const val SAMSUNG_USER_AGENT =
    "Mozilla/5.0 (Linux; Android 14; SM-S921U; Build/UP1A.231005.007) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/129.0.0.0 Mobile Safari/537.363"