package app.still.client.web

import android.net.Uri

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
        "l.instagram.com"
    )

    private val ALLOWED_PREFIXES = listOf(
        "/direct",
        "/reels",
        "/reel/",
        "/accounts/login",
        "/accounts/onetap",
        "/accounts/two_factor",
        "/challenge",
        "/consent",
        "/privacy/checks",
        "/oauth"
    )

    fun isAllowedUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val uri = runCatching { Uri.parse(url) }.getOrNull() ?: return false
        val host = uri.host?.lowercase() ?: return false

        if (host !in ALLOWED_HOSTS) return false
        if (host == "www.facebook.com" || host == "m.facebook.com") {
            return true // Allow SSO login handoff if user uses Facebook login
        }

        val path = uri.path.orEmpty()
        return ALLOWED_PREFIXES.any { path.startsWith(it) }
    }

    fun isInstagramHost(url: String?): Boolean {
        val host = runCatching { Uri.parse(url).host?.lowercase() }.getOrNull() ?: return false
        return host.endsWith("instagram.com")
    }
}
