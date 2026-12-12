package linkshelf.linksapi

import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.routing
import io.ktor.server.testing.ApplicationTestBuilder
import io.ktor.server.testing.testApplication
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import linkshelf.linksapi.errors.receiveStrict
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

@Serializable
data class EchoRequest(val url: String, val title: String? = null)

class ErrorHandlingTest {
    /** The real module plus test-only routes: a JSON echo endpoint and one that crashes. */
    private fun withApp(block: suspend ApplicationTestBuilder.() -> Unit) = testApplication {
        application {
            module(TestDatabase.migrated)
            routing {
                post("/test/echo") { call.respond(call.receiveStrict<EchoRequest>()) }
                get("/test/boom") { throw IllegalStateException("kaboom: secret internal detail") }
            }
        }
        block()
    }

    /** Spec: Uniform error body. Returns the `error` object after checking the shape. */
    private suspend fun HttpResponse.assertError(status: HttpStatusCode, code: String): JsonObject {
        assertEquals(status, this.status)
        assertTrue(contentType()?.match(ContentType.Application.Json) == true, "error content type is JSON")
        val error = Json.parseToJsonElement(bodyAsText()).jsonObject["error"]?.jsonObject
            ?: error("body has no error object: ${bodyAsText()}")
        assertEquals(code, error["code"]?.jsonPrimitive?.content)
        assertTrue(error["message"]?.jsonPrimitive?.content.orEmpty().isNotBlank(), "message is present")
        return error
    }

    private suspend fun ApplicationTestBuilder.postJson(body: String, type: ContentType = ContentType.Application.Json) =
        client.post("/test/echo") {
            contentType(type)
            setBody(body)
        }

    // Scenario: Unknown path
    @Test
    fun `unknown path returns 404 route_not_found`() = withApp {
        client.get("/does-not-exist").assertError(HttpStatusCode.NotFound, "route_not_found")
    }

    // Scenario: Unsupported method on a known path
    @Test
    fun `PUT health returns 405 method_not_allowed`() = withApp {
        client.put("/health").assertError(HttpStatusCode.MethodNotAllowed, "method_not_allowed")
    }

    // Scenario: Broken JSON body
    @Test
    fun `malformed JSON returns 400 invalid_json`() = withApp {
        postJson("""{"url": """).assertError(HttpStatusCode.BadRequest, "invalid_json")
    }

    // Scenario: Extra field in body
    @Test
    fun `unknown field returns 422 validation_failed naming the field`() = withApp {
        val error = postJson("""{"url": "https://example.com", "foo": 1}""")
            .assertError(HttpStatusCode.UnprocessableEntity, "validation_failed")
        assertEquals("foo", error["details"]?.jsonObject?.get("field")?.jsonPrimitive?.content)
    }

    // Scenario: Oversized body
    @Test
    fun `body over 64 KB returns 413 payload_too_large`() = withApp {
        val big = """{"url": "https://example.com", "title": "${"x".repeat(65 * 1024)}"}"""
        postJson(big).assertError(HttpStatusCode.PayloadTooLarge, "payload_too_large")
    }

    // Scenario: Plain-text body
    @Test
    fun `non-JSON content type returns 415 unsupported_media_type`() = withApp {
        postJson("hello", ContentType.Text.Plain).assertError(HttpStatusCode.UnsupportedMediaType, "unsupported_media_type")
    }

    // Scenario: Handler throws
    @Test
    fun `unexpected exception returns 500 internal_error without details`() = withApp {
        val response = client.get("/test/boom")
        response.assertError(HttpStatusCode.InternalServerError, "internal_error")
        val text = response.bodyAsText()
        assertFalse("IllegalStateException" in text, "no exception class in body: $text")
        assertFalse("kaboom" in text || "secret" in text, "no exception message in body: $text")
        assertFalse("\tat " in text || ".kt:" in text, "no stack trace in body: $text")
    }

    // Sanity: a valid body still works through receiveStrict
    @Test
    fun `valid JSON body is accepted`() = withApp {
        val response = postJson("""{"url": "https://example.com"}""")
        assertEquals(HttpStatusCode.OK, response.status)
        assertEquals("https://example.com", Json.parseToJsonElement(response.bodyAsText()).jsonObject["url"]?.jsonPrimitive?.content)
    }
}
