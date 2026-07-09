package id.minion.data.table

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime

/**
 * Exposed SQL table definition for the 'otps' table.
 *
 * This table stores One-Time Password (OTP) records used for device pairing and authentication.
 *
 * @property id The unique identifier of the OTP record (Primary Key).
 * @property userId The ID of the user associated with the OTP.
 * @property deviceId The ID of the device for which the OTP is valid.
 * @property code The 6-digit OTP code.
 * @property expiresAt The timestamp when the OTP expires.
 * @property isUsed Flag indicating if the OTP has been consumed.
 */
object OtpTable : Table(OtpColumn.OTPS) {
    val id = integer(OtpColumn.ID).autoIncrement()
    val userId = integer(OtpColumn.USER_ID).references(UserTable.id)
    val deviceId = varchar(OtpColumn.DEVICE_ID, 255)
    val code = varchar(OtpColumn.CODE, 6)
    val expiresAt = datetime(OtpColumn.EXPIRES_AT)
    val isUsed = bool(OtpColumn.IS_USED).default(false)
    override val primaryKey = PrimaryKey(id)
}