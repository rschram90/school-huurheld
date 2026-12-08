// Demo data for the database.
package com.vehiclerent.common

import com.vehiclerent.user.ExposedUserRepository
import com.vehiclerent.user.JbcryptPasswordHasher
import com.vehiclerent.user.UsersTable
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.time.LocalDate

/**
 * Inserts demo users on the first start. Does nothing when users already exist, so restarts never duplicate rows.
 *
 * Demo logins (password `Welkom123!`): `anna` (adult), `bram` (18, for the age rules later) and `admin` (role ADMIN).
 * Drop the database to seed again.
 */
fun seedIfEmpty() = transaction {
    if (UsersTable.selectAll().any()) return@transaction

    val hasher = JbcryptPasswordHasher()
    val users = ExposedUserRepository()
    val password = hasher.hash("Welkom123!")

    users.create("richard", "richard@example.com", password, LocalDate.of(1990, 9, 6))
    users.create("maarten", "maarten@example.com", password, LocalDate.of(2001, 12, 24))
    users.create("admin", "admin@example.com", password, LocalDate.of(1980, 1, 1), role = "ADMIN")
}
