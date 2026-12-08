// Input validation of request bodies.
package com.vehiclerent.plugins

import com.vehiclerent.user.RegisterRequest
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.requestvalidation.RequestValidation
import io.ktor.server.plugins.requestvalidation.ValidationResult

/**
 * Checks the shape of incoming data before the business rules run. Failures become a 400 in StatusPages.
 * The business rules (taken username, age, dates) are checked in the services.
 */
fun Application.configureValidation() {
    install(RequestValidation) {
        validate<RegisterRequest> { request ->
            when {
                request.username.length !in 3..32 ->
                    ValidationResult.Invalid("username must be 3 to 32 characters")
                request.password.length < 8 ->
                    ValidationResult.Invalid("password must be at least 8 characters")
                !request.email.contains("@") ->
                    ValidationResult.Invalid("email is not valid")
                else -> ValidationResult.Valid
            }
        }
    }
}
