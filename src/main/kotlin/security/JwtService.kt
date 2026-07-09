package id.minion.security

import com.auth0.jwt.JWT
import com.auth0.jwt.JWTVerifier
import com.auth0.jwt.algorithms.Algorithm
import id.minion.domain.model.User
import java.util.*

/**
 * Service responsible for generating and verifying JWT access tokens for authenticated users.
 *
 * It uses the configured {@link JwtConfig} to create a secure JWT verifier and
 * provides methods to generate tokens for authenticated users.
 *
 * @property config The configuration containing the secret, issuer, and audience.
 */
class JwtService(val config: JwtConfig) {

    /**
     * The JWT verifier instance, configured with the application's secret,
     * issuer, and audience.
     */
    val verifier: JWTVerifier = JWT.require(Algorithm.HMAC256(config.secret))
        .withIssuer(config.issuer)
        .withAudience(config.audience)
        .build()

    /**
     * Generates a new JWT token for a given user.
     *
     * The token includes claims such as `userId`, `email`, `role`, and an expiration time.
     *
     * @param user The authenticated user whose details are embedded in the token.
     * @return The signed JWT token string.
     */
    fun generateToken(user: User): String = JWT.create()
        .withJWTId(UUID.randomUUID().toString())
        .withIssuer(config.issuer)
        .withAudience(config.audience)
        .withClaim("userId", user.id)
        .withClaim("email", user.email)
        .withClaim("role", user.role.name)
        .withClaim("referral_id", user.referredById)
        .withExpiresAt(Date(System.currentTimeMillis() + config.expiresInMs))
        .sign(Algorithm.HMAC256(config.secret))
}