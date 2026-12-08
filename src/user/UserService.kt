// Business rules for users: registration, login, profile and password.
package com.vehiclerent.user

import com.vehiclerent.common.ConflictException
import com.vehiclerent.common.NotFoundException
import com.vehiclerent.common.UnauthorizedException
import com.vehiclerent.common.ValidationException
import com.vehiclerent.security.JwtService
import java.time.LocalDate
import java.time.format.DateTimeParseException

/**
 * Use cases for users. Knows the rules, not HTTP and not SQL.
 * Constructor parameters are interfaces, so tests can pass fakes.
 */
class UserService(
    private val users: UserRepository,
    private val hasher: PasswordHasher,
    private val jwt: JwtService,
) {

    /**
     * Registers a new user. The birth date is required.
     *
     * @throws ValidationException if a field is wrong or the birth date is not a valid past date.
     * @throws ConflictException if the username or email is taken.
     */
    fun register(request: RegisterRequest): UserResponse {
        if (request.username.isBlank()) throw ValidationException("username must not be blank")
        val birthDate = parseBirthDate(request.birthDate)
        if (users.existsByUsernameOrEmail(request.username, request.email)) {
            throw ConflictException("username or email is already in use")
        }
        val user = users.create(
            username = request.username,
            email = request.email,
            passwordHash = hasher.hash(request.password),
            birthDate = birthDate,
        )
        return user.toResponse()
    }

    /**
     * Checks the credentials and returns a token with the user's role.
     * Unknown user and wrong password give the same error (no user enumeration).
     */
    fun login(request: LoginRequest): TokenResponse {
        val user = users.findByUsername(request.username)
        if (user == null || !hasher.verify(request.password, user.passwordHash)) {
            throw UnauthorizedException("invalid username or password")
        }
        return jwt.issue(user.id, user.role)
    }

    /** Public view of one user. @throws NotFoundException if it does not exist. */
    fun get(id: Long): UserResponse = findOrFail(id).toResponse()

    /** Returns the domain user. Used by other services (age check, profile). */
    fun findOrFail(id: Long): User = users.findById(id) ?: throw NotFoundException("User", id)

    /** Changes username and/or password. @throws NotFoundException if the user does not exist. */
    fun update(id: Long, request: UpdateUserRequest): UserResponse {
        val updated = users.update(
            id = id,
            username = request.username,
            passwordHash = request.password?.let(hasher::hash),
        ) ?: throw NotFoundException("User", id)
        return updated.toResponse()
    }

    /**
     * Changes the password of the logged-in user.
     * The current password must match, so a stolen token alone is not enough.
     *
     * @throws UnauthorizedException if the current password is wrong.
     * @throws ValidationException if the new password is shorter than 8 characters.
     */
    fun changePassword(userId: Long, request: ChangePasswordRequest) {
        val user = findOrFail(userId)
        if (!hasher.verify(request.currentPassword, user.passwordHash)) {
            throw UnauthorizedException("current password is incorrect")
        }
        if (request.newPassword.length < 8) throw ValidationException("new password must be at least 8 characters")
        users.update(userId, username = null, passwordHash = hasher.hash(request.newPassword))
    }

    /** Deletes a user. @throws NotFoundException if it does not exist. */
    fun delete(id: Long) {
        if (!users.delete(id)) throw NotFoundException("User", id)
    }

    /** Converts a birth date string to a LocalDate. Must be in the past. */
    private fun parseBirthDate(raw: String): LocalDate {
        val date = try {
            LocalDate.parse(raw)
        } catch (e: DateTimeParseException) {
            throw ValidationException("birthDate must be a date like 1990-05-01")
        }
        if (!date.isBefore(LocalDate.now())) throw ValidationException("birthDate must be in the past")
        return date
    }

    /** Maps the domain model to the public view. The hash is not copied. */
    fun User.toResponse() = UserResponse(
        id = id,
        username = username,
        email = email,
        birthDate = birthDate?.toString(),
        createdAt = createdAt.toString(),
    )
}
