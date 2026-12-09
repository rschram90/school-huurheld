package com.vehiclerent.plugins

import com.vehiclerent.common.ApiError
import com.vehiclerent.common.ConflictException
import com.vehiclerent.common.DomainException
import com.vehiclerent.common.NotFoundException
import com.vehiclerent.common.UnauthorizedException
import com.vehiclerent.common.ValidationException
import com.vehiclerent.common.ForbiddenException
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.statuspages.StatusPages
import io.ktor.server.plugins.BadRequestException
import io.ktor.server.plugins.requestvalidation.RequestValidationException
import kotlinx.serialization.SerializationException
import io.ktor.server.response.respond

/**
 * Maps domain and unexpected exceptions to a consistent [ApiError] response.
 * Unknown exceptions are logged server-side and returned as a generic 500.
 */
fun Application.configureStatusPages() {
    install(StatusPages) {
        exception<NotFoundException> { call, cause ->
            call.respond(HttpStatusCode.NotFound, ApiError("NOT_FOUND", cause.message ?: "Not found"))
        }
        exception<ConflictException> { call, cause ->
            call.respond(HttpStatusCode.Conflict, ApiError("CONFLICT", cause.message ?: "Conflict"))
        }
        exception<ValidationException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, ApiError("VALIDATION_FAILED", cause.message ?: "Invalid input"))
        }
        exception<UnauthorizedException> { call, cause ->
            call.respond(HttpStatusCode.Unauthorized, ApiError("UNAUTHORIZED", cause.message ?: "Unauthorized"))
        }
        exception<DomainException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, ApiError("DOMAIN_ERROR", cause.message ?: "Domain error"))
        }
        exception<Throwable> { call, cause ->
            // Logger of the environment.
            this@configureStatusPages.environment.log.error("Unhandled exception", cause)
            call.respond(
                HttpStatusCode.InternalServerError,
                ApiError("INTERNAL_ERROR", "An unexpected error occurred"),
            )
        }
        exception<RequestValidationException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, ApiError("VALIDATION_FAILED", cause.reasons.joinToString("; ")))
        }
        // A request body that does not match the model (unknown field, bad JSON) is the client's fault: 400, not 500.
        exception<SerializationException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, ApiError("VALIDATION_FAILED", "Invalid request body: ${cause.message}"))
        }
        exception<BadRequestException> { call, cause ->
            call.respond(HttpStatusCode.BadRequest, ApiError("VALIDATION_FAILED", "Invalid request body: ${cause.message}"))
        }
        exception<ForbiddenException> { call, cause ->
            call.respond(HttpStatusCode.Forbidden, ApiError("FORBIDDEN", cause.message ?: "Forbidden"))
        }
        status(HttpStatusCode.NotFound) { call, _ ->
            call.respond(HttpStatusCode.NotFound, ApiError("ROUTE_NOT_FOUND", "No route for ${call.request.local.uri}"))
        }
    }
}