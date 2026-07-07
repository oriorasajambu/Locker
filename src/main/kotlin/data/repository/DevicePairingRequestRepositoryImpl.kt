package id.minion.data.repository

import id.minion.data.datasource.DevicePairingRequestDataSource
import id.minion.domain.model.DevicePairingRequest
import id.minion.domain.model.PairingRequestStatus
import id.minion.domain.repository.DevicePairingRequestRepository

class DevicePairingRequestRepositoryImpl(
    private val dataSource: DevicePairingRequestDataSource
) : DevicePairingRequestRepository {
    override suspend fun findActivePendingByDeviceId(deviceId: String) = dataSource.findActivePendingByDeviceId(deviceId)
    override suspend fun create(request: DevicePairingRequest) = dataSource.create(request)
    override suspend fun updateStatus(id: Int, status: PairingRequestStatus) = dataSource.updateStatus(id, status)
}