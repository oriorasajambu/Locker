package id.minion.domain.repository

import org.jetbrains.exposed.sql.statements.InsertStatement

/**
 * Repository for managing the token blacklist.
 *
 * This interface handles the revocation and checking of JSON Web Tokens (JWTs).
 */
interface TokenBlacklistRepository {
    /**
     * Revokes a token by inserting its unique identifier (JTI) and expiration time.
     *
     * @param jti The unique identifier of the token to revoke.
     * @param expiresAt The timestamp when the token should be considered expired.
     * @return An InsertStatement object representing the database insertion.
     */
    suspend fun revoke(jti: String, expiresAt: Long): InsertStatement<Number>

    /**
     * Checks if a given token identifier is present in the blacklist.
     *
     * @param jti The unique identifier of the token.
     * @return True if the token is revoked, false otherwise.
     */
    suspend fun isRevoked(jti: String): Boolean
}