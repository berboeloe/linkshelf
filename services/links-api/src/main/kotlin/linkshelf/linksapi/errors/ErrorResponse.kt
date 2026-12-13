package linkshelf.linksapi.errors

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

/** The error body every 4xx/5xx response uses (docs/prd.md 4.8). `details` is left out when null. */
@Serializable
data class ErrorResponse(val error: ErrorBody) {
    constructor(code: String, message: String, details: JsonObject? = null) : this(ErrorBody(code, message, details))
}

@Serializable
data class ErrorBody(val code: String, val message: String, val details: JsonObject? = null)
