package id.minion.data.repository

import id.minion.data.datasource.DevicePairingDataSource
import id.minion.domain.model.DevicePairing
import id.minion.domain.repository.DevicePairingRepository

class DevicePairingRepositoryImpl(
    private val dataSource: DevicePairingDataSource
) : DevicePairingRepository {
    override suspend fun findByUserAndDevice(userId: Int, deviceId: String) = dataSource.findByUserAndDevice(userId, deviceId)
    override suspend fun findByUserId(userId: Int) = dataSource.findByUserId(userId)
    override suspend fun findAllByDeviceId(deviceId: String) = dataSource.findAllByDeviceId(deviceId)
    override suspend fun create(pairing: DevicePairing) = dataSource.create(pairing)
}