package linkshelf.linksapi.tags

import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import linkshelf.linksapi.TestDatabase
import linkshelf.linksapi.module
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class TagsOnCreateTest {
    private val db = TestDatabase.migrated

    @BeforeTest
    fun clearLinks() = TestDatabase.execute(db, "DELETE FROM links") // link_tags rows go with them (cascade)

    private fun withApp(block: suspend ApplicationTestBuilder.() -> Unit) = testApplication {
        application { module(db) }
        block()
    }

    private suspend fun ApplicationTestBuilder.save(url: String, tags: List<String>? = null): HttpResponse =
        client.post("/links") {
            contentType(ContentType.Application.Json)
            setBody(
                buildJsonObject {
                    put("url", url)
                    if (tags != null) putJsonArray("tags") { tags.forEach { add(it) } }
                }.toString(),
            )
        }

    private suspend fun HttpResponse.json(): JsonObject = Json.parseToJsonElement(bodyAsText()).jsonObject

    /** Asserts 201 and returns the response's tags. */
    private suspend fun HttpResponse.createdTags(): List<String> {
        assertEquals(HttpStatusCode.Created, status, bodyAsText())
        return json()["tags"]!!.jsonArray.map { it.jsonPrimitive.content }
    }

    private suspend fun HttpResponse.assertInvalidTags() {
        assertEquals(HttpStatusCode.UnprocessableEntity, status, bodyAsText())
        val error = json()["error"]!!.jsonObject
        assertEquals("validation_failed", error["code"]?.jsonPrimitive?.content)
        assertEquals("tags", error["details"]?.jsonObject?.get("field")?.jsonPrimitive?.content)
    }

    private fun linkCount(): Int = TestDatabase.queryOne(db, "SELECT count(*) FROM links") { it.getInt(1) }

    private fun storedTags(url: String): List<String> =
        db.connection.use { c ->
            c.prepareStatement(
                "SELECT t.tag FROM link_tags t JOIN links l ON l.id = t.link_id WHERE l.url = ? ORDER BY t.tag COLLATE \"C\"",
            ).use { st ->
                st.setString(1, url)
                st.executeQuery().use { rs -> buildList { while (rs.next()) add(rs.getString(1)) } }
            }
        }

    // Scenario: Mixed case and spaces
    @Test
    fun `tags are trimmed and lowercased`() = withApp {
        assertEquals(listOf("rust"), save("https://example.com/1", listOf(" Rust ")).createdTags())
        assertEquals(listOf("rust"), storedTags("https://example.com/1"))
    }

    // Scenario: Tag with a space
    @Test
    fun `tag with a space returns 422 and creates no link`() = withApp {
        save("https://example.com/2", listOf("machine learning")).assertInvalidTags()
        assertEquals(0, linkCount())
    }

    // Scenario: Empty tag
    @Test
    fun `blank tag returns 422`() = withApp {
        save("https://example.com/3", listOf("  ")).assertInvalidTags()
        assertEquals(0, linkCount())
    }

    // Scenario: Tag too long
    @Test
    fun `51-character tag returns 422 and 50 is accepted`() = withApp {
        save("https://example.com/4", listOf("a".repeat(51))).assertInvalidTags()
        assertEquals(listOf("a".repeat(50)), save("https://example.com/5", listOf("a".repeat(50))).createdTags())
    }

    // Scenario: Non-ASCII letters
    @Test
    fun `non-ASCII tag returns 422`() = withApp {
        save("https://example.com/6", listOf("café")).assertInvalidTags()
        assertEquals(0, linkCount())
    }

    // Scenario: Duplicates merged
    @Test
    fun `duplicate tags are merged`() = withApp {
        assertEquals(listOf("go", "rust"), save("https://example.com/7", listOf("Rust ", "rust", "go")).createdTags())
        assertEquals(listOf("go", "rust"), storedTags("https://example.com/7"))
    }

    // Scenario: No tags given
    @Test
    fun `no tags gives an empty list`() = withApp {
        assertEquals(emptyList(), save("https://example.com/8").createdTags())
        assertEquals(emptyList(), save("https://example.com/9", emptyList()).createdTags())
    }

    // Scenario: Too many tags on save
    @Test
    fun `21 distinct tags returns 422 and creates no link`() = withApp {
        save("https://example.com/10", (1..21).map { "t$it" }).assertInvalidTags()
        assertEquals(0, linkCount())
    }

    // Scenario: Limit counts distinct tags
    @Test
    fun `20 distinct tags plus a duplicate is accepted`() = withApp {
        val tags = (1..20).map { "t$it" } + "T1"
        assertEquals(20, save("https://example.com/11", tags).createdTags().size)
        assertEquals(20, storedTags("https://example.com/11").size)
    }

    // Scenario: Sorted output
    @Test
    fun `tags come back sorted`() = withApp {
        assertEquals(listOf("alpha", "mid", "zeta"), save("https://example.com/12", listOf("zeta", "alpha", "mid")).createdTags())
        // Byte order: '-' (0x2D) < '0'-'9' < '_' (0x5F) < 'a'-'z'
        assertEquals(listOf("a-b", "a1", "a_b", "ab"), save("https://example.com/13", listOf("ab", "a_b", "a1", "a-b")).createdTags())
    }

    // design.md: a duplicate URL (LS-005) writes no tags
    @Test
    fun `duplicate url does not change the existing link's tags`() = withApp {
        save("https://example.com/14", listOf("first")).createdTags()
        assertEquals(HttpStatusCode.Conflict, save("https://example.com/14", listOf("second", "third")).status)
        assertEquals(listOf("first"), storedTags("https://example.com/14"))
    }

    @Test
    fun `null tags list or null element returns 422`() = withApp {
        val nullList = client.post("/links") { contentType(ContentType.Application.Json); setBody("""{"url": "https://example.com/15", "tags": null}""") }
        assertEquals(HttpStatusCode.Created, nullList.status, nullList.bodyAsText()) // null means "no tags", like omitting it
        val nullItem = client.post("/links") { contentType(ContentType.Application.Json); setBody("""{"url": "https://example.com/16", "tags": [null]}""") }
        nullItem.assertInvalidTags()
    }
}
