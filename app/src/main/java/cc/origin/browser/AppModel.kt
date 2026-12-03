package cc.origin.browser

import android.app.Activity
import android.app.role.RoleManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import cc.origin.browser.navigation.UrlResolver

enum class Sheet { Menu, Ledger, Protections, About }

/**
 * UI state holder for the single-activity app. Deliberately plain: no ViewModel factory,
 * no DI graph, no navigation library.
 */
class AppModel(
    private val activity: Activity,
    private val onFinish: () -> Unit,
) {
    private val app = activity.applicationContext as OriginApplication

    val ledger: LedgerStore = app.ledger

    var engine by mutableStateOf<BrowserEngine?>(null)
        private set

    var homeVisible by mutableStateOf(true)
        private set

    var sheet by mutableStateOf<Sheet?>(null)
    var showExtensions by mutableStateOf(false)
        private set

    fun open(raw: String) {
        val target = UrlResolver.resolve(raw)
        if (target.isBlank()) return

        val browser = engine ?: BrowserEngine(activity).also { engine = it }
        browser.load(target)
        homeVisible = false
        sheet = null
        showExtensions = false
    }

    fun goHome() {
        homeVisible = true
        sheet = null
        showExtensions = false
    }

    fun openExtensions() {
        showExtensions = true
        sheet = null
    }

    fun goBackFromOverlay() {
        showExtensions = false
    }

    fun shareAddress() {
        val value = engine?.url.orEmpty()
        if (value.isBlank()) return
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, value)
        }
        sheet = null
        runCatching {
            activity.startActivity(Intent.createChooser(send, "Share page"))
        }
    }

    fun handleBack() {
        when {
            showExtensions -> showExtensions = false
            sheet != null -> sheet = null
            !homeVisible -> {
                val browser = engine
                if (browser?.canGoBack == true) browser.goBack() else homeVisible = true
            }
            else -> onFinish()
        }
    }

    fun copyAddress() {
        val value = engine?.url.orEmpty()
        if (value.isBlank()) return
        val clipboard = activity.getSystemService(ClipboardManager::class.java)
        clipboard?.setPrimaryClip(ClipData.newPlainText("address", value))
        Toast.makeText(activity, "Address copied", Toast.LENGTH_SHORT).show()
        sheet = null
    }

    fun requestDefaultBrowser() {
        sheet = null
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roles = activity.getSystemService(RoleManager::class.java)
            if (roles != null &&
                roles.isRoleAvailable(RoleManager.ROLE_BROWSER) &&
                !roles.isRoleHeld(RoleManager.ROLE_BROWSER)
            ) {
                activity.startActivity(roles.createRequestRoleIntent(RoleManager.ROLE_BROWSER))
                return
            }
        }
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", activity.packageName, null),
        )
        runCatching { activity.startActivity(intent) }
    }

    fun close() {
        ledger.flush()
        engine?.close()
        engine = null
    }
}
