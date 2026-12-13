package linkshelf.linksapi

import ch.qos.logback.classic.Logger
import ch.qos.logback.classic.spi.ILoggingEvent
import ch.qos.logback.core.read.ListAppender
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.server.testing.testApplication
import org.slf4j.LoggerFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RequestTracingTest {
    // Scenario: Client-supplied request id is echoed
    @Test
    fun `client request id is echoed`() = testApplication {
        application { module(TestDatabase.migrated) }

        val response = client.get("/health") { header("X-Request-Id", "abc-123") }

        assertEquals("abc-123", response.headers["X-Request-Id"])
    }

    // Scenario: Request id is generated
    @Test
    fun `missing request id is generated`() = testApplication {
        application { module(TestDatabase.migrated) }

        val response = client.get("/health")

        assertFalse(response.headers["X-Request-Id"].isNullOrBlank(), "X-Request-Id is set")
    }

    // Scenario: Request is logged
    @Test
    fun `one log line per request with method, path, status and request id`() {
        val logger = LoggerFactory.getLogger(REQUEST_LOGGER) as Logger
        val appender = ListAppender<ILoggingEvent>().apply { start() }
        logger.addAppender(appender)
        try {
            testApplication {
                application { module(TestDatabase.migrated) }
                client.get("/health") { header("X-Request-Id", "abc-123") }
            }
        } finally {
            logger.detachAppender(appender)
        }

        val lines = appender.list.filter { it.mdcPropertyMap["request_id"] == "abc-123" }
        assertEquals(1, lines.size, "exactly one request log line: ${appender.list.map { it.formattedMessage }}")
        val line = lines.single()
        val text = line.formattedMessage + " " + line.mdcPropertyMap
        listOf("GET", "/health", "200", "abc-123").forEach { assertTrue(it in text, "'$it' in log line: $text") }
    }
}
