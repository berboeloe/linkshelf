package linkshelf.linksapi

import linkshelf.linksapi.TestDatabase.execute
import linkshelf.linksapi.TestDatabase.queryOne
import linkshelf.linksapi.db.DefaultUser
import org.postgresql.util.PSQLException
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SchemaTest {
    private val ds = TestDatabase.migrated

    @BeforeTest
    fun clean() = execute(ds, "TRUNCATE links CASCADE")

    private fun insertLink(url: String): String =
        queryOne(ds, "INSERT INTO links (owner_id, url, created_at, updated_at) VALUES ('${DefaultUser.ID}', '$url', now(), now()) RETURNING id") {
            it.getString(1)
        }

    @Test
    fun `links get a generated UUIDv7 id`() {
        val id = insertLink("https://example.com/id")
        assertEquals('7', id[14], "version nibble of $id")
    }

    @Test
    fun `an owner cannot hold the same url twice`() {
        insertLink("https://example.com/dup")

        val error = assertFailsWith<PSQLException> { insertLink("https://example.com/dup") }

        assertEquals("23505", error.sqlState, "unique violation")
    }

    @Test
    fun `deleting a link deletes its tags`() {
        val id = insertLink("https://example.com/tags")
        execute(ds, "INSERT INTO link_tags (link_id, tag) VALUES ('$id', 'rust'), ('$id', 'go')")

        execute(ds, "DELETE FROM links WHERE id = '$id'")

        assertEquals(0, queryOne(ds, "SELECT count(*) FROM link_tags") { it.getInt(1) })
    }
}
