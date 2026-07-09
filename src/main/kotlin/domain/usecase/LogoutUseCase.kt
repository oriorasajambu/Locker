package id.minion.domain.usecase

import id.minion.domain.repository.TokenBlacklistRepository

/**
 * Use case responsible for revoking a JWT token upon user logout.
 *
 * This ensures that the token cannot be used again after the user logs out.
 *
 * @property repository The TokenBlacklistRepository used to manage token revocation.
 */
class LogoutUseCase(private val repository: TokenBlacklistRepository) {
    /**
     * Revokes a token by adding its unique identifier (JTI) to the blacklist.
     *
     * @param jti The unique identifier of the token to revoke.
     * @param expiresAt The timestamp when the token should be considered expired.
     */
    suspend operator fun invoke(jti: String, expiresAt: Long) {
        repository.revoke(jti, expiresAt)
    }
}