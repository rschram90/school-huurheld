// Login route. Public: no token is needed to log in.
package com.vehiclerent.user

import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.post
import io.ktor.server.routing.route

/** Registers `POST /auth/login`. The service checks the credentials and returns a token. */
fun Route.authRoutes(service: UserService) {
    route("/auth") {
        post("/login") {
            call.respond(service.login(call.receive<LoginRequest>()))
        }
    }
}
