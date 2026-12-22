package app.still.client.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import app.still.client.data.FocusSettings
import app.still.client.web.FocusInjector
import app.still.client.web.RouteGuard

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun StillWebView(
    webView: WebView,
    settings: FocusSettings,
    modifier: Modifier = Modifier
) {
    // Re-inject distraction-stripping CSS/JS whenever Focus preferences change
    LaunchedEffect(settings) {
        webView.evaluateJavascript(FocusInjector.buildScript(settings), null)
    }

    AndroidView(
        modifier = modifier.fillMaxSize(),
        factory = { context ->
            webView.apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                setBackgroundColor(Color.BLACK)

                // Persist login session cookies cleanly
                CookieManager.getInstance().apply {
                    setAcceptCookie(true)
                    setAcceptThirdPartyCookies(this@apply, true)
                }

                this.settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    databaseEnabled = true
                    mediaPlaybackRequiresUserGesture = false
                    mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                    loadWithOverviewMode = true
                    useWideViewPort = true
                    builtInZoomControls = false
                    displayZoomControls = false
                }

                webChromeClient = WebChromeClient()
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(
                        view: WebView,
                        request: WebResourceRequest
                    ): Boolean {
                        val url = request.url?.toString().orEmpty()
                        if (!request.isForMainFrame) return false

                        return when {
                            RouteGuard.isAllowedUrl(url) -> false
                            RouteGuard.isInstagramHost(url) -> {
                                // Redirect Home/Explore/Stories back to calm Inbox
                                view.loadUrl(RouteGuard.INBOX_URL)
                                true
                            }
                            else -> {
                                // Open external links outside the client
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, request.url))
                                }
                                true
                            }
                        }
                    }

                    override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
                        super.onPageStarted(view, url, favicon)
                        view.evaluateJavascript(FocusInjector.buildScript(settings), null)
                    }

                    override fun onPageFinished(view: WebView, url: String?) {
                        super.onPageFinished(view, url)
                        view.evaluateJavascript(FocusInjector.buildScript(settings), null)
                    }
                }

                if (url.isNullOrBlank()) {
                    loadUrl(RouteGuard.INBOX_URL)
                }
            }
        }
    )
}
