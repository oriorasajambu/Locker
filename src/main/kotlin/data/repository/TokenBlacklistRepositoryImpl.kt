package id.minion.data.repository

import id.minion.data.datasource.TokenBlacklistDataSource
import id.minion.domain.repository.TokenBlacklistRepository

class TokenBlacklistRepositoryImpl(
    private val dataSource: TokenBlacklistDataSource
) : TokenBlacklistRepository {
    override suspend fun revoke(jti: String, expiresAt: Long) = dataSource.revoke(jti, expiresAt)
    override suspend fun isRevoked(jti: String) = dataSource.isRevoked(jti)
}