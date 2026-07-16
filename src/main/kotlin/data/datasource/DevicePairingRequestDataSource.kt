package id.minion.data.datasource

import id.minion.data.dto.DevicePairingRequest
import id.minion.data.mapper.toDevicePairingRequest
import id.minion.data.table.DevicePairingRequestTable
import id.minion.domain.model.PairingRequestStatus
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * Data source for managing device pairing requests.
 *
 * This class handles database interactions related to pairing requests,
 * ensuring all operations are performed within a suspended transaction on the IO dispatcher.
 */
class DevicePairingRequestDataSource {

    /**
     * Finds the most recent active pending pairing request for a given device ID.
     *
     * @param deviceId The ID of the device.
     * @return The DevicePairingRequest object if found, or null otherwise.
     */
    suspend fun findActivePendingByDeviceId(deviceId: String): DevicePairingRequest? =
        newSuspendedTransaction(Dispatchers.IO) {
            DevicePairingRequestTable.selectAll()
                .where { (DevicePairingRequestTable.deviceId eq deviceId) and (DevicePairingRequestTable.status eq PairingRequestStatus.PENDING) }
                .orderBy(DevicePairingRequestTable.requestedAt to SortOrder.DESC)
                .limit(1)
                .singleOrNull()
                ?.toDevicePairingRequest()
        }

    /**
     * Creates a new device pairing request.
     *
     * The request is initially set to PENDING status and the requested time is set to the current time.
     *
     * @param request The DevicePairingRequest object containing the request details.
     * @return The newly created DevicePairingRequest object, including the generated ID.
     */
    suspend fun create(request: DevicePairingRequest): DevicePairingRequest = newSuspendedTransaction(Dispatchers.IO) {
        val insertedId = DevicePairingRequestTable.insert {
            it[userId] = request.userId
            it[deviceId] = request.deviceId
            it[deviceName] = request.deviceName
            it[pin] = request.pin
            it[cmdKey] = request.cmdKey
            it[status] = PairingRequestStatus.PENDING
            it[requestedAt] = LocalDateTime.now(ZoneOffset.UTC)
            it[expiresAt] = LocalDateTime.ofInstant(Instant.ofEpochMilli(request.expiresAt), ZoneOffset.UTC)
        }[DevicePairingRequestTable.id]

        DevicePairingRequestTable.selectAll().where { DevicePairingRequestTable.id eq insertedId }.single()
            .toDevicePairingRequest()
    }

    /**
     * Updates the status of a specific device pairing request.
     *
     * @param id The ID of the pairing request to update.
     * @param status The new status to set for the request.
     */
    suspend fun updateStatus(id: Int, status: PairingRequestStatus) = newSuspendedTransaction(Dispatchers.IO) {
        DevicePairingRequestTable.update({ DevicePairingRequestTable.id eq id }) {
            it[DevicePairingRequestTable.status] = status
        }
    }
}