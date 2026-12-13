package linkshelf.linksapi.links

import java.sql.ResultSet
import java.time.OffsetDateTime
import java.util.UUID
import javax.sql.DataSource

/** SQL access to the `links` table. Blocking JDBC: call from Dispatchers.IO. */
class LinkRepository(private val dataSource: DataSource) {

    /**
     * Inserts a link unless the owner already has this URL; created_at and updated_at are the same
     * instant, truncated to milliseconds. Returns null when the URL already exists for the owner.
     * The unique constraint decides, so two concurrent inserts can never both succeed.
     */
    fun insertIfAbsent(ownerId: UUID, url: String, title: String?, note: String?): Link? =
        dataSource.connection.use { c ->
            c.prepareStatement(
                """
                INSERT INTO links (owner_id, url, title, note, created_at, updated_at)
                VALUES (?, ?, ?, ?, date_trunc('milliseconds', now()), date_trunc('milliseconds', now()))
                ON CONFLICT (owner_id, url) DO NOTHING
                RETURNING id, owner_id, url, title, note, created_at, updated_at
                """.trimIndent(),
            ).use { st ->
                st.setObject(1, ownerId)
                st.setString(2, url)
                st.setString(3, title)
                st.setString(4, note)
                st.executeQuery().use { rs -> if (rs.next()) rs.toLink() else null }
            }
        }

    /** The id of the owner's link with exactly this (normalized) URL, if any. */
    fun findIdByUrl(ownerId: UUID, url: String): UUID? =
        dataSource.connection.use { c ->
            c.prepareStatement("SELECT id FROM links WHERE owner_id = ? AND url = ?").use { st ->
                st.setObject(1, ownerId)
                st.setString(2, url)
                st.executeQuery().use { rs -> if (rs.next()) rs.getObject(1, UUID::class.java) else null }
            }
        }

    private fun ResultSet.toLink() = Link(
        id = getObject("id", UUID::class.java),
        ownerId = getObject("owner_id", UUID::class.java),
        url = getString("url"),
        title = getString("title"),
        note = getString("note"),
        createdAt = getObject("created_at", OffsetDateTime::class.java).toInstant(),
        updatedAt = getObject("updated_at", OffsetDateTime::class.java).toInstant(),
    )
}
