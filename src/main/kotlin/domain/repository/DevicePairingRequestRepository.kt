package id.minion.domain.repository

import id.minion.domain.model.DevicePairingRequest
import id.minion.domain.model.PairingRequestStatus

interface DevicePairingRequestRepository {
    suspend fun findActivePendingByDeviceId(deviceId: String): DevicePairingRequest?
    suspend fun create(request: DevicePairingRequest): DevicePairingRequest
    suspend fun updateStatus(id: Int, status: PairingRequestStatus): Int
}