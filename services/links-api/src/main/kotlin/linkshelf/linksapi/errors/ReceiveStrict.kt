package linkshelf.linksapi.errors

import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import io.ktor.server.application.ApplicationCall
import io.ktor.server.request.contentType
import io.ktor.server.request.receiveChannel
import io.ktor.utils.io.readRemaining
import kotlinx.io.readByteArray
import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.MissingFieldException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.serializer

/** Request bodies above this size are rejected with 413. */
const val MAX_BODY_BYTES = 64 * 1024

/** The app-wide JSON settings: unknown keys are errors, nulls are written out, defaults are not. */
val StrictJson = Json {
    ignoreUnknownKeys = false
    explicitNulls = true
    encodeDefaults = false
}

/**
 * Reads a JSON request body strictly:
 * content type must be JSON (415), at most [MAX_BODY_BYTES] (413), valid JSON syntax (400),
 * and no unknown or missing fields (422 with `details.field`).
 */
suspend inline fun <reified T : Any> ApplicationCall.receiveStrict(): T = decodeStrict(serializer<T>(), receiveJsonElement())

/** Reads the body as a JSON tree after the content-type, size and syntax checks (used directly by PATCH). */
suspend fun ApplicationCall.receiveJsonElement(): JsonElement {
    if (!request.contentType().match(ContentType.Application.Json)) throw UnsupportedMediaType()
    val text = readBodyLimited()
    return try {
        StrictJson.parseToJsonElement(text)
    } catch (e: SerializationException) {
        throw InvalidJson()
    }
}

/** Reads the raw body, rejecting it once it exceeds [limit] bytes, whatever the Content-Length says. */
suspend fun ApplicationCall.readBodyLimited(limit: Int = MAX_BODY_BYTES): String {
    request.headers[HttpHeaders.ContentLength]?.toLongOrNull()?.let { if (it > limit) throw PayloadTooLarge(limit) }
    val bytes = receiveChannel().readRemaining((limit + 1).toLong()).readByteArray()
    if (bytes.size > limit) throw PayloadTooLarge(limit)
    return bytes.decodeToString()
}

private val unknownKey = Regex("unknown key '([^']+)'")
private val jsonPath = Regex("""path: \$\.([A-Za-z0-9_]+)""")

/** Decodes a JSON tree into [T]; any mismatch becomes a 422 naming the offending field. */
fun <T> decodeStrict(deserializer: DeserializationStrategy<T>, element: JsonElement): T =
    try {
        // Decode from text, not the tree: tree decoding loses the parent name in list paths ("$.0" instead of "$.tags[0]").
        StrictJson.decodeFromString(deserializer, element.toString())
    } catch (e: MissingFieldException) {
        val field = e.missingFields.firstOrNull() ?: "body"
        throw ValidationFailed(field, "Field '$field' is required.")
    } catch (e: SerializationException) {
        val text = e.message.orEmpty()
        unknownKey.find(text)?.let { throw ValidationFailed(it.groupValues[1], "Field '${it.groupValues[1]}' is not allowed.") }
        val field = jsonPath.find(text)?.groupValues?.get(1) ?: "body"
        throw ValidationFailed(field, "Field '$field' has an invalid value.")
    }
