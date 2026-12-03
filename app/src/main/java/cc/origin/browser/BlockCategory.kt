package cc.origin.browser

import org.mozilla.geckoview.ContentBlocking

/** Maps Gecko's anti-tracking bit flags to short, human labels for the ledger. */
object BlockCategory {
    fun label(bits: Int): String = when {
        bits and ContentBlocking.AntiTracking.FINGERPRINTING != 0 -> "Fingerprinting"
        bits and ContentBlocking.AntiTracking.CRYPTOMINING != 0 -> "Cryptomining"
        bits and ContentBlocking.AntiTracking.SOCIAL != 0 -> "Social"
        bits and ContentBlocking.AntiTracking.EMAIL != 0 -> "Email"
        bits and ContentBlocking.AntiTracking.ANALYTIC != 0 -> "Analytics"
        bits and ContentBlocking.AntiTracking.AD != 0 -> "Advertising"
        bits and ContentBlocking.AntiTracking.CONTENT != 0 -> "Content"
        bits and ContentBlocking.AntiTracking.STP != 0 -> "Tracking"
        else -> "Other"
    }
}
