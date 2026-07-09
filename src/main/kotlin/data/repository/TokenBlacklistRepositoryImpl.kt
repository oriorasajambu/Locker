package id.minion.data.repository

import id.minion.data.datasource.TokenBlacklistDataSource
import id.minion.domain.repository.TokenBlacklistRepository

/**
 * Implementation of [TokenBlacklistRepository] that handles token revocation and checking.
 *
 * This implementation delegates the token blacklist operations to the [TokenBlacklistDataSource].
 *
 * @property dataSource The data source used for token blacklist operations.
 */
class TokenBlacklistRepositoryImpl(
    private val dataSource: TokenBlacklistDataSource
) : TokenBlacklistRepository {
    /**
     * Revokes a token by its JTI and sets an expiration time.
     *
     * @param jti The JSON Token Identifier of the token to revoke.
     * @param expiresAt The timestamp when the token should be considered expired.
     */
    override suspend fun revoke(jti: String, expiresAt: Long) = dataSource.revoke(jti, expiresAt)

    /**
     * Checks if a token with the given JTI is currently revoked.
     *
     * @param jti The JSON Token Identifier of the token to check.
     * @return True if the token is revoked, false otherwise.
     */
    override suspend fun isRevoked(jti: String) = dataSource.isRevoked(jti)
}