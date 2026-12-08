// HTTP routes for users.
package com.vehiclerent.user

import com.vehiclerent.common.ForbiddenException
import com.vehiclerent.common.ValidationException
import com.vehiclerent.plugins.JWT_AUTH
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.auth.authenticate
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.principal
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.patch
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import java.time.LocalDate

/**
 * Registers the user endpoints under `/users`.
 *
 * - Public: `POST /users` (register) and `GET /users/{id}` (read a user).
 * - Logged in: `PATCH /users/me/password`.
 * - Owner only: `PATCH /users/{id}` and `DELETE /users/{id}` (see [requireOwner]).
 */
fun Route.userRoutes(service: UserService) {
    route("/users") {
        // POST /users: 201 Created with the new user.
        post {
            val request = call.receive<RegisterRequest>()
            call.respond(HttpStatusCode.Created, service.register(request))
        }

        // GET /users/{id}: 200 with the user, or 404 from the service.
        get("/{id}") {
            call.respond(service.get(call.userId()))
        }

        // The routes below need a valid token (JWT_AUTH, see Security.kt).
        authenticate(JWT_AUTH) {
            // PATCH /users/me/password: the current password must be correct.
            patch("/me/password") {
                service.changePassword(call.currentUserId(), call.receive<ChangePasswordRequest>())
                call.respond(HttpStatusCode.NoContent)
            }

            // PATCH /users/{id}: partial update, 200 with the updated user.
            patch("/{id}") {
                val id = call.userId()
                call.requireOwner(id)
                call.respond(service.update(id, call.receive<UpdateUserRequest>()))
            }

            // DELETE /users/{id}: 204 No Content on success.
            delete("/{id}") {
                val id = call.userId()
                call.requireOwner(id)
                service.delete(id)
                call.respond(HttpStatusCode.NoContent)
            }
        }
    }
}

/** Reads the `{id}` path parameter. A value that is not a number gives a 400, not a 500. */
private fun ApplicationCall.userId(): Long =
    parameters["id"]?.toLongOrNull() ?: throw ValidationException("user id must be a number")

/** The logged-in user's id, from the verified token (never from the request body). */
private fun ApplicationCall.currentUserId(): Long =
    principal<JWTPrincipal>()!!.payload.getClaim("userId").asLong()

/**
 * Ensures the logged-in user (from the token) is the owner of the resource.
 *
 * @throws ForbiddenException (403) when the token belongs to someone else.
 */
private fun ApplicationCall.requireOwner(resourceUserId: Long) {
    if (currentUserId() != resourceUserId) {
        throw ForbiddenException("you may only change your own account")
    }
}
