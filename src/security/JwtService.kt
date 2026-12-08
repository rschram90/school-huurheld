// Issuing and verifying JSON Web Tokens. The token now also carries the user's role.
package com.vehiclerent.security

import com.auth0.jwt.JWT
import com.auth0.jwt.JWTVerifier
import com.auth0.jwt.algorithms.Algorithm
import com.vehiclerent.user.TokenResponse
import java.util.Date

/**
 * Creates and checks tokens.
 *
 * @param secret the signing key, from the environment (`JWT_SECRET`), never from code.
 * @param issuer the `iss` claim, checked on every request.
 * @param audience the `aud` claim, checked on every request.
 * @param validitySeconds how long a token is valid (one hour).
 */
class JwtService(
    private val secret: String,
    private val issuer: String,
    private val audience: String,
    private val validitySeconds: Long = 3600,
) {
    // HMAC256: one shared secret signs and verifies. Enough for one server.
    private val algorithm = Algorithm.HMAC256(secret)

    /**
     * Creates a signed token for [userId].
     * The `role` claim (USER or ADMIN) lets the server check admin-only routes without a database lookup.
     */
    fun issue(userId: Long, role: String): TokenResponse {
        val now = System.currentTimeMillis()
        val token = JWT.create()
            .withIssuer(issuer)
            .withAudience(audience)
            .withClaim("userId", userId)
            .withClaim("role", role)
            .withIssuedAt(Date(now))
            .withExpiresAt(Date(now + validitySeconds * 1000))
            .sign(algorithm)
        return TokenResponse(token, validitySeconds)
    }

    /** Verifier used by the Ktor authentication plugin for every protected request. */
    fun verifier(): JWTVerifier = JWT.require(algorithm)
        .withIssuer(issuer)
        .withAudience(audience)
        .build()
}
