package cc.origin.browser.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class UrlResolverTest {

    @Test
    fun keepsExplicitSchemes() {
        assertEquals("https://example.com/a", UrlResolver.resolve("https://example.com/a"))
        assertEquals("http://example.com", UrlResolver.resolve("http://example.com"))
        assertEquals("about:config", UrlResolver.resolve("about:config"))
    }

    @Test
    fun upgradesBareDomains() {
        assertEquals("https://example.com", UrlResolver.resolve("example.com"))
        assertEquals("https://wikipedia.org/wiki/Web_browser", UrlResolver.resolve("wikipedia.org/wiki/Web_browser"))
    }

    @Test
    fun keepsLocalhostPlainHttp() {
        assertEquals("http://localhost:8080", UrlResolver.resolve("localhost:8080"))
        assertEquals("http://127.0.0.1:3000", UrlResolver.resolve("127.0.0.1:3000"))
    }

    @Test
    fun searchesEverythingElse() {
        assertEquals(
            "https://duckduckgo.com/?q=privacy+is+not+a+feature",
            UrlResolver.resolve("privacy is not a feature"),
        )
    }

    @Test
    fun blankInputIsIgnored() {
        assertEquals("", UrlResolver.resolve("   "))
    }

    @Test
    fun displayHostIsCompact() {
        assertEquals("example.com", UrlResolver.displayHost("https://www.example.com/path?q=1"))
        assertEquals("wikipedia.org", UrlResolver.displayHost("https://wikipedia.org"))
        assertEquals("Origin", UrlResolver.displayHost(""))
    }
}
