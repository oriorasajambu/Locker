package id.minion.domain.usecase

import id.minion.domain.repository.TokenBlacklistRepository

class LogoutUseCase(private val repository: TokenBlacklistRepository) {
    suspend operator fun invoke(jti: String, expiresAt: Long) {
        repository.revoke(jti, expiresAt)
    }
}