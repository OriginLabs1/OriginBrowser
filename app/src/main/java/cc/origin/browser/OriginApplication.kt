package cc.origin.browser

import android.app.Application
import org.mozilla.geckoview.ContentBlocking
import org.mozilla.geckoview.GeckoRuntime
import org.mozilla.geckoview.GeckoRuntimeSettings

/**
 * Process-wide Origin state.
 *
 * The Gecko runtime is created lazily: launch goes straight to the Ledger Home without
 * paying engine startup cost or holding Gecko memory until the first navigation.
 */
class OriginApplication : Application() {

    val ledger: LedgerStore by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { LedgerStore(this) }

    val runtime: GeckoRuntime by lazy(LazyThreadSafetyMode.SYNCHRONIZED) { createRuntime() }

    private fun createRuntime(): GeckoRuntime {
        val blocking = ContentBlocking.Settings.Builder()
            .antiTracking(ContentBlocking.AntiTracking.STRICT)
            .cookieBehavior(ContentBlocking.CookieBehavior.ACCEPT_FIRST_PARTY_AND_ISOLATE_OTHERS)
            .cookieBehaviorPrivateMode(ContentBlocking.CookieBehavior.ACCEPT_NONE)
            .strictSocialTrackingProtection(true)
            .cookiePurging(true)
            .queryParameterStrippingEnabled(true)
            .queryParameterStrippingPrivateBrowsingEnabled(true)
            .build()

        val settings = GeckoRuntimeSettings.Builder()
            // about:config is a debugging aid, not a user-facing escape hatch. Keep it
            // out of release builds so the hardened defaults cannot be edited away.
            .aboutConfigEnabled(BuildConfig.DEBUG)
            .javaScriptEnabled(true)
            .allowInsecureConnections(GeckoRuntimeSettings.HTTPS_ONLY)
            .contentBlocking(blocking)
            .globalPrivacyControlEnabled(true)
            .loginAutofillEnabled(false)
            .consoleOutput(false)
            .trustedRecursiveResolverMode(GeckoRuntimeSettings.TRR_MODE_FIRST)
            .trustedRecursiveResolverUri("https://mozilla.cloudflare-dns.com/dns-query")
            .build()

        return GeckoRuntime.create(this, settings)
    }
}
