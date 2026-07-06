package id.minion.data.table

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime

object RevokedTokenTable : Table("revoked_tokens") {
    val jti = varchar("jti", 36)      // the token's unique id
    val expiresAt = datetime("expires_at")  // token's original expiry — lets us purge safely later
    val revokedAt = datetime("revoked_at")

    override val primaryKey = PrimaryKey(jti)
}