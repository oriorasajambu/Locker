package id.minion.data.table

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime

object RevokedTokenTable : Table(RevokedTokenColumn.REVOKED_TOKENS) {
    val jti = varchar(RevokedTokenColumn.JTI, RevokedTokenColumn.JTI_MAX_LENGTH)
    val expiresAt = datetime(RevokedTokenColumn.EXPIRE_AT)
    val revokedAt = datetime(RevokedTokenColumn.REVOKED_AT)

    override val primaryKey = PrimaryKey(jti)
}