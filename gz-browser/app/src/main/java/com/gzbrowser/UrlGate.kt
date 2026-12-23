package com.gzbrowser

import java.io.File
import java.net.URI

/**
 * Single gate for every URL that reaches WebView.loadUrl from app code
 * (bookmarks, shortcuts, context menu, session restore, popups, home URL).
 *
 * WebViewClient.shouldOverrideUrlLoading only sees link clicks and redirects;
 * a programmatic loadUrl bypasses it, so the check has to live here instead.
 *
 * Allowed: https, http (upgraded to https), a bare host (https added),
 * about:blank, the built-in home marker, and file: pages inside the app's
 * own games folder. Everything else (javascript:, data:, intent:, content:,
 * file: anywhere else, ...) is rejected.
 */
object UrlGate {
    const val HOME_PAGE = "gbf:home"

    private val schemeRe = Regex("^([A-Za-z][A-Za-z0-9+.-]*):(.*)$", RegexOption.DOT_MATCHES_ALL)

    /** Returns the URL that may be loaded, or null when it must be blocked. */
    fun sanitize(raw: String?, gamesDir: File): String? {
        val u = raw?.trim().orEmpty()
        if (u.isEmpty()) return null
        if (u == HOME_PAGE || u == "about:blank") return u
        // No whitespace or control characters anywhere: they are only ever
        // used to smuggle a scheme past a prefix check ("java\tscript:").
        if (u.any { it <= ' ' || it == '\u007f' }) return null
        // Chromium treats a backslash in a special-scheme URL as a slash;
        // never let one smuggle a different host past the checks below.
        if (u.contains('\\')) return null

        val m = schemeRe.matchEntire(u)?.takeIf { !it.groupValues[1].contains('.') }
        if (m == null) {
            // Bare host typed into a bookmark, e.g. "gbf.wiki" or "example.com/x".
            val host = u.substringBefore('/').substringBefore('?').substringBefore('#')
            return if (host.contains('.')) "https://$u" else null
        }
        return when (m.groupValues[1].lowercase()) {
            "https" -> if (hasHost(u)) "https" + u.substring(u.indexOf(':')) else null
            "http" -> if (hasHost(u)) "https" + u.substring(u.indexOf(':')) else null
            "file" -> fileInGames(u, gamesDir)
            else -> null
        }
    }

    private fun hasHost(u: String): Boolean = try {
        val uri = URI(u)
        if (!uri.host.isNullOrEmpty()) true
        else {
            // URI rejects hosts with underscores that Chromium accepts.
            val authority = uri.authority ?: return false
            val hostPart = authority.substringAfterLast('@').substringBefore(':')
            hostPart.isNotEmpty() && hostPart.all { it.isLetterOrDigit() || it in "_.-" } &&
                !hostPart.startsWith(".") && !hostPart.endsWith(".") && !hostPart.contains("..")
        }
    } catch (e: Exception) {
        false
    }

    private fun fileInGames(u: String, gamesDir: File): String? = try {
        val uri = URI(u)
        val host = uri.host
        if (!host.isNullOrEmpty() && host != "localhost") null
        else {
            val path = uri.path ?: return null
            val canonical = File(path).canonicalPath
            val base = gamesDir.canonicalPath
            if (canonical.startsWith(base + File.separator)) u else null
        }
    } catch (e: Exception) {
        null
    }
}
