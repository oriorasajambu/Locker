package id.minion.data.table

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
 * @property role The role of the user, defined by {@link UserRole}.
 * @property isActive Indicates whether the user account is currently active.
 * @property createdAt The timestamp when the user record was created.
 * @property updatedAt The timestamp when the user record was last updated (nullable).
 */
object UserTable : Table("users") {
    val id        = integer("id").autoIncrement()
    val name      = varchar("name", 100)
    val email     = varchar("email", 255).uniqueIndex()
    val role      = enumerationByName("role", 20, UserRole::class)
    val isActive  = bool("is_active").default(true)
    val createdAt = datetime("created_at")
    val updatedAt = datetime("updated_at").nullable()

    override val primaryKey = PrimaryKey(id)
}