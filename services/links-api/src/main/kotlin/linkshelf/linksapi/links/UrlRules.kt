package linkshelf.linksapi.links

import linkshelf.linksapi.errors.ValidationFailed
import java.net.URI
import java.net.URISyntaxException
import java.util.Locale

/** URL validation and normalization for saved links (docs/prd.md 4.3). */
object UrlRules {
    const val MAX_LENGTH = 2048
    private val ALLOWED_SCHEMES = setOf("http", "https")

    /**
     * Returns the normalized URL: trimmed, scheme and host lowercased, fragment removed;
     * path, query and port unchanged. Throws [ValidationFailed] for field "url" otherwise.
     */
    fun normalize(raw: String): String {
        val uri = try {
            URI(raw.trim())
        } catch (e: URISyntaxException) {
            throw invalid("The url is not a valid URL.")
        }
        val scheme = uri.scheme?.lowercase(Locale.ROOT)
        if (scheme !in ALLOWED_SCHEMES) throw invalid("The url must be an absolute http or https URL.")
        if (uri.host.isNullOrEmpty()) throw invalid("The url must have a host.")
        if (uri.rawUserInfo != null) throw invalid("The url must not contain credentials.")

        val normalized = buildString {
            append(scheme).append("://").append(uri.host.lowercase(Locale.ROOT))
            if (uri.port != -1) append(':').append(uri.port)
            append(uri.rawPath.orEmpty())
            uri.rawQuery?.let { append('?').append(it) }
        }
        if (normalized.length > MAX_LENGTH) throw invalid("The url is longer than $MAX_LENGTH characters.")
        return normalized
    }

    private fun invalid(message: String) = ValidationFailed("url", message)
}
