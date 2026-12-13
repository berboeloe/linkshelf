package linkshelf.linksapi.errors

import io.ktor.http.HttpStatusCode
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * A failure that maps to one error response (docs/prd.md 4.8). Endpoint code throws these;
 * the StatusPages configuration in [installErrorHandling] turns them into the error body.
 */
sealed class ApiException(
    val status: HttpStatusCode,
    val code: String,
    override val message: String,
    val details: JsonObject? = null,
) : RuntimeException(message)

class NotFound(code: String, message: String) : ApiException(HttpStatusCode.NotFound, code, message)

class Conflict(code: String, message: String, details: JsonObject? = null) :
    ApiException(HttpStatusCode.Conflict, code, message, details)

class ValidationFailed(val field: String, message: String) :
    ApiException(HttpStatusCode.UnprocessableEntity, "validation_failed", message, buildJsonObject { put("field", field) })

class InvalidJson : ApiException(HttpStatusCode.BadRequest, "invalid_json", "The request body is not valid JSON.")

class PayloadTooLarge(limitBytes: Int) :
    ApiException(HttpStatusCode.PayloadTooLarge, "payload_too_large", "The request body is larger than ${limitBytes / 1024} KB.")

class UnsupportedMediaType :
    ApiException(HttpStatusCode.UnsupportedMediaType, "unsupported_media_type", "The request body must be application/json.")
