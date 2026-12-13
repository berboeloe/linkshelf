package linkshelf.linksapi.links

import java.sql.ResultSet
import java.time.OffsetDateTime
import java.util.UUID
import javax.sql.DataSource

/** SQL access to the `links` table. Blocking JDBC: call from Dispatchers.IO. */
class LinkRepository(private val dataSource: DataSource) {

    /** Inserts a link; created_at and updated_at are the same instant, truncated to milliseconds. */
    fun insert(ownerId: UUID, url: String, title: String?, note: String?): Link =
        dataSource.connection.use { c ->
            c.prepareStatement(
                """
                INSERT INTO links (owner_id, url, title, note, created_at, updated_at)
                VALUES (?, ?, ?, ?, date_trunc('milliseconds', now()), date_trunc('milliseconds', now()))
                RETURNING id, owner_id, url, title, note, created_at, updated_at
                """.trimIndent(),
            ).use { st ->
                st.setObject(1, ownerId)
                st.setString(2, url)
                st.setString(3, title)
                st.setString(4, note)
                st.executeQuery().use { rs ->
                    rs.next()
                    rs.toLink()
                }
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
