package id.minion.data.table

import id.minion.data.table.DevicePairingRequestTable.expiresAt
import id.minion.data.table.DevicePairingRequestTable.status
import id.minion.domain.model.PairingRequestStatus
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime

/**
 * Exposed SQL table definition for the 'device_pairing_requests' table.
 *
 * This table tracks the state of a user's request to pair a new device,
 * bridging the gap between the mobile application's request and the
 * device's eventual MQTT confirmation.
 *
 * @property id The unique identifier of the pairing request (Primary Key).
 * @property userId The ID of the user who initiated the pairing request.
 * @property deviceId The ID of the device being requested for pairing.
 * @property deviceName The optional human-readable name for the device.
 * @property status The current state of the pairing request (e.g., PENDING, CONFIRMED, EXPIRED).
 * @property requestedAt The timestamp when the pairing request was made.
 * @property expiresAt The timestamp after which the request is considered stale and should be discarded.
 */
object DevicePairingRequestTable : Table(DevicePairingRequestColumn.DEVICE_PAIRING_REQUESTS) {
    val id = integer(DevicePairingRequestColumn.ID).autoIncrement()
    val userId = integer(DevicePairingRequestColumn.USER_ID).references(UserTable.id)
    val deviceId = varchar(DevicePairingRequestColumn.DEVICE_ID, DevicePairingRequestColumn.MAX_DEVICE_ID_LENGTH)
    val deviceName =
        varchar(DevicePairingRequestColumn.DEVICE_NAME, DevicePairingRequestColumn.MAX_DEVICE_NAME_LENGTH).nullable()
    val pin = varchar(DevicePairingRequestColumn.PIN, DevicePairingRequestColumn.MAX_PIN_LENGTH)
    val cmdKey = varchar(DevicePairingRequestColumn.CMD_KEY, DevicePairingRequestColumn.MAX_CMD_KEY_LENGTH)
    val status = enumerationByName(
        DevicePairingRequestColumn.STATUS,
        DevicePairingRequestColumn.MAX_STATUS_LENGTH,
        PairingRequestStatus::class
    )
    val requestedAt = datetime(DevicePairingRequestColumn.REQUESTED_AT)
    val expiresAt = datetime(DevicePairingRequestColumn.EXPIRES_AT)

    override val primaryKey = PrimaryKey(id)
}