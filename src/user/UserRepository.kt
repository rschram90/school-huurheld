// Storage contract for users.
package com.vehiclerent.user

import java.time.Instant
import java.time.LocalDate

/**
 * Domain model of a user. Only the repository and the services see the hash.
 *
 * @property birthDate `null` only for users created before the birth date was required.
 * @property role `USER` or `ADMIN`.
 */
data class User(
    val id: Long,
    val username: String,
    val email: String,
    val passwordHash: String,
    val birthDate: LocalDate?,
    val role: String,
    val createdAt: Instant,
)

/** Storage contract. Services depend on this interface, not on Exposed. */
interface UserRepository {
    /** Returns the user with this id, or `null`. */
    fun findById(id: Long): User?

    /** Returns the user with this username, or `null`. */
    fun findByUsername(username: String): User?

    /** `true` when another user already has this username or email. */
    fun existsByUsernameOrEmail(username: String, email: String): Boolean

    /** Inserts a user and returns it with its generated id. */
    fun create(username: String, email: String, passwordHash: String, birthDate: LocalDate, role: String = "USER"): User

    /** Changes the given fields; `null` means "keep". Returns the updated user, or `null` if it does not exist. */
    fun update(id: Long, username: String?, passwordHash: String?): User?

    /** Deletes a user. Returns `true` when a row was removed. */
    fun delete(id: Long): Boolean
}
