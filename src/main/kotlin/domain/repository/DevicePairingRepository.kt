package id.minion.domain.repository

import id.minion.domain.model.DevicePairing

interface DevicePairingRepository {
    suspend fun findByUserAndDevice(userId: Int, deviceId: String): DevicePairing?
    suspend fun findByUserId(userId: Int): List<DevicePairing>
    suspend fun findAllByDeviceId(deviceId: String): List<DevicePairing>
    suspend fun create(pairing: DevicePairing): DevicePairing
}