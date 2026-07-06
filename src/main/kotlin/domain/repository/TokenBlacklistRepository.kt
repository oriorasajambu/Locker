package id.minion.domain.repository

import org.jetbrains.exposed.sql.statements.InsertStatement

interface TokenBlacklistRepository {
    suspend fun revoke(jti: String, expiresAt: Long): InsertStatement<Number>
    suspend fun isRevoked(jti: String): Boolean
}