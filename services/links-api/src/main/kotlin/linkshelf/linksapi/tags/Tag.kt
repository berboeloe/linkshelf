package linkshelf.linksapi.tags

import linkshelf.linksapi.errors.ValidationFailed
import java.util.Locale

/**
 * A normalized, valid tag (docs/prd.md 4.4). The constructor is private, so the only way to get a
 * Tag is [parse]: code that takes a Tag can rely on it being trimmed, lowercase and well-formed.
 */
@JvmInline
value class Tag private constructor(val value: String) {
    companion object {
        const val MAX_LENGTH = 50
        const val MAX_PER_LINK = 20
        private val FORMAT = Regex("^[a-z0-9_-]{1,$MAX_LENGTH}$")

        /** Trims and lowercases, then checks the format; throws 422 for field "tags". */
        fun parse(raw: String): Tag {
            val normalized = raw.trim().lowercase(Locale.ROOT)
            if (!FORMAT.matches(normalized)) {
                throw ValidationFailed(
                    "tags",
                    "Each tag must be 1 to $MAX_LENGTH characters of a-z, 0-9, '_' or '-'.",
                )
            }
            return Tag(normalized)
        }

        /** Parses every tag, merges duplicates, sorts by plain character order and enforces the per-link limit. */
        fun parseAll(raw: List<String>): List<Tag> {
            val distinct = raw.map { parse(it).value }.toSortedSet()
            if (distinct.size > MAX_PER_LINK) {
                throw ValidationFailed("tags", "A link can have at most $MAX_PER_LINK tags.")
            }
            return distinct.map(::Tag)
        }
    }
}
