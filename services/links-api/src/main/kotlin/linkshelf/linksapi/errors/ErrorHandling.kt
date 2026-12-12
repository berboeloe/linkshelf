package linkshelf.linksapi.errors

import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.createApplicationPlugin
import io.ktor.server.application.install
import io.ktor.server.application.log
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.request.httpMethod
import io.ktor.server.request.path
import io.ktor.server.response.respond

/**
 * Installs the mapping from failures to the uniform error body, plus the global body-size check.
 * StatusPages is Ktor's plugin for turning exceptions and bare status codes into responses.
 */
fun Application.installErrorHandling() {
    install(StatusPages) {
        exception<ApiException> { call, e ->
            call.respond(e.status, ErrorResponse(e.code, e.message, e.details))
        }
        exception<Throwable> { call, e ->
            call.application.log.error("Unhandled exception for ${call.request.httpMethod.value} ${call.request.path()}", e)
            call.respond(HttpStatusCode.InternalServerError, ErrorResponse("internal_error", "An unexpected error occurred."))
        }
        // Bare 404/405 from routing (no route, or wrong method on a known path).
        status(HttpStatusCode.NotFound) { call, status ->
            call.respond(status, ErrorResponse("route_not_found", "No route for ${call.request.httpMethod.value} ${call.request.path()}."))
        }
        status(HttpStatusCode.MethodNotAllowed) { call, status ->
            call.respond(status, ErrorResponse("method_not_allowed", "${call.request.httpMethod.value} is not allowed on ${call.request.path()}."))
        }
    }
    install(BodySizeLimit)
}

/** Rejects any request whose declared Content-Length exceeds [MAX_BODY_BYTES], before routing. */
private val BodySizeLimit = createApplicationPlugin("BodySizeLimit") {
    onCall { call ->
        val length = call.request.headers[HttpHeaders.ContentLength]?.toLongOrNull() ?: return@onCall
        if (length > MAX_BODY_BYTES) throw PayloadTooLarge(MAX_BODY_BYTES)
    }
}
