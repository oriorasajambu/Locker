package id.minion.data.table

import id.minion.data.table.DevicePairingRequestTable.expiresAt
import id.minion.data.table.DevicePairingRequestTable.status
import id.minion.domain.model.PairingRequestStatus
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime

/**
 * A user's declared intent to pair with a device, awaiting the device's own
 * MQTT confirmation. Bridges "which user" (app knows) to "which device is done
 * pairing" (ESP32 knows) — the two sides of this flow that never otherwise meet.
 *
 * @property status PENDING → CONFIRMED (device confirmed) or EXPIRED (window passed).
 * @property expiresAt Pairing window cutoff — keeps a forgotten "add device" tap
 * from silently claiming a device days later.
 */
object DevicePairingRequestTable : Table(DevicePairingRequestColumn.DEVICE_PAIRING_REQUESTS) {
    val id = integer(DevicePairingRequestColumn.ID).autoIncrement()
    val userId = integer(DevicePairingRequestColumn.USER_ID).references(UserTable.id)
    val deviceId = varchar(DevicePairingRequestColumn.DEVICE_ID, DevicePairingRequestColumn.MAX_DEVICE_ID_LENGTH)
    val deviceName =
        varchar(DevicePairingRequestColumn.DEVICE_NAME, DevicePairingRequestColumn.MAX_DEVICE_NAME_LENGTH).nullable()
    val status = enumerationByName(
        DevicePairingRequestColumn.STATUS,
        DevicePairingRequestColumn.MAX_STATUS_LENGTH,
        PairingRequestStatus::class
    )
    val requestedAt = datetime(DevicePairingRequestColumn.REQUESTED_AT)
    val expiresAt = datetime(DevicePairingRequestColumn.EXPIRES_AT)

    override val primaryKey = PrimaryKey(id)
}