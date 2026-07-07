package id.minion.data.table

import id.minion.data.table.UserTable.createdAt
import id.minion.data.table.UserTable.email
import id.minion.data.table.UserTable.id
import id.minion.data.table.UserTable.isActive
import id.minion.data.table.UserTable.name
import id.minion.data.table.UserTable.role
import id.minion.data.table.UserTable.updatedAt
import id.minion.domain.model.UserRole
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime

/**
 * Exposed SQL table definition for the 'users' table.
 *
 * This table stores user information in the database.
 *
 * @property id The unique identifier of the user (Primary Key).
 * @property name The full name of the user.
 * @property email The unique email address of the user.
 * @property role The role of the user, defined by [UserRole].
 * @property isActive Indicates whether the user account is currently active.
 * @property createdAt The timestamp when the user record was created.
 * @property updatedAt The timestamp when the user record was last updated (nullable).
 */
object UserTable : Table(UserColumn.USERS) {
    val id = integer(UserColumn.ID).autoIncrement()
    val name = varchar(UserColumn.NAME, UserColumn.MAX_NAME_LENGTH)
    val email = varchar(UserColumn.EMAIL, UserColumn.MAX_EMAIL_LENGTH).uniqueIndex()
    val passwordHash = varchar(UserColumn.PASSWORD_HASH, UserColumn.MAX_PASSWORD_HASH_LENGTH)
    val referralCode = varchar(UserColumn.REFERRAL_CODE, UserColumn.REFERRAL_CODE_LENGTH).uniqueIndex().nullable()
    val referredById = integer(UserColumn.REFERRED_BY_ID).references(id).nullable()
    val role = enumerationByName(UserColumn.ROLE, UserColumn.MAX_ROLE_LENGTH, UserRole::class)
    val isActive = bool(UserColumn.IS_ACTIVE).default(true)
    val createdAt = datetime(UserColumn.CREATED_AT)
    val updatedAt = datetime(UserColumn.UPDATED_AT).nullable()

    override val primaryKey = PrimaryKey(id)
}