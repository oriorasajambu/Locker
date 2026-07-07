package id.minion.data.mapper

import id.minion.data.table.UserLogTable
import id.minion.data.table.UserTable
import id.minion.domain.model.User
import id.minion.domain.model.UserLog
import org.jetbrains.exposed.sql.ResultRow
import java.time.ZoneOffset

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

fun ResultRow.toUserLog() = UserLog(
    id = this[UserLogTable.id],
    userId = this[UserLogTable.userId],
    action = this[UserLogTable.action],
)