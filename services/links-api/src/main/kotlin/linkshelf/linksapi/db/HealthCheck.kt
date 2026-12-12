package linkshelf.linksapi.db

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import javax.sql.DataSource

/** Checks that the database answers a trivial query within about two seconds. */
class HealthCheck(private val dataSource: DataSource) {
    suspend fun databaseUp(): Boolean =
        withTimeoutOrNull(2_500) {
            withContext(Dispatchers.IO) {
                runCatching {
                    dataSource.connection.use { conn ->
                        conn.createStatement().use { stmt ->
                            stmt.queryTimeout = 2
                            stmt.execute("SELECT 1")
                        }
                    }
                }.isSuccess
            }
        } ?: false
}
