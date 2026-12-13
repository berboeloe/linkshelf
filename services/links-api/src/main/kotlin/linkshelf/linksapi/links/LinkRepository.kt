package linkshelf.linksapi.links

import linkshelf.linksapi.tags.Tag
import java.sql.ResultSet
import java.time.OffsetDateTime
import java.util.UUID
import javax.sql.DataSource

/** SQL access to the `links` table. Blocking JDBC: call from Dispatchers.IO. */
class LinkRepository(private val dataSource: DataSource) {

    /**
     * Inserts a link and its tags in one transaction, unless the owner already has this URL.
     * created_at and updated_at are the same instant, truncated to milliseconds.
     * Returns null (and writes nothing) when the URL already exists for the owner.
     * The unique constraint decides, so two concurrent inserts can never both succeed.
     */
    fun insertIfAbsent(ownerId: UUID, url: String, title: String?, note: String?, tags: List<Tag>): LinkWithTags? =
        dataSource.connection.use { c ->
            c.autoCommit = false
            try {
                val link = c.prepareStatement(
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
                if (link != null && tags.isNotEmpty()) {
                    c.prepareStatement("INSERT INTO link_tags (link_id, tag) VALUES (?, ?)").use { st ->
                        for (tag in tags) {
                            st.setObject(1, link.id)
                            st.setString(2, tag.value)
                            st.addBatch()
                        }
                        st.executeBatch()
                    }
                }
                c.commit()
                link?.let { LinkWithTags(it, tags.map(Tag::value)) }
            } catch (e: Exception) {
                c.rollback()
                throw e
            }
        }

    /** The link's tags, sorted by plain byte order so the result never depends on the database locale. */
    fun tagsOf(linkId: UUID): List<String> =
        dataSource.connection.use { c ->
            c.prepareStatement("SELECT tag FROM link_tags WHERE link_id = ? ORDER BY tag COLLATE \"C\"").use { st ->
                st.setObject(1, linkId)
                st.executeQuery().use { rs -> buildList { while (rs.next()) add(rs.getString(1)) } }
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
