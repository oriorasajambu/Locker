package id.minion.data.table

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime

object OtpTable : Table(OtpColumn.OTPS) {
    val id = integer(OtpColumn.ID).autoIncrement()
    val userId = integer(OtpColumn.USER_ID).references(UserTable.id)
    val deviceId = varchar(OtpColumn.DEVICE_ID, 255)
    val code = varchar(OtpColumn.CODE, 6)
    val expiresAt = datetime(OtpColumn.EXPIRES_AT)
    val isUsed = bool(OtpColumn.IS_USED).default(false)
    override val primaryKey = PrimaryKey(id)
}