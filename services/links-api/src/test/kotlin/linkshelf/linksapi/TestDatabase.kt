package linkshelf.linksapi

import org.postgresql.ds.PGSimpleDataSource
import org.testcontainers.postgresql.PostgreSQLContainer
import javax.sql.DataSource

/**
 * One Postgres container shared by the whole test run (started on first use).
 * Ryuk is disabled under rootless Podman, so a JVM shutdown hook stops the container.
 */
object TestDatabase {
    const val IMAGE = "postgres:18"

    val container: PostgreSQLContainer by lazy { startContainer() }

    fun startContainer(): PostgreSQLContainer =
        PostgreSQLContainer(IMAGE).apply {
            start()
            Runtime.getRuntime().addShutdownHook(Thread { stop() })
        }

    /** A plain (unpooled) data source for the shared container's default database. */
    fun dataSource(): DataSource = dataSourceFor(container)

    fun dataSourceFor(c: PostgreSQLContainer, database: String = c.databaseName): DataSource =
        PGSimpleDataSource().apply {
            setURL("jdbc:postgresql://${c.host}:${c.firstMappedPort}/$database")
            user = c.username
            password = c.password
        }

    /** Creates a new, empty database in the shared container and returns a data source for it. */
    fun freshDatabase(name: String): DataSource {
        dataSource().connection.use { it.createStatement().execute("CREATE DATABASE $name") }
        return dataSourceFor(container, name)
    }
}
