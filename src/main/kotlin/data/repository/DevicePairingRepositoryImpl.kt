package id.minion.data.repository

import id.minion.data.datasource.DevicePairingDataSource
import id.minion.domain.model.DevicePairing
import id.minion.domain.repository.DevicePairingRepository

/**
 * Implementation of the [DevicePairingRepository] interface.
 *
 * This repository acts as the data access layer for device pairing entities,
 * delegating database operations to the [DevicePairingDataSource].
 */
class DevicePairingRepositoryImpl(
    private val dataSource: DevicePairingDataSource
) : DevicePairingRepository {
    /**
     * Finds a specific device pairing record based on the user ID and device ID.
     *
     * @param userId The ID of the user.
     * @param deviceId The ID of the device.
     * @return The [DevicePairing] object if found, otherwise null.
     */
    override suspend fun findByUserAndDevice(userId: Int, deviceId: String) =
        dataSource.findByUserAndDevice(userId, deviceId)

    /**
     * Finds all device pairing records associated with a given user ID.
     *
     * @param userId The ID of the user.
     * @return A list of [DevicePairing] objects.
     */
    override suspend fun findByUserId(userId: Int) = dataSource.findByUserId(userId)

    /**
     * Finds all device pairing records associated with a given device ID.
     *
     * @param deviceId The ID of the device.
     * @return A list of [DevicePairing] objects.
     */
    override suspend fun findAllByDeviceId(deviceId: String) = dataSource.findAllByDeviceId(deviceId)

    /**
     * Creates a new device pairing record in the database.
     *
     * @param pairing The [DevicePairing] object to be saved.
     * @return The saved [DevicePairing] object.
     */
    override suspend fun create(pairing: DevicePairing) = dataSource.create(pairing)

    /**
     * Updates the stored keypad PIN for a device paired to a specific user.
     */
    override suspend fun updatePin(userId: Int, deviceId: String, pin: String) =
        dataSource.updatePin(userId, deviceId, pin)

    /**
     * Records the last accepted incoming guest_pin nonce for a device pairing.
     */
    override suspend fun updateLastNonce(userId: Int, deviceId: String, nonce: Long) =
        dataSource.updateLastNonce(userId, deviceId, nonce)
}