package id.minion.data.repository

import id.minion.data.datasource.DevicePairingRequestDataSource
import id.minion.data.dto.DevicePairingRequest
import id.minion.domain.model.PairingRequestStatus
import id.minion.domain.repository.DevicePairingRequestRepository

/**
 * Implementation of the [DevicePairingRequestRepository] interface.
 *
 * This repository handles data access operations for device pairing requests,
 * delegating database interactions to the [DevicePairingRequestDataSource].
 */
class DevicePairingRequestRepositoryImpl(
    private val dataSource: DevicePairingRequestDataSource
) : DevicePairingRequestRepository {
    /**
     * Finds all active and pending pairing requests associated with a specific device ID.
     *
     * @param deviceId The ID of the device to search for.
     * @return A list of [DevicePairingRequest] objects.
     */
    override suspend fun findActivePendingByDeviceId(deviceId: String) =
        dataSource.findActivePendingByDeviceId(deviceId)

    /**
     * Creates a new device pairing request record.
     *
     * @param request The [DevicePairingRequest] object to be created.
     * @return The created [DevicePairingRequest] object.
     */
    override suspend fun create(request: DevicePairingRequest) = dataSource.create(request)

    /**
     * Updates the status of an existing pairing request.
     *
     * @param id The ID of the pairing request to update.
     * @param status The new [PairingRequestStatus] to set.
     * @return The updated request status.
     */
    override suspend fun updateStatus(id: Int, status: PairingRequestStatus) = dataSource.updateStatus(id, status)
}