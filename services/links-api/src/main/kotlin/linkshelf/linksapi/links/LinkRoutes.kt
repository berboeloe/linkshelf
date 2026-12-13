package linkshelf.linksapi.links

import io.ktor.http.HttpStatusCode
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import linkshelf.linksapi.errors.receiveStrict

/** HTTP layer for links: parse the request, call the service, shape the response. */
fun Route.linkRoutes(service: LinkService) {
    route("/links") {
        post {
            val link = service.create(call.receiveStrict<CreateLinkRequest>())
            call.respond(HttpStatusCode.Created, link.toResponse())
        }
    }
}
