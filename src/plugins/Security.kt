package com.vehiclerent.plugins

import com.vehiclerent.security.JwtService
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.auth.Authentication
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.jwt.jwt
import io.ktor.server.auth.principal
import io.ktor.server.response.respond
import com.vehiclerent.common.ApiError

const val JWT_AUTH = "auth-jwt"

fun Application.configureSecurity(jwt: JwtService) {
    install(Authentication) {
        jwt(JWT_AUTH) {
            verifier(jwt.verifier())
            validate { credential ->
                // Accept the token only if it carries a userId claim.
                if (credential.payload.getClaim("userId").asLong() != null) {
                    JWTPrincipal(credential.payload)
                } else {
                    null
                }
            }
            challenge { _, _ ->
                call.respond(
                    HttpStatusCode.Unauthorized,
                    ApiError("UNAUTHORIZED", "A valid token is required"),
                )
            }
        }
    }
}