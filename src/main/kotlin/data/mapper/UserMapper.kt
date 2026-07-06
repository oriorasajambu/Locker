package id.minion.data.mapper

import id.minion.data.table.UserTable
import id.minion.data.table.UserLogTable
import id.minion.domain.model.User
import id.minion.domain.model.UserLog
import org.jetbrains.exposed.sql.ResultRow
import java.time.ZoneOffset

fun ResultRow.toUser() = User(
    id = this[UserTable.id],
    name = this[UserTable.name],
    email = this[UserTable.email],
    role = this[UserTable.role],
    createdAt = this[UserTable.createdAt].toInstant(ZoneOffset.UTC).toEpochMilli()
)

fun ResultRow.toUserLog() = UserLog(
    id = this[UserLogTable.id],
    userId = this[UserLogTable.userId],
    action = this[UserLogTable.action],
)