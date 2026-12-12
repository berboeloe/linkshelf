package linkshelf.linksapi.db

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import linkshelf.linksapi.AppConfig
import org.flywaydb.core.Flyway
import java.util.UUID
import javax.sql.DataSource

/** The single owner of every link until authentication arrives (R2). Seeded by migration V4. */
object DefaultUser {
    val ID: UUID = UUID.fromString("00000000-0000-7000-8000-000000000001")
}

object Database {
    /**
     * A HikariCP connection pool: it keeps a few open connections and hands them out per request,
     * instead of opening a new database connection every time.
     */
    fun createDataSource(config: AppConfig): DataSource =
        HikariDataSource(
            HikariConfig().apply {
                poolName = "links-api"
                jdbcUrl = config.dbUrl
                username = config.dbUser
                password = config.dbPassword
                maximumPoolSize = 10
                // Fail fast when the database is down, so /health can answer within ~2 s.
                connectionTimeout = 2_000
                validationTimeout = 1_000
                // Do not fail at pool creation if Postgres is still starting; Flyway retries instead.
                initializationFailTimeout = -1
            },
        )

    /** Applies pending migrations from `db/migration` and returns how many were applied. */
    fun migrate(dataSource: DataSource): Int =
        Flyway.configure()
            .dataSource(dataSource)
            .locations("classpath:db/migration")
            .connectRetries(10)
            .load()
            .migrate()
            .migrationsExecuted
}
