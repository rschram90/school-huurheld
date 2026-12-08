package com.vehiclerent.plugins

import com.vehiclerent.user.JbcryptPasswordHasher
import com.vehiclerent.user.ExposedUserRepository
import com.vehiclerent.user.UserService
import com.vehiclerent.user.userRoutes
import com.vehiclerent.user.authRoutes
import io.ktor.server.application.Application
import io.ktor.server.routing.routing
import com.vehiclerent.security.JwtService

fun Application.configureRouting() {
    val jwtConfig = environment.config.config("jwt")
    val jwtService = JwtService(
        secret = jwtConfig.property("secret").getString(),
        issuer = jwtConfig.property("issuer").getString(),
        audience = jwtConfig.property("audience").getString(),
    )
    val userService = UserService(
        users = ExposedUserRepository(),
        hasher = JbcryptPasswordHasher(),
        jwt = jwtService,
    )
    configureSecurity(jwtService)
    routing {
        authRoutes(userService)
        userRoutes(userService)
    }
}

