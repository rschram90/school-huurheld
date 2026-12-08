// API models (DTOs) for users and profiles.
// The database row and the password hash never leave the server.
package com.vehiclerent.user

import kotlinx.serialization.Serializable

/** Body of `POST /users`. Dates are ISO strings (`1990-05-01`), because kotlinx.serialization has no LocalDate serializer. */
@Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String,
    val birthDate: String,
)

/** Body of `PATCH /users/{id}`. Null fields are left unchanged. */
@Serializable
data class UpdateUserRequest(
    val username: String? = null,
    val password: String? = null,
)

/** Body of `PATCH /users/me/password`. The current password must be correct. */
@Serializable
data class ChangePasswordRequest(
    val currentPassword: String,
    val newPassword: String,
)

/** Public view of a user. No password hash. */
@Serializable
data class UserResponse(
    val id: Long,
    val username: String,
    val email: String,
    val birthDate: String?,
    val createdAt: String,
)
