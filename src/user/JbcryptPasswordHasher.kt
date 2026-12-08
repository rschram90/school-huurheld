// jBCrypt implementation of PasswordHasher.
package com.vehiclerent.user

import org.mindrot.jbcrypt.BCrypt

/**
 * [PasswordHasher] based on jBCrypt, the Java implementation of the bcrypt algorithm.
 * jBCrypt is a small pure-Java library: no native code, so the Amper build stays simple.
 *
 * Note: bcrypt only uses the first 72 bytes of a password.
 *
 * @property cost work factor (log rounds). Each +1 doubles the time. jBCrypt accepts 4 to 31; 12 is a common choice.
 */
class JbcryptPasswordHasher(private val cost: Int = 12) : PasswordHasher {

    // gensalt creates a random salt with the given cost; hashpw combines password and salt into one string.
    override fun hash(plain: String): String = BCrypt.hashpw(plain, BCrypt.gensalt(cost))

    // checkpw recomputes the hash with the salt stored in [hash] and compares the results.
    override fun verify(plain: String, hash: String): Boolean = BCrypt.checkpw(plain, hash)
}