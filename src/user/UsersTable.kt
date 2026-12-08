// Database table for users.
package com.vehiclerent.user

import org.jetbrains.exposed.v1.core.dao.id.LongIdTable
import org.jetbrains.exposed.v1.javatime.date
import org.jetbrains.exposed.v1.javatime.timestamp
import java.time.Instant

/**
 * Table `users`. Passwords are stored only as hashes.
 *
 * - [birth_date] is stored, not the age, because the age changes every day.
 * - [role] is `USER` or `ADMIN`.
 * - [push_token] is the phone's address for push notifications.
 */
object UsersTable : LongIdTable("users") {
    val username = varchar("username", 32).uniqueIndex()
    val email = varchar("email", 255).uniqueIndex()
    val passwordHash = varchar("password_hash", 255)
    val birthDate = date("birth_date").nullable()
    val role = varchar("role", 16).default("USER")
    val pushToken = varchar("push_token", 255).nullable()
    val createdAt = timestamp("created_at").clientDefault { Instant.now() }
}
