package linkshelf.linksapi

import kotlin.test.Test
import kotlin.test.assertEquals

class TestDatabaseTest {
    @Test
    fun `Testcontainers Postgres answers SELECT 1 under rootless Podman`() {
        val result = TestDatabase.dataSource().connection.use { conn ->
            conn.createStatement().executeQuery("SELECT 1").use { rs -> rs.next(); rs.getInt(1) }
        }
        assertEquals(1, result)
    }
}
