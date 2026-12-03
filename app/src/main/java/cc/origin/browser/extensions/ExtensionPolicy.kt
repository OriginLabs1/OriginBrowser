package cc.origin.browser.extensions

/**
 * Reference implementation of the Origin extension policy chokepoint.
 *
 * In the v0.1 runtime every WebExtension network request will be evaluated here before it
 * leaves the browser. This alpha ships the pure-Kotlin policy core and its tests so the
 * contract is fixed before the GeckoView WebExtension bridge is wired in.
 */
enum class ExtensionPermission(val label: String) {
    NETWORK("Network"),
    TABS("Tabs"),
    STORAGE("Storage"),
    COOKIES("Cookies"),
    CLIPBOARD("Clipboard"),
}

data class ExtensionProfile(
    val id: String,
    val name: String,
    val version: String,
    val permissions: Set<ExtensionPermission>,
    val allowedHosts: Set<String>,
    val enabled: Boolean = true,
)

enum class DenialReason(val label: String) {
    UNKNOWN_EXTENSION("Extension is not installed"),
    EXTENSION_DISABLED("Extension is disabled"),
    NETWORK_NOT_GRANTED("Network permission not granted"),
    HOST_NOT_GRANTED("Origin not granted"),
}

sealed interface PolicyDecision {
    data class Allow(val extensionId: String, val host: String) : PolicyDecision
    data class Deny(
        val extensionId: String,
        val host: String,
        val reason: DenialReason,
    ) : PolicyDecision
}

data class AuditEntry(
    val extensionId: String,
    val host: String,
    val allowed: Boolean,
    val reason: DenialReason? = null,
)

class ExtensionPolicyEngine(
    private val profiles: Map<String, ExtensionProfile>,
) {
    private val entries = ArrayDeque<AuditEntry>()

    fun evaluate(extensionId: String, url: String): PolicyDecision {
        val host = hostOf(url)
        val profile = profiles[extensionId]
            ?: return deny(extensionId, host, DenialReason.UNKNOWN_EXTENSION)

        if (!profile.enabled) {
            return deny(extensionId, host, DenialReason.EXTENSION_DISABLED)
        }
        if (ExtensionPermission.NETWORK !in profile.permissions) {
            return deny(extensionId, host, DenialReason.NETWORK_NOT_GRANTED)
        }
        if (!profile.allowedHosts.any { matches(it, host) }) {
            return deny(extensionId, host, DenialReason.HOST_NOT_GRANTED)
        }

        record(AuditEntry(extensionId, host, allowed = true))
        return PolicyDecision.Allow(extensionId, host)
    }

    fun auditLog(): List<AuditEntry> = entries.toList()

    private fun deny(extensionId: String, host: String, reason: DenialReason): PolicyDecision.Deny {
        record(AuditEntry(extensionId, host, allowed = false, reason = reason))
        return PolicyDecision.Deny(extensionId, host, reason)
    }

    private fun record(entry: AuditEntry) {
        entries.addLast(entry)
        while (entries.size > MAX_AUDIT_ENTRIES) entries.removeFirst()
    }

    companion object {
        private const val MAX_AUDIT_ENTRIES = 256

        fun hostOf(url: String): String = runCatching {
            java.net.URI(url).host?.lowercase()
        }.getOrNull().orEmpty()

        /**
         * `*` matches every host; `*.example.com` matches example.com and its subdomains;
         * anything else is an exact host match.
         */
        fun matches(pattern: String, host: String): Boolean {
            if (host.isBlank()) return false
            val normalized = pattern
                .lowercase()
                .removePrefix("http://")
                .removePrefix("https://")
                .substringBefore('/')

            return when {
                normalized == "*" -> true
                normalized.startsWith("*.") -> {
                    val domain = normalized.removePrefix("*.")
                    host == domain || host.endsWith(".$domain")
                }
                else -> host == normalized
            }
        }
    }
}
