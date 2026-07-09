package id.minion.data.mapper

import id.minion.data.table.UserTable
import id.minion.domain.model.User
import org.jetbrains.exposed.sql.ResultRow
import java.time.ZoneOffset

/**
 * Provides utility functions for mapping data between database rows and the domain model
 * for user entities.
 */

/**
 * Converts an Exposed SQL [ResultRow] into a [User] domain model.
 *
 * This function maps the database fields from the `UserTable` to the internal
 * domain representation of the user.
 *
 * @receiver The SQL result row containing user data.
 * @return A fully populated [User] object.
 */
fun ResultRow.toUser() = User(
    id = this[UserTable.id],
    name = this[UserTable.name],
    email = this[UserTable.email],
    passwordHash = this[UserTable.passwordHash],
    referralCode = this[UserTable.referralCode],
    referredById = this[UserTable.referredById],
    role = this[UserTable.role],
    isActive = this[UserTable.isActive],
    createdAt = this[UserTable.createdAt].toInstant(ZoneOffset.UTC).toEpochMilli(),
    updatedAt = this[UserTable.updatedAt]?.toInstant(ZoneOffset.UTC)?.toEpochMilli()
)