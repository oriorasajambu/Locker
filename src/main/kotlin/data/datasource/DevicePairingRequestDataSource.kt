package id.minion.data.datasource

import id.minion.data.mapper.toDevicePairingRequest
import id.minion.data.table.DevicePairingRequestTable
import id.minion.domain.model.DevicePairingRequest
import id.minion.domain.model.PairingRequestStatus
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

class DevicePairingRequestDataSource {

    suspend fun findActivePendingByDeviceId(deviceId: String): DevicePairingRequest? =
        newSuspendedTransaction(Dispatchers.IO) {
            DevicePairingRequestTable.selectAll()
                .where { (DevicePairingRequestTable.deviceId eq deviceId) and (DevicePairingRequestTable.status eq PairingRequestStatus.PENDING) }
                .orderBy(DevicePairingRequestTable.requestedAt to SortOrder.DESC)
                .limit(1)
                .singleOrNull()
                ?.toDevicePairingRequest()
        }

    suspend fun create(request: DevicePairingRequest): DevicePairingRequest = newSuspendedTransaction(Dispatchers.IO) {
        val insertedId = DevicePairingRequestTable.insert {
            it[userId] = request.userId
            it[deviceId] = request.deviceId
            it[deviceName] = request.deviceName
            it[status] = PairingRequestStatus.PENDING
            it[requestedAt] = LocalDateTime.now()
            it[expiresAt] = LocalDateTime.ofInstant(Instant.ofEpochMilli(request.expiresAt), ZoneId.systemDefault())
        }[DevicePairingRequestTable.id]

        DevicePairingRequestTable.selectAll().where { DevicePairingRequestTable.id eq insertedId }.single()
            .toDevicePairingRequest()
    }

    suspend fun updateStatus(id: Int, status: PairingRequestStatus) = newSuspendedTransaction(Dispatchers.IO) {
        DevicePairingRequestTable.update({ DevicePairingRequestTable.id eq id }) {
            it[DevicePairingRequestTable.status] = status
        }
    }
}