package app.still.client.web

import android.net.Uri
import android.webkit.CookieManager

/**
 * Keeps top-level WebView navigation strictly scoped to Messages, Reels,
 * and necessary authentication flows.
 */
object RouteGuard {
    const val INBOX_URL = "https://www.instagram.com/direct/inbox/"
    const val REELS_URL = "https://www.instagram.com/reels/"

    private val ALLOWED_HOSTS = setOf(
        "instagram.com",
        "www.instagram.com",
        "m.instagram.com",
        "accounts.instagram.com",
        "www.facebook.com",
        "m.facebook.com",
        "l.instagram.com",
        "meta.com",
        "www.meta.com",
        "accountscenter.instagram.com"
    )

    private val AUTH_PREFIXES = listOf(
        "/accounts/",
        "/challenge",
        "/consent",
        "/privacy/",
        "/oauth",
        "/auth_platform",
        "/fxcal",
        "/checkpoint",
        "/login",
        "/api/",
        "/ajax/"
    )

    private val APP_PREFIXES = listOf(
        "/direct",
        "/reels",
        "/reel/"
    )

    fun isLoggedIn(): Boolean {
        val cookies = runCatching {
            CookieManager.getInstance().getCookie("https://www.instagram.com")
        }.getOrNull().orEmpty()
        return cookies.contains("sessionid=")
    }

    fun isAuthUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return false
        val host = uri.host?.lowercase() ?: return false
        if (host == "accounts.instagram.com" ||
            host == "accountscenter.instagram.com" ||
            host == "www.facebook.com" ||
            host == "m.facebook.com" ||
            host.endsWith("meta.com")
        ) {
            return true
        }
        val path = uri.path.orEmpty()
        return AUTH_PREFIXES.any { path.startsWith(it) }
    }

    fun isAllowedUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return false
        val host = uri.host?.lowercase() ?: return false

        if (host !in ALLOWED_HOSTS) return false
        if (isAuthUrl(url)) return true

        val path = uri.path.orEmpty()
        if (APP_PREFIXES.any { path.startsWith(it) }) return true

        // Allow root landing path while signing in so Instagram's post-login
        // redirect chain completes without dropping session cookies.
        if (!isLoggedIn() && (path.isEmpty() || path == "/")) return true

        return false
    }

    fun isInstagramHost(url: String?): Boolean {
        val host = runCatching { Uri.parse(url).host?.lowercase() }.getOrNull() ?: return false
        return host.endsWith("instagram.com")
    }
}
