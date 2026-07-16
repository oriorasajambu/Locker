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

/**
 * Data source for managing the token blacklist.
 *
 * This class handles the persistence of revoked JSON Web Token (JWT) identifiers (JTIs)
 * and ensures all database operations are performed within a suspended transaction on the IO dispatcher.
 */
class TokenBlacklistDataSource {

    /**
     * Revokes a token by adding its JTI to the blacklist.
     *
     * The token is recorded along with its original expiration time.
     *
     * @param jti The unique identifier of the token to revoke.
     * @param expiresAt The original expiration time of the token in milliseconds since the epoch.
     */
    suspend fun revoke(jti: String, expiresAt: Long) = newSuspendedTransaction(Dispatchers.IO) {
        RevokedTokenTable.insert {
            it[RevokedTokenTable.jti] = jti
            it[RevokedTokenTable.expiresAt] = LocalDateTime.ofInstant(Instant.ofEpochMilli(expiresAt), ZoneOffset.UTC)
            it[RevokedTokenTable.revokedAt] = LocalDateTime.now(ZoneOffset.UTC)
        }
    }

    /**
     * Checks if a given token JTI is present in the blacklist.
     *
     * @param jti The unique identifier of the token to check.
     * @return True if the token is revoked (present in the blacklist), false otherwise.
     */
    suspend fun isRevoked(jti: String): Boolean = newSuspendedTransaction(Dispatchers.IO) {
        RevokedTokenTable.selectAll().where { RevokedTokenTable.jti eq jti }.count() > 0
    }

    /**
     * Purges expired entries from the token blacklist.
     *
     * This operation safely deletes records whose recorded expiration time is in the past,
     * allowing for periodic cleanup of the database.
     *
     * @return The number of rows deleted.
     */
    suspend fun purgeExpired(): Int = newSuspendedTransaction(Dispatchers.IO) {
        RevokedTokenTable.deleteWhere { RevokedTokenTable.expiresAt less LocalDateTime.now(ZoneOffset.UTC) }
    }
}