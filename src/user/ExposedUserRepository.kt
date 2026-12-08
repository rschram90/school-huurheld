// Exposed implementation of UserRepository.
package com.vehiclerent.user

import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.or
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insertAndGetId
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update
import java.time.Instant
import java.time.LocalDate

/** Stores users in the `users` table. */
class ExposedUserRepository : UserRepository {

    override fun findById(id: Long): User? = transaction {
        UsersTable.selectAll().where { UsersTable.id eq id }.singleOrNull()?.toUser()
    }

    override fun findByUsername(username: String): User? = transaction {
        UsersTable.selectAll().where { UsersTable.username eq username }.singleOrNull()?.toUser()
    }

    override fun existsByUsernameOrEmail(username: String, email: String): Boolean = transaction {
        UsersTable.selectAll()
            .where { (UsersTable.username eq username) or (UsersTable.email eq email) }
            .any()
    }

    override fun create(
        username: String,
        email: String,
        passwordHash: String,
        birthDate: LocalDate,
        role: String,
    ): User = transaction {
        val newId = UsersTable.insertAndGetId {
            it[UsersTable.username] = username
            it[UsersTable.email] = email
            it[UsersTable.passwordHash] = passwordHash
            it[UsersTable.birthDate] = birthDate
            it[UsersTable.role] = role
            it[createdAt] = Instant.now()
        }
        findById(newId.value)!!
    }

    override fun update(id: Long, username: String?, passwordHash: String?): User? = transaction {
        val changed = UsersTable.update({ UsersTable.id eq id }) {
            username?.let { value -> it[UsersTable.username] = value }
            passwordHash?.let { value -> it[UsersTable.passwordHash] = value }
        }
        if (changed == 0) null else findById(id)
    }

    override fun delete(id: Long): Boolean = transaction {
        UsersTable.deleteWhere { UsersTable.id eq id } > 0
    }

    /** Converts a row to the domain model. */
    private fun ResultRow.toUser() = User(
        id = this[UsersTable.id].value,
        username = this[UsersTable.username],
        email = this[UsersTable.email],
        passwordHash = this[UsersTable.passwordHash],
        birthDate = this[UsersTable.birthDate],
        role = this[UsersTable.role],
        createdAt = this[UsersTable.createdAt],
    )
}
