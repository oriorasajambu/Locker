package id.minion.data.table

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime

/**
 * Exposed SQL table definition for the 'revoked_tokens' table.
 *
 * This table stores the JSON Token Identifiers (JTIs) of tokens that have been
 * explicitly revoked, preventing their use even if they haven't expired.
 *
 * @property jti The JSON Token Identifier of the revoked token (Primary Key).
 * @property expiresAt The timestamp when the token was originally set to expire.
 * @property revokedAt The timestamp when the token was revoked.
 */
object RevokedTokenTable : Table(RevokedTokenColumn.REVOKED_TOKENS) {
    val jti = varchar(RevokedTokenColumn.JTI, RevokedTokenColumn.JTI_MAX_LENGTH)
    val expiresAt = datetime(RevokedTokenColumn.EXPIRE_AT)
    val revokedAt = datetime(RevokedTokenColumn.REVOKED_AT)

    override val primaryKey = PrimaryKey(jti)
}