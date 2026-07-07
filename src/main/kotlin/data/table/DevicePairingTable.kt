package id.minion.data.table

import id.minion.data.table.DevicePairingTable.deviceId
import id.minion.data.table.DevicePairingTable.userId
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime

/**
 * @property deviceId No longer unique alone — a lock can now belong to multiple users
 * (e.g. family members). The unique constraint is [userId] + [deviceId] together.
 */
object DevicePairingTable : Table(DevicePairingColumn.DEVICE_PAIRINGS) {
    val id = integer(DevicePairingColumn.ID).autoIncrement()
    val userId = integer(DevicePairingColumn.USER_ID).references(UserTable.id)
    val deviceId = varchar(DevicePairingColumn.DEVICE_ID, DevicePairingColumn.MAX_DEVICE_ID_LENGTH)
    val deviceName = varchar(DevicePairingColumn.DEVICE_NAME, DevicePairingColumn.MAX_DEVICE_NAME_LENGTH).nullable()
    val isActive = bool(DevicePairingColumn.IS_ACTIVE).default(true)
    val pairedAt = datetime(DevicePairingColumn.PAIRED_AT)

    override val primaryKey = PrimaryKey(id)

    init {
        uniqueIndex(userId, deviceId)
    }
}