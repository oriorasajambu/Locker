package id.minion.data.datasource

import id.minion.data.table.RevokedTokenTable
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.SqlExpressionBuilder.less
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset

class TokenBlacklistDataSource {

    suspend fun revoke(jti: String, expiresAt: Long) = newSuspendedTransaction(Dispatchers.IO) {
        RevokedTokenTable.insert {
            it[RevokedTokenTable.jti] = jti
            it[RevokedTokenTable.expiresAt] = LocalDateTime.ofInstant(Instant.ofEpochMilli(expiresAt), ZoneOffset.UTC)
            it[RevokedTokenTable.revokedAt] = LocalDateTime.now()
        }
    }

    suspend fun isRevoked(jti: String): Boolean = newSuspendedTransaction(Dispatchers.IO) {
        RevokedTokenTable.selectAll().where { RevokedTokenTable.jti eq jti }.count() > 0
    }

    /** Deletes blacklist rows whose token would've expired anyway. Safe to call periodically. */
    suspend fun purgeExpired(): Int = newSuspendedTransaction(Dispatchers.IO) {
        RevokedTokenTable.deleteWhere { RevokedTokenTable.expiresAt less LocalDateTime.now() }
    }
}