package id.minion.data.table

import id.minion.domain.model.UserRole
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime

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