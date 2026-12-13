package linkshelf.linksapi

import io.ktor.http.HttpStatusCode
import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.response.respond
import io.ktor.server.routing.get
import io.ktor.server.routing.routing
import kotlinx.serialization.Serializable
import linkshelf.linksapi.db.Database
import linkshelf.linksapi.db.HealthCheck
import linkshelf.linksapi.errors.ErrorResponse
import linkshelf.linksapi.errors.StrictJson
import linkshelf.linksapi.errors.installErrorHandling
import linkshelf.linksapi.links.LinkRepository
import linkshelf.linksapi.links.LinkService
import linkshelf.linksapi.links.linkRoutes
import javax.sql.DataSource

fun main() {
    val config = AppConfig.fromEnv()
    val dataSource = Database.createDataSource(config)
    embeddedServer(Netty, port = config.port, host = "0.0.0.0") { module(dataSource) }.start(wait = true)
}

/**
 * Applies database migrations, then installs plugins and routes.
 * Tests call this same function through `testApplication`.
 */
fun Application.module(dataSource: DataSource) {
    Database.migrate(dataSource)
    val healthCheck = HealthCheck(dataSource)
    val linkService = LinkService(LinkRepository(dataSource))

    installRequestTracing()
    installErrorHandling()
    install(ContentNegotiation) { json(StrictJson) }

    routing {
        get("/health") {
            if (healthCheck.databaseUp()) {
                call.respond(HealthResponse(status = "ok", database = "ok"))
            } else {
                call.respond(
                    HttpStatusCode.ServiceUnavailable,
                    ErrorResponse("database_unavailable", "The database is not reachable."),
                )
            }
        }
        linkRoutes(linkService)
    }
}

@Serializable
data class HealthResponse(val status: String, val database: String)

/** Logger name for the one-line-per-request log (CallLogging). */
const val REQUEST_LOGGER = "linkshelf.requests"
