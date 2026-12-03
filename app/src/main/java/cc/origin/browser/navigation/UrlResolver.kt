package cc.origin.browser.navigation

import java.net.URLEncoder
import java.nio.charset.StandardCharsets

/**
 * Pure input handling for the single address field. Kept free of Android types so it can be
 * unit-tested on the JVM.
 */
object UrlResolver {

    private val explicitSchemes = listOf(
        "http://", "https://", "about:", "file://", "data:", "view-source:", "moz-extension:",
    )

    fun resolve(input: String): String {
        val raw = input.trim()
        if (raw.isEmpty()) return ""

        if (explicitSchemes.any { raw.startsWith(it, ignoreCase = true) }) return raw

        val isLocal = raw.startsWith("localhost", ignoreCase = true) ||
            raw.startsWith("127.0.0.1") ||
            raw.startsWith("[::1]")
        if (isLocal) return "http://$raw"

        val looksLikeHost = !raw.contains(' ') && raw.contains('.')
        return if (looksLikeHost) {
            "https://$raw"
        } else {
            "https://duckduckgo.com/?q=" + URLEncoder.encode(raw, StandardCharsets.UTF_8.name())
        }
    }

    /** A compact, human-readable address for the URL pill. */
    fun displayHost(url: String): String {
        if (url.isBlank() || url == "about:blank") return "Origin"
        val withoutScheme = url.substringAfter("://", url)
        val host = withoutScheme
            .substringBefore('/')
            .substringBefore('?')
            .substringBefore('#')
        return host.removePrefix("www.").ifBlank { url }
    }
}
