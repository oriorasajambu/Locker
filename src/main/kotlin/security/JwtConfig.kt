package id.minion.security

/**
 * Configuration parameters for the JWT service.
 *
 * This data class holds all necessary settings for generating and verifying
 * JSON Web Tokens, including secrets, issuer, audience, and token lifespan.
 *
 * @property secret The secret key used for signing and verifying JWTs.
 * @property issuer The issuer of the token (e.g., the application name).
 * @property audience The intended audience for the token.
 * @property realm The realm associated with the token.
 * @property expiresInMs The lifespan of the token in milliseconds.
 */
data class JwtConfig(
    val secret: String,
    val issuer: String,
    val audience: String,
    val realm: String,
    val expiresInMs: Long
)