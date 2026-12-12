package linkshelf.linksapi

import io.ktor.client.request.get
import io.ktor.http.HttpStatusCode
import io.ktor.server.testing.testApplication
import linkshelf.linksapi.TestDatabase.execute
import linkshelf.linksapi.TestDatabase.queryOne
import linkshelf.linksapi.db.Database
import linkshelf.linksapi.db.DefaultUser
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals

class MigrationsTest {
    private fun countRows(ds: javax.sql.DataSource, table: String) =
        queryOne(ds, "SELECT count(*) FROM $table") { it.getInt(1) }

    // Scenario: Empty database is migrated
    @Test
    fun `starting against an empty database applies all migrations and serves requests`() {
        val ds = TestDatabase.freshDatabase("mig_empty")

        testApplication {
            application { module(ds) }
            assertEquals(HttpStatusCode.OK, client.get("/health").status)
        }

        assertEquals(4, queryOne(ds, "SELECT count(*) FROM flyway_schema_history WHERE success") { it.getInt(1) })
        val tables = queryOne(
            ds,
            "SELECT string_agg(table_name, ',' ORDER BY table_name) FROM information_schema.tables " +
                "WHERE table_schema = 'public' AND table_name IN ('users', 'links', 'link_tags')",
        ) { it.getString(1) }
        assertEquals("link_tags,links,users", tables)
    }

    // Scenario: Repeated startup is a no-op
    @Test
    fun `migrating an already migrated database applies nothing and keeps data`() {
        val ds = TestDatabase.freshDatabase("mig_repeat")
        assertEquals(4, Database.migrate(ds))
        execute(ds, "INSERT INTO links (owner_id, url, created_at, updated_at) VALUES ('${DefaultUser.ID}', 'https://example.com/a', now(), now())")

        assertEquals(0, Database.migrate(ds))

        assertEquals(1, countRows(ds, "links"))
        assertEquals("https://example.com/a", queryOne(ds, "SELECT url FROM links") { it.getString(1) })
    }

    // Scenario: Default user exists once
    @Test
    fun `an empty database ends up with exactly one default user`() {
        val ds = TestDatabase.freshDatabase("mig_user")

        Database.migrate(ds)

        assertEquals(1, countRows(ds, "users"))
        assertEquals(DefaultUser.ID, queryOne(ds, "SELECT id FROM users") { it.getObject(1, UUID::class.java) })
    }

    // Scenario: Default user is not duplicated
    @Test
    fun `restarting the service keeps exactly one default user`() {
        val ds = TestDatabase.freshDatabase("mig_restart")

        repeat(2) {
            testApplication {
                application { module(ds) }
                client.get("/health")
            }
        }

        assertEquals(1, countRows(ds, "users"))
    }
}
