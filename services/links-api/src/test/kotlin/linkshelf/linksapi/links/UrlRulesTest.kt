package linkshelf.linksapi.links

import linkshelf.linksapi.errors.ValidationFailed
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class UrlRulesTest {
    private fun assertRejected(raw: String) {
        val e = assertFailsWith<ValidationFailed>("expected '$raw' to be rejected") { UrlRules.normalize(raw) }
        assertEquals("url", e.field)
    }

    /** A URL of exactly [length] characters: "https://example.com/" followed by 'a's. */
    private fun urlOfLength(length: Int): String {
        val prefix = "https://example.com/"
        return prefix + "a".repeat(length - prefix.length)
    }

    // Scenario: Unsupported scheme
    @Test
    fun `ftp scheme is rejected`() = assertRejected("ftp://example.com/file")

    // Scenario: Relative URL
    @Test
    fun `relative URL is rejected`() = assertRejected("/just/a/path")

    // Scenario: Empty host
    @Test
    fun `empty host is rejected`() = assertRejected("https:///path")

    // Scenario: Credentials in URL
    @Test
    fun `credentials are rejected`() = assertRejected("https://user:pass@example.com/")

    @Test
    fun `username without password is rejected`() = assertRejected("https://user@example.com/")

    // Scenario: URL too long
    @Test
    fun `2049 characters is rejected and 2048 is accepted`() {
        assertRejected(urlOfLength(2049))
        val ok = urlOfLength(2048)
        assertEquals(ok, UrlRules.normalize(ok))
    }

    @Test
    fun `length is measured after normalization`() {
        // 2048 characters once the fragment and surrounding spaces are gone.
        val ok = urlOfLength(2048)
        assertEquals(ok, UrlRules.normalize("  $ok#some-fragment  "))
    }

    // design.md risk: java.net.URI rejects unescaped spaces
    @Test
    fun `unescaped space is rejected`() = assertRejected("https://example.com/a b")

    @Test
    fun `blank and non-URL strings are rejected`() {
        assertRejected("")
        assertRejected("   ")
        assertRejected("not a url")
        assertRejected("mailto:someone@example.com")
    }

    // Scenario: Normalized on save
    @Test
    fun `trims, lowercases scheme and host, drops fragment`() {
        assertEquals("https://example.com/a", UrlRules.normalize("  HTTPS://Example.COM/a#frag "))
    }

    // Scenario: Path and query keep their case
    @Test
    fun `path and query keep their case`() {
        assertEquals("https://example.com/Path?Q=1", UrlRules.normalize("https://example.com/Path?Q=1"))
    }

    @Test
    fun `port, trailing slash and percent-encoding are kept`() {
        assertEquals("http://example.com:8080/a/", UrlRules.normalize("http://EXAMPLE.com:8080/a/"))
        assertEquals("https://example.com", UrlRules.normalize("https://example.com"))
        assertEquals("https://example.com/a%20b?x=%2F", UrlRules.normalize("https://example.com/a%20b?x=%2F"))
    }
}
