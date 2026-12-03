package cc.origin.browser.extensions

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExtensionPolicyEngineTest {

    private val profile = ExtensionProfile(
        id = "ublock@origin",
        name = "Origin Blocker",
        version = "1.0",
        permissions = setOf(ExtensionPermission.NETWORK, ExtensionPermission.STORAGE),
        allowedHosts = setOf("*.wikipedia.org", "example.com"),
    )

    private fun engine(vararg profiles: ExtensionProfile) =
        ExtensionPolicyEngine(profiles.associateBy { it.id })

    @Test
    fun allowsAGrantedHost() {
        val decision = engine(profile).evaluate("ublock@origin", "https://en.wikipedia.org/wiki/Web")
        assertTrue(decision is PolicyDecision.Allow)
    }

    @Test
    fun deniesAnUngrantedHost() {
        val decision = engine(profile).evaluate("ublock@origin", "https://tracker.example.net/pixel")
        assertTrue(decision is PolicyDecision.Deny)
        assertEquals(
            DenialReason.HOST_NOT_GRANTED,
            (decision as PolicyDecision.Deny).reason,
        )
    }

    @Test
    fun deniesWhenNetworkPermissionIsMissing() {
        val noNetwork = profile.copy(permissions = setOf(ExtensionPermission.TABS))
        val decision = engine(noNetwork).evaluate("ublock@origin", "https://example.com")
        assertEquals(
            DenialReason.NETWORK_NOT_GRANTED,
            (decision as PolicyDecision.Deny).reason,
        )
    }

    @Test
    fun deniesUnknownAndDisabledExtensions() {
        val unknown = engine().evaluate("ghost@origin", "https://example.com")
        assertEquals(DenialReason.UNKNOWN_EXTENSION, (unknown as PolicyDecision.Deny).reason)

        val disabled = engine(profile.copy(enabled = false))
            .evaluate("ublock@origin", "https://example.com")
        assertEquals(DenialReason.EXTENSION_DISABLED, (disabled as PolicyDecision.Deny).reason)
    }

    @Test
    fun wildcardMatchesSubdomainsButNotSiblings() {
        assertTrue(ExtensionPolicyEngine.matches("*.wikipedia.org", "en.wikipedia.org"))
        assertTrue(ExtensionPolicyEngine.matches("*.wikipedia.org", "wikipedia.org"))
        assertTrue(!ExtensionPolicyEngine.matches("*.wikipedia.org", "evilwikipedia.org"))
        assertTrue(!ExtensionPolicyEngine.matches("*.wikipedia.org", "wikipedia.org.evil.com"))
    }

    @Test
    fun auditTrailIsCompleteAndBounded() {
        val policy = engine(profile)
        repeat(300) { index ->
            policy.evaluate("ublock@origin", "https://example.com/$index")
        }
        assertEquals(256, policy.auditLog().size)
        assertTrue(policy.auditLog().all { it.allowed })
    }
}
