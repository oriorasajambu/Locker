package id.minion.data.mapper

import id.minion.data.table.UserTable
import id.minion.domain.model.User
import org.jetbrains.exposed.sql.ResultRow
import java.time.ZoneOffset

fun ResultRow.toUser() = User(
    id = this[UserTable.id],
    name = this[UserTable.name],
    email = this[UserTable.email],
    role = this[UserTable.role],
    createdAt = this[UserTable.createdAt].toInstant(ZoneOffset.UTC).toEpochMilli()
)