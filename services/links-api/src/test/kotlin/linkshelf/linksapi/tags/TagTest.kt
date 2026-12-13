package linkshelf.linksapi.tags

import linkshelf.linksapi.errors.ValidationFailed
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class TagTest {
    private fun assertRejected(raw: String) {
        val e = assertFailsWith<ValidationFailed>("expected '$raw' to be rejected") { Tag.parse(raw) }
        assertEquals("tags", e.field)
    }

    // Scenario: Mixed case and spaces
    @Test
    fun `trims and lowercases`() {
        assertEquals("rust", Tag.parse(" Rust ").value)
        assertEquals("a_b-9", Tag.parse("A_B-9").value)
    }

    // Scenario: Tag with a space
    @Test
    fun `inner space is rejected`() = assertRejected("machine learning")

    // Scenario: Empty tag
    @Test
    fun `empty and blank are rejected`() {
        assertRejected("")
        assertRejected("  ")
    }

    // Scenario: Tag too long
    @Test
    fun `51 characters is rejected and 50 is accepted`() {
        assertRejected("a".repeat(51))
        assertEquals("a".repeat(50), Tag.parse("a".repeat(50)).value)
        assertEquals("a".repeat(50), Tag.parse("  " + "A".repeat(50) + " ").value)
    }

    // Scenario: Non-ASCII letters
    @Test
    fun `non-ASCII letters are rejected`() {
        assertRejected("café")
        assertRejected("ÄBC") // lowercases to non-ASCII
    }

    @Test
    fun `other punctuation is rejected`() {
        assertRejected("c++")
        assertRejected("a.b")
        assertRejected("#tag")
    }

    // Scenario: Duplicates merged + Sorted output
    @Test
    fun `parseAll merges duplicates and sorts`() {
        assertEquals(listOf("go", "rust"), Tag.parseAll(listOf("Rust ", "rust", "go")).map { it.value })
        assertEquals(listOf("alpha", "mid", "zeta"), Tag.parseAll(listOf("zeta", "alpha", "mid")).map { it.value })
        assertEquals(listOf("a-b", "a_b", "ab"), Tag.parseAll(listOf("ab", "a_b", "a-b")).map { it.value }) // byte order
        assertEquals(emptyList(), Tag.parseAll(emptyList()))
    }

    // Scenario: Too many tags on save / Limit counts distinct tags
    @Test
    fun `parseAll allows 20 distinct tags and rejects 21`() {
        val twenty = (1..20).map { "t$it" }
        assertEquals(20, Tag.parseAll(twenty + "T1").size)
        val e = assertFailsWith<ValidationFailed> { Tag.parseAll(twenty + "t21") }
        assertEquals("tags", e.field)
    }
}
