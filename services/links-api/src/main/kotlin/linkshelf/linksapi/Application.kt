package linkshelf.linksapi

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

fun main() {
    val config = AppConfig.fromEnv()
    embeddedServer(Netty, port = config.port, host = "0.0.0.0") { module() }.start(wait = true)
}

/** Installs plugins and routes. Tests call this same function through `testApplication`. */
fun Application.module() {
    install(ContentNegotiation) { json() }

    routing {
        get("/health") { call.respond(HealthResponse(status = "ok")) }
    }
}

@Serializable
data class HealthResponse(val status: String)
