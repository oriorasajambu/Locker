package id.minion.domain.repository

import id.minion.domain.model.DevicePairing

/**
 * Repository for managing device pairing records.
 *
 * This interface handles the storage and retrieval of user-device pairing information.
 */
interface DevicePairingRepository {
    /**
     * Finds a specific device pairing record for a given user and device.
     *
     * @param userId The ID of the user.
     * @param deviceId The ID of the device.
     * @return The DevicePairing object, or null if no pairing is found.
     */
    suspend fun findByUserAndDevice(userId: Int, deviceId: String): DevicePairing?

    /**
     * Retrieves all devices paired to a specific user.
     *
     * @param userId The ID of the user.
     * @return A list of DevicePairing objects associated with the user.
     */
    suspend fun findByUserId(userId: Int): List<DevicePairing>

    /**
     * Retrieves all users who have paired a specific device.
     *
     * @param deviceId The ID of the device.
     * @return A list of DevicePairing objects associated with the device.
     */
    suspend fun findAllByDeviceId(deviceId: String): List<DevicePairing>

    /**
     * Creates a new device pairing record.
     *
     * @param pairing The DevicePairing object to be saved.
     * @return The created DevicePairing object.
     */
    suspend fun create(pairing: DevicePairing): DevicePairing

    /**
     * Updates the stored keypad PIN for a device paired to a specific user.
     *
     * @param userId The ID of the user who owns the pairing.
     * @param deviceId The ID of the device.
     * @param pin The new keypad PIN.
     * @return True if a matching pairing row was updated.
     */
    suspend fun updatePin(userId: Int, deviceId: String, pin: String): Boolean

    /**
     * Records the last accepted incoming guest_pin nonce for a device pairing.
     *
     * @param userId The ID of the user who owns the pairing.
     * @param deviceId The ID of the device.
     * @param nonce The nonce just accepted.
     * @return True if a matching pairing row was updated.
     */
    suspend fun updateLastNonce(userId: Int, deviceId: String, nonce: Long): Boolean
}