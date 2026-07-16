package id.minion.data.table

import id.minion.data.table.DevicePairingTable.deviceId
import id.minion.data.table.DevicePairingTable.userId
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime

/**
 * Exposed SQL table definition for the 'device_pairings' table.
 *
 * This table links users to their registered devices, managing the relationship
 * between a user account and a physical lock device.
 *
 * @property id The unique identifier of the pairing record (Primary Key).
 * @property userId The ID of the user who owns the device.
 * @property deviceId The unique identifier of the device.
 * @property deviceName The human-readable name assigned to the device.
 * @property cmdKey The command key used for device communication.
 * @property isActive Flag indicating if the pairing is currently active.
 * @property pairedAt The timestamp when the device was successfully paired.
 */
object DevicePairingTable : Table(DevicePairingColumn.DEVICE_PAIRINGS) {
    val id = integer(DevicePairingColumn.ID).autoIncrement()
    val userId = integer(DevicePairingColumn.USER_ID).references(UserTable.id)
    val deviceId = varchar(DevicePairingColumn.DEVICE_ID, DevicePairingColumn.MAX_DEVICE_ID_LENGTH)
    val deviceName = varchar(DevicePairingColumn.DEVICE_NAME, DevicePairingColumn.MAX_DEVICE_NAME_LENGTH).nullable()
    val cmdKey = varchar(DevicePairingColumn.CMD_KEY, DevicePairingColumn.MAX_CMD_KEY_LENGTH)
    val isActive = bool(DevicePairingColumn.IS_ACTIVE).default(true)
    val pin = varchar(DevicePairingColumn.PIN, DevicePairingColumn.MAX_PIN_LENGTH)
    val pairedAt = datetime(DevicePairingColumn.PAIRED_AT)

    // Last accepted incoming (ESP32 → backend) guest_pin nonce; resets to 0 on a fresh pairing.
    val lastNonce = long(DevicePairingColumn.LAST_NONCE).default(0)

    override val primaryKey = PrimaryKey(id)

    init {
        // Ensures a user can only pair a specific device once.
        uniqueIndex(userId, deviceId)
    }
}