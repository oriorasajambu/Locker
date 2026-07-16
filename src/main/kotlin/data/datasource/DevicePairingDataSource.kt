package id.minion.data.datasource

import id.minion.data.mapper.toDevicePairing
import id.minion.data.table.DevicePairingTable
import id.minion.domain.model.DevicePairing
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * Data source for managing device pairing records.
 *
 * This class handles database interactions related to device pairings,
 * ensuring all operations are performed within a suspended transaction on the IO dispatcher.
 */
class DevicePairingDataSource {

    /**
     * Finds a specific device pairing record for a given user and device ID.
     *
     * @param userId The ID of the user.
     * @param deviceId The ID of the device.
     * @return The DevicePairing object if found, or null otherwise.
     */
    suspend fun findByUserAndDevice(userId: Int, deviceId: String): DevicePairing? =
        newSuspendedTransaction(Dispatchers.IO) {
            DevicePairingTable.selectAll()
                .where { (DevicePairingTable.userId eq userId) and (DevicePairingTable.deviceId eq deviceId) }
                .singleOrNull()
                ?.toDevicePairing()
        }

    /**
     * Retrieves a list of all device pairings associated with a specific user ID.
     *
     * @param userId The ID of the user.
     * @return A list of DevicePairing objects for the given user.
     */
    suspend fun findByUserId(userId: Int): List<DevicePairing> = newSuspendedTransaction(Dispatchers.IO) {
        DevicePairingTable.selectAll().where { DevicePairingTable.userId eq userId }.map { it.toDevicePairing() }
    }

    /**
     * Retrieves a list of all device pairings associated with a specific device ID.
     *
     * @param deviceId The ID of the device.
     * @return A list of DevicePairing objects for the given device.
     */
    suspend fun findAllByDeviceId(deviceId: String): List<DevicePairing> = newSuspendedTransaction(Dispatchers.IO) {
        DevicePairingTable.selectAll().where { DevicePairingTable.deviceId eq deviceId }.map { it.toDevicePairing() }
    }

    /**
     * Creates a new device pairing record in the database.
     *
     * The pairing is automatically marked as active and the pairing time is set to the current time.
     *
     * @param pairing The DevicePairing object containing the pairing details.
     * @return The newly created DevicePairing object, including the generated ID.
     */
    suspend fun create(pairing: DevicePairing): DevicePairing = newSuspendedTransaction(Dispatchers.IO) {
        val insertedId = DevicePairingTable.insert {
            it[userId] = pairing.userId
            it[deviceId] = pairing.deviceId
            it[deviceName] = pairing.deviceName
            it[cmdKey] = pairing.cmdKey
            it[pin] = pairing.pin
            it[isActive] = true
            it[pairedAt] = LocalDateTime.now(ZoneOffset.UTC)
        }[DevicePairingTable.id]

        DevicePairingTable.selectAll().where { DevicePairingTable.id eq insertedId }.single().toDevicePairing()
    }
}