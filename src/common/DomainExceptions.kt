// src/common/DomainExceptions.kt
package com.vehiclerent.common

/** Base type for errors the domain raises on purpose. */
sealed class DomainException(message: String) : RuntimeException(message)

class NotFoundException(entity: String, id: Any) :
    DomainException("$entity with id $id was not found")

class ConflictException(message: String) : DomainException(message)

class ValidationException(message: String) : DomainException(message)

class UnauthorizedException(message: String = "Authentication required") :
    DomainException(message)

class ForbiddenException(message: String) : DomainException(message)

