package cc.origin.browser

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cc.origin.browser.navigation.UrlResolver
import org.mozilla.geckoview.ContentBlocking
import org.mozilla.geckoview.GeckoResult
import org.mozilla.geckoview.GeckoSession
import org.mozilla.geckoview.GeckoSessionSettings
import org.mozilla.geckoview.WebRequestError

/**
 * The thin layer between Compose and GeckoView: one session, strict defaults, and the
 * counters that feed the Privacy Ledger. No tabs, no background sync, no hidden services.
 */
class BrowserEngine(context: Context) {

    private val app = context.applicationContext as OriginApplication
    val ledger: LedgerStore = app.ledger

    val session: GeckoSession

    var url by mutableStateOf("")
        private set
    var title by mutableStateOf("")
        private set
    var loading by mutableStateOf(false)
        private set
    var progress by mutableIntStateOf(0)
        private set
    var canGoBack by mutableStateOf(false)
        private set
    var canGoForward by mutableStateOf(false)
        private set
    var pageBlocked by mutableIntStateOf(0)
        private set
    var blockedSession by mutableIntStateOf(0)
        private set
    var loadFailed by mutableStateOf(false)
        private set

    private val hostCounts = HashMap<String, Int>()

    init {
        val settings = GeckoSessionSettings.Builder()
            .userAgentMode(GeckoSessionSettings.USER_AGENT_MODE_MOBILE)
            .viewportMode(GeckoSessionSettings.VIEWPORT_MODE_MOBILE)
            .suspendMediaWhenInactive(true)
            .build()

        session = GeckoSession(settings)
        session.open(app.runtime)
        wireDelegates()
    }

    fun load(input: String) {
        val target = UrlResolver.resolve(input)
        if (target.isBlank()) return
        url = target
        loadFailed = false
        session.loadUri(target)
    }

    fun reload() {
        loadFailed = false
        session.reload()
    }

    fun goBack() = session.goBack()

    fun goForward() = session.goForward()

    fun stop() = session.stop()

    fun topHosts(limit: Int = 6): List<Pair<String, Int>> = hostCounts.entries
        .sortedByDescending { it.value }
        .take(limit)
        .map { it.key to it.value }

    fun close() {
        ledger.flush()
        session.close()
    }

    private fun wireDelegates() {
        session.navigationDelegate = object : GeckoSession.NavigationDelegate {
            override fun onCanGoBack(session: GeckoSession, canGoBack: Boolean) {
                this@BrowserEngine.canGoBack = canGoBack
            }

            override fun onCanGoForward(session: GeckoSession, canGoForward: Boolean) {
                this@BrowserEngine.canGoForward = canGoForward
            }

            // One-session model: open new-window requests in place instead of spawning
            // another Gecko surface. Cheap, predictable, and enough for v0.0.1.
            override fun onNewSession(session: GeckoSession, uri: String): GeckoResult<GeckoSession>? {
                session.loadUri(uri)
                return null
            }

            override fun onLoadError(
                session: GeckoSession,
                uri: String?,
                error: WebRequestError,
            ): GeckoResult<String>? {
                loadFailed = true
                return null
            }
        }

        session.progressDelegate = object : GeckoSession.ProgressDelegate {
            override fun onPageStart(session: GeckoSession, url: String) {
                this@BrowserEngine.url = url
                loading = true
                progress = 0
                pageBlocked = 0
                loadFailed = false
            }

            override fun onPageStop(session: GeckoSession, success: Boolean) {
                loading = false
                if (success) progress = 100
                ledger.flush()
            }

            override fun onProgressChange(session: GeckoSession, progress: Int) {
                this@BrowserEngine.progress = progress.coerceIn(0, 100)
            }
        }

        session.contentDelegate = object : GeckoSession.ContentDelegate {
            override fun onTitleChange(session: GeckoSession, title: String?) {
                this@BrowserEngine.title = title.orEmpty()
            }
        }

        session.contentBlockingDelegate = object : ContentBlocking.Delegate {
            override fun onContentBlocked(session: GeckoSession, event: ContentBlocking.BlockEvent) {
                if (!event.isBlocking) return
                val host = runCatching { Uri.parse(event.uri).host }
                    .getOrNull()
                    ?.removePrefix("www.")
                    ?: return
                ledger.record(BlockCategory.label(event.antiTrackingCategory))
                blockedSession += 1
                pageBlocked += 1
                hostCounts[host] = (hostCounts[host] ?: 0) + 1
            }
        }
    }
}
