package linkshelf.linksapi

import linkshelf.linksapi.db.Database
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

    /** The shared database with all migrations applied (once per test run). */
    val migrated: DataSource by lazy { dataSource().also { Database.migrate(it) } }

    /** Runs a query that returns a single value. */
    fun <T> queryOne(ds: DataSource, sql: String, read: (java.sql.ResultSet) -> T): T =
        ds.connection.use { c -> c.createStatement().executeQuery(sql).use { rs -> check(rs.next()) { "no row for: $sql" }; read(rs) } }

    fun execute(ds: DataSource, sql: String) {
        ds.connection.use { it.createStatement().execute(sql) }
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
    fun freshDatabase(prefix: String): DataSource {
        val name = prefix + "_" + java.util.UUID.randomUUID().toString().replace("-", "").take(8)
        dataSource().connection.use { it.createStatement().execute("CREATE DATABASE $name") }
        return dataSourceFor(container, name)
    }
}
