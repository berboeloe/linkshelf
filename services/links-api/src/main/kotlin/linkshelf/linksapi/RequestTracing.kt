package linkshelf.linksapi

import io.ktor.http.HttpHeaders
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.callid.CallId
import io.ktor.server.plugins.callid.callIdMdc
import io.ktor.server.plugins.calllogging.CallLogging
import io.ktor.server.plugins.calllogging.processingTimeMillis
import io.ktor.server.request.header
import io.ktor.server.request.httpMethod
import io.ktor.server.request.path
import org.slf4j.LoggerFactory
import org.slf4j.event.Level
import java.util.UUID

private val validRequestId = Regex("[A-Za-z0-9._-]{1,128}")

/**
 * Request ids and one log line per request.
 * CallId takes `X-Request-Id` from the client when it is valid, otherwise generates a UUID,
 * and echoes it in the response. CallLogging writes the request line with the id in the MDC.
 */
fun Application.installRequestTracing() {
    install(CallId) {
        retrieve { call -> call.request.header(HttpHeaders.XRequestId)?.takeIf { validRequestId.matches(it) } }
        generate { UUID.randomUUID().toString() }
        replyToHeader(HttpHeaders.XRequestId)
    }
    install(CallLogging) {
        logger = LoggerFactory.getLogger(REQUEST_LOGGER)
        level = Level.INFO
        callIdMdc("request_id")
        mdc("method") { it.request.httpMethod.value }
        mdc("path") { it.request.path() }
        mdc("status") { it.response.status()?.value?.toString() }
        format { call ->
            "${call.request.httpMethod.value} ${call.request.path()} ${call.response.status()?.value} ${call.processingTimeMillis()}ms"
        }
    }
}
