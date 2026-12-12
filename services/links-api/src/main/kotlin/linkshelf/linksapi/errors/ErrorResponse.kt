package linkshelf.linksapi.errors

import kotlinx.serialization.Serializable

/** The error body every 4xx/5xx response uses (docs/prd.md 4.8). LS-003 builds the central mapping on top. */
@Serializable
data class ErrorResponse(val error: ErrorBody) {
    constructor(code: String, message: String) : this(ErrorBody(code, message))
}

@Serializable
data class ErrorBody(val code: String, val message: String)
