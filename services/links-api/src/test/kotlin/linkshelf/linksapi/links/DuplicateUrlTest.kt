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
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import linkshelf.linksapi.TestDatabase
import linkshelf.linksapi.module
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

class DuplicateUrlTest {
    private val db = TestDatabase.migrated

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

    private suspend fun HttpResponse.json(): JsonObject = Json.parseToJsonElement(bodyAsText()).jsonObject

    private suspend fun HttpResponse.createdId(): String {
        assertEquals(HttpStatusCode.Created, status, bodyAsText())
        return json()["id"]!!.jsonPrimitive.content
    }

    /** Checks a 409 duplicate_url and returns `details.existing_id`. */
    private suspend fun HttpResponse.duplicateOf(): String {
        assertEquals(HttpStatusCode.Conflict, status, bodyAsText())
        val error = json()["error"]!!.jsonObject
        assertEquals("duplicate_url", error["code"]?.jsonPrimitive?.content)
        return error["details"]!!.jsonObject["existing_id"]!!.jsonPrimitive.content
    }

    private fun countLinks(url: String): Int =
        TestDatabase.queryOne(db, "SELECT count(*) FROM links WHERE url = '$url'") { it.getInt(1) }

    // Scenario: Exact duplicate
    @Test
    fun `saving the same url twice returns 409 with the existing id`() = withApp {
        val firstId = postLink("""{"url": "https://example.com/a"}""").createdId()
        assertEquals(firstId, postLink("""{"url": "https://example.com/a"}""").duplicateOf())
        assertEquals(1, countLinks("https://example.com/a"))
    }

    // Scenario: Variant of an existing URL
    @Test
    fun `a variant that normalizes to the same url returns 409`() = withApp {
        val firstId = postLink("""{"url": "https://example.com/a"}""").createdId()
        assertEquals(firstId, postLink("""{"url": " HTTPS://EXAMPLE.com/a#top"}""").duplicateOf())
    }

    // Scenario: Existing link unchanged
    // (GET /links/:id arrives in LS-007, so the stored row is read with SQL.)
    @Test
    fun `a duplicate save does not change the existing link`() = withApp {
        val firstId = postLink("""{"url": "https://example.com/a", "title": "Original", "note": "first"}""").createdId()
        postLink("""{"url": "https://example.com/a", "title": "Changed", "note": "second"}""").duplicateOf()
        val (title, note) = TestDatabase.queryOne(db, "SELECT title, note FROM links WHERE id = '$firstId'") {
            it.getString(1) to it.getString(2)
        }
        assertEquals("Original", title)
        assertEquals("first", note)
    }

    // Scenario: Trailing slash is a different URL
    @Test
    fun `trailing slash and port make a different url`() = withApp {
        postLink("""{"url": "https://a.com"}""").createdId()
        postLink("""{"url": "https://a.com/"}""").createdId()
        postLink("""{"url": "https://a.com:8443/"}""").createdId()
    }

    // Scenario: Two simultaneous saves (repeated so a lucky ordering cannot hide a race)
    @Test
    fun `two simultaneous saves give one 201 and one 409`() = withApp {
        repeat(20) { round ->
            val url = "https://example.com/race-$round"
            val gate = CompletableDeferred<Unit>()
            val responses = coroutineScope {
                val calls = List(2) {
                    async(Dispatchers.IO) {
                        gate.await() // both requests wait here, then start together
                        postLink("""{"url": "$url"}""")
                    }
                }
                gate.complete(Unit)
                calls.awaitAll()
            }
            val statuses = responses.map { it.status }.sortedBy { it.value }
            assertEquals(listOf(HttpStatusCode.Created, HttpStatusCode.Conflict), statuses, "round $round")
            val createdId = responses.first { it.status == HttpStatusCode.Created }.createdId()
            assertEquals(createdId, responses.first { it.status == HttpStatusCode.Conflict }.duplicateOf(), "round $round")
            assertEquals(1, countLinks(url), "round $round")
        }
    }
}
