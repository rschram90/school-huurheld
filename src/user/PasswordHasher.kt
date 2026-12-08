// src/user/PasswordHasher.kt
package com.vehiclerent.user

/** Hashes and verifies passwords. The interface lets us swap algorithms without touching the service. */
interface PasswordHasher {
    fun hash(plain: String): String
    fun verify(plain: String, hash: String): Boolean
}