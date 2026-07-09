package id.minion.domain.repository

import id.minion.data.dto.DevicePairingRequest
import id.minion.domain.model.PairingRequestStatus

/**
 * Repository for managing device pairing requests.
 *
 * This interface handles the lifecycle of pairing requests, from creation to confirmation/expiration.
 */
interface DevicePairingRequestRepository {
    /**
     * Finds an active, pending pairing request for a specific device.
     *
     * @param deviceId The ID of the device.
     * @return The DevicePairingRequest object, or null if no active request is found.
     */
    suspend fun findActivePendingByDeviceId(deviceId: String): DevicePairingRequest?

    /**
     * Creates a new device pairing request.
     *
     * @param request The DevicePairingRequest object to be saved.
     * @return The created DevicePairingRequest object.
     */
    suspend fun create(request: DevicePairingRequest): DevicePairingRequest

    /**
     * Updates the status of an existing pairing request.
     *
     * @param id The ID of the pairing request.
     * @param status The new status (e.g., CONFIRMED, EXPIRED).
     * @return The number of rows affected by the update.
     */
    suspend fun updateStatus(id: Int, status: PairingRequestStatus): Int
}