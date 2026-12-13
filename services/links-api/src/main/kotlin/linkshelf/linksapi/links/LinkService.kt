package linkshelf.linksapi.links

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import linkshelf.linksapi.db.DefaultUser
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import linkshelf.linksapi.errors.Conflict
import linkshelf.linksapi.errors.ValidationFailed
import linkshelf.linksapi.tags.Tag
import java.util.UUID

/** Link rules (docs/prd.md 4.1 to 4.3) between the HTTP routes and the repository. */
class LinkService(private val repository: LinkRepository) {

    /** R1 has no authentication: every link belongs to the seeded default user. */
    private val currentOwner: UUID = DefaultUser.ID

    /** Validates everything first (so invalid input never reaches the database), then saves. */
    suspend fun create(request: CreateLinkRequest): LinkWithTags {
        val url = UrlRules.normalize(request.url ?: throw ValidationFailed("url", "The url is required."))
        val title = cleanText(request.title, "title", MAX_TITLE)
        val note = cleanText(request.note, "note", MAX_NOTE)
        val tags = Tag.parseAll(request.tags.orEmpty())
        return withContext(Dispatchers.IO) { insertOrConflict(url, title, note, tags) }
    }

    /**
     * Inserts, or throws 409 duplicate_url with the existing id. If the existing link is deleted
     * between the failed insert and the lookup, the insert is tried once more.
     */
    private fun insertOrConflict(url: String, title: String?, note: String?, tags: List<Tag>): LinkWithTags {
        repeat(2) {
            repository.insertIfAbsent(currentOwner, url, title, note, tags)?.let { return it }
            repository.findIdByUrl(currentOwner, url)?.let { existingId ->
                throw Conflict(
                    "duplicate_url",
                    "A link with this url already exists.",
                    buildJsonObject { put("existing_id", existingId.toString()) },
                )
            }
        }
        error("Insert of $url conflicted twice but no existing link was found")
    }

    companion object {
        const val MAX_TITLE = 500
        const val MAX_NOTE = 10_000

        /** Trims; empty becomes null; longer than [max] after trimming is a 422 for [field]. */
        fun cleanText(value: String?, field: String, max: Int): String? {
            val trimmed = value?.trim()?.takeIf { it.isNotEmpty() } ?: return null
            if (trimmed.length > max) throw ValidationFailed(field, "The $field is longer than $max characters.")
            return trimmed
        }
    }
}
