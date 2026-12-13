package linkshelf.linksapi.links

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
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import linkshelf.linksapi.TestDatabase
import linkshelf.linksapi.db.DefaultUser
import linkshelf.linksapi.module
import java.util.UUID
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CreateLinkTest {
    private val db = TestDatabase.migrated

    /** Each test starts with no links, so URLs from other tests never collide. */
    @BeforeTest
    fun clearLinks() = TestDatabase.execute(db, "DELETE FROM links")

    private fun withApp(block: suspend ApplicationTestBuilder.() -> Unit) = testApplication {
        application { module(db) }
        block()
    }

    private suspend fun ApplicationTestBuilder.postLink(body: String): HttpResponse =
        client.post("/links") {
            contentType(ContentType.Application.Json)
            setBody(body)
        }

    private suspend fun ApplicationTestBuilder.postLink(body: JsonObject) = postLink(body.toString())

    private suspend fun HttpResponse.json(): JsonObject = Json.parseToJsonElement(bodyAsText()).jsonObject

    private suspend fun HttpResponse.assertCreated(): JsonObject {
        assertEquals(HttpStatusCode.Created, status, bodyAsText())
        return json()
    }

    /** Checks a 422 validation_failed and, when given, the field it names. */
    private suspend fun HttpResponse.assertInvalid(field: String? = null) {
        assertEquals(HttpStatusCode.UnprocessableEntity, status, bodyAsText())
        val error = json()["error"]!!.jsonObject
        assertEquals("validation_failed", error["code"]?.jsonPrimitive?.content)
        if (field != null) assertEquals(field, error["details"]?.jsonObject?.get("field")?.jsonPrimitive?.content)
    }

    private fun JsonObject.str(key: String) = this[key]?.jsonPrimitive?.content

    // Scenario: Minimal valid save
    @Test
    fun `minimal valid save returns 201 with the stored link`() = withApp {
        val link = postLink("""{"url": "https://example.com/a"}""").assertCreated()

        UUID.fromString(link.str("id")) // throws if not a UUID
        assertEquals("https://example.com/a", link.str("url"))
        assertEquals(JsonNull, link["title"])
        assertEquals(JsonNull, link["note"])
        assertEquals(JsonArray(emptyList()), link["tags"])
        assertEquals(link.str("created_at"), link.str("updated_at"))
        assertEquals(setOf("id", "url", "title", "note", "tags", "created_at", "updated_at"), link.keys)
    }

    // Scenario: Save with title and note
    @Test
    fun `title is trimmed and note is kept`() = withApp {
        val link = postLink("""{"url": "https://example.com/b", "title": " Hello ", "note": "read later"}""").assertCreated()
        assertEquals("Hello", link.str("title"))
        assertEquals("read later", link.str("note"))
    }

    // Scenario: Timestamp shape
    @Test
    fun `created_at is RFC 3339 UTC with milliseconds`() = withApp {
        val link = postLink("""{"url": "https://example.com/t"}""").assertCreated()
        val pattern = Regex("""\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}\.\d{3}Z""")
        assertTrue(pattern.matches(link.str("created_at")!!), "created_at was ${link.str("created_at")}")
        assertTrue(pattern.matches(link.str("updated_at")!!), "updated_at was ${link.str("updated_at")}")
    }

    // Scenario: Default user owns the link
    @Test
    fun `default user owns the link and the response has no owner`() = withApp {
        val link = postLink("""{"url": "https://example.com/o"}""").assertCreated()
        val owner = TestDatabase.queryOne(db, "SELECT owner_id FROM links WHERE id = '${link.str("id")}'") { it.getObject(1) }
        assertEquals(DefaultUser.ID, owner)
        assertFalse(link.keys.any { it.startsWith("owner") }, "no owner field in ${link.keys}")
    }

    // Scenario: Missing url
    @Test
    fun `missing url returns 422 for url`() = withApp {
        postLink("{}").assertInvalid("url")
    }

    @Test
    fun `null url returns 422 for url`() = withApp {
        postLink("""{"url": null}""").assertInvalid("url")
    }

    // Scenario: Unsupported scheme
    @Test
    fun `ftp url returns 422 for url`() = withApp {
        postLink("""{"url": "ftp://example.com/file"}""").assertInvalid("url")
    }

    // Scenario: Relative URL
    @Test
    fun `relative url returns 422`() = withApp {
        postLink("""{"url": "/just/a/path"}""").assertInvalid("url")
    }

    // Scenario: Empty host
    @Test
    fun `empty host returns 422`() = withApp {
        postLink("""{"url": "https:///path"}""").assertInvalid("url")
    }

    // Scenario: Credentials in URL
    @Test
    fun `credentials in url return 422`() = withApp {
        postLink("""{"url": "https://user:pass@example.com/"}""").assertInvalid("url")
    }

    // Scenario: URL too long
    @Test
    fun `2049-character url returns 422 and 2048 is accepted`() = withApp {
        val prefix = "https://example.com/"
        postLink(buildJsonObject { put("url", prefix + "a".repeat(2049 - prefix.length)) }).assertInvalid("url")
        val ok = prefix + "b".repeat(2048 - prefix.length)
        assertEquals(ok, postLink(buildJsonObject { put("url", ok) }).assertCreated().str("url"))
    }

    // Scenario: Normalized on save
    @Test
    fun `url is normalized before it is stored and returned`() = withApp {
        val link = postLink("""{"url": "  HTTPS://Example.COM/a#frag "}""").assertCreated()
        assertEquals("https://example.com/a", link.str("url"))
        val stored = TestDatabase.queryOne(db, "SELECT url FROM links WHERE id = '${link.str("id")}'") { it.getString(1) }
        assertEquals("https://example.com/a", stored)
    }

    // Scenario: Path and query keep their case
    @Test
    fun `path and query keep their case`() = withApp {
        val link = postLink("""{"url": "https://example.com/Path?Q=1"}""").assertCreated()
        assertEquals("https://example.com/Path?Q=1", link.str("url"))
    }

    // Scenario: Empty title stored as null
    @Test
    fun `whitespace-only title and note are stored as null`() = withApp {
        val link = postLink("""{"url": "https://example.com/c", "title": "   ", "note": " "}""").assertCreated()
        assertEquals(JsonNull, link["title"])
        assertEquals(JsonNull, link["note"])
    }

    // Scenario: Title too long
    @Test
    fun `501-character title returns 422 for title and 500 is accepted`() = withApp {
        postLink(buildJsonObject { put("url", "https://example.com/t1"); put("title", "x".repeat(501)) }).assertInvalid("title")
        // Length counts after trimming.
        postLink(buildJsonObject { put("url", "https://example.com/t2"); put("title", " " + "x".repeat(500) + " ") }).assertCreated()
    }

    // Scenario: Note too long
    @Test
    fun `10001-character note returns 422 for note and 10000 is accepted`() = withApp {
        postLink(buildJsonObject { put("url", "https://example.com/n1"); put("note", "x".repeat(10_001)) }).assertInvalid("note")
        postLink(buildJsonObject { put("url", "https://example.com/n2"); put("note", "x".repeat(10_000)) }).assertCreated()
    }

    // Task 2.3: unknown fields are rejected (LS-003)
    @Test
    fun `unknown field returns 422 naming the field`() = withApp {
        postLink("""{"url": "https://example.com/u", "foo": 1}""").assertInvalid("foo")
    }

    @Test
    fun `wrong type for url returns 422 for url`() = withApp {
        postLink("""{"url": 42}""").assertInvalid("url")
    }
}
