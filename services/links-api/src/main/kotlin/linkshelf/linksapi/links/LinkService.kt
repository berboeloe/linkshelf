package linkshelf.linksapi.links

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import linkshelf.linksapi.db.DefaultUser
import linkshelf.linksapi.errors.ValidationFailed
import java.util.UUID

/** Link rules (docs/prd.md 4.1 to 4.3) between the HTTP routes and the repository. */
class LinkService(private val repository: LinkRepository) {

    /** R1 has no authentication: every link belongs to the seeded default user. */
    private val currentOwner: UUID = DefaultUser.ID

    suspend fun create(request: CreateLinkRequest): Link {
        val url = UrlRules.normalize(request.url ?: throw ValidationFailed("url", "The url is required."))
        val title = cleanText(request.title, "title", MAX_TITLE)
        val note = cleanText(request.note, "note", MAX_NOTE)
        return withContext(Dispatchers.IO) { repository.insert(currentOwner, url, title, note) }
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
