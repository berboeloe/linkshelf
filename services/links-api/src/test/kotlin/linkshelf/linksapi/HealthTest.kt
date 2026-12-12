package linkshelf.linksapi

import io.ktor.client.request.get
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.testApplication
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import linkshelf.linksapi.db.Database
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HealthTest {
    private suspend fun HttpResponse.json(): JsonObject {
        assertTrue(contentType()?.match(ContentType.Application.Json) == true, "content type is JSON")
        return Json.parseToJsonElement(bodyAsText()).jsonObject
    }

    // Scenarios: Health check answers when the app is up (LS-001), Database reachable (LS-002)
    @Test
    fun `GET health returns 200 with status ok and database ok`() = testApplication {
        application { module(TestDatabase.migrated) }

        val response = client.get("/health")

        assertEquals(HttpStatusCode.OK, response.status)
        val body = response.json()
        assertEquals("ok", body["status"]?.jsonPrimitive?.content)
        assertEquals("ok", body["database"]?.jsonPrimitive?.content)
    }

    // Scenario: Database unreachable
    @Test
    fun `GET health returns 503 database_unavailable when the database is stopped`() {
        val own = TestDatabase.startContainer()
        val config = AppConfig(
            port = 0,
            dbUrl = own.jdbcUrl,
            dbUser = own.username,
            dbPassword = own.password,
        )
        val ds = Database.createDataSource(config)

        testApplication {
            application { module(ds) }
            assertEquals(HttpStatusCode.OK, client.get("/health").status)

            own.stop()

            val response = client.get("/health")
            assertEquals(HttpStatusCode.ServiceUnavailable, response.status)
            val error = response.json()["error"]!!.jsonObject
            assertEquals("database_unavailable", error["code"]?.jsonPrimitive?.content)
            assertTrue(error["message"]?.jsonPrimitive?.content.orEmpty().isNotBlank(), "message is present")
        }
    }
}
