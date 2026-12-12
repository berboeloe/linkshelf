package linkshelf.linksapi

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class AppConfigTest {
    @Test
    fun `uses local defaults when nothing is set`() {
        val config = AppConfig.fromEnv(emptyMap())

        assertEquals(8080, config.port)
        assertEquals("jdbc:postgresql://localhost:5432/linkshelf", config.dbUrl)
        assertEquals("linkshelf", config.dbUser)
        assertEquals("", config.dbPassword)
    }

    @Test
    fun `reads every setting from the environment`() {
        val config = AppConfig.fromEnv(
            mapOf(
                "PORT" to "9090",
                "DB_URL" to "jdbc:postgresql://db:5432/other",
                "DB_USER" to "someone",
                "DB_PASSWORD" to "secret",
            ),
        )

        assertEquals(AppConfig(9090, "jdbc:postgresql://db:5432/other", "someone", "secret"), config)
    }

    @Test
    fun `rejects a port that is not a number in range`() {
        assertFailsWith<IllegalArgumentException> { AppConfig.fromEnv(mapOf("PORT" to "abc")) }
        assertFailsWith<IllegalArgumentException> { AppConfig.fromEnv(mapOf("PORT" to "70000")) }
    }
}
