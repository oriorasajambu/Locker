package id.minion.data.datasource

import id.minion.data.mapper.toDevicePairing
import id.minion.data.table.DevicePairingTable
import id.minion.domain.model.DevicePairing
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import java.time.LocalDateTime

class DevicePairingDataSource {

    suspend fun findByUserAndDevice(userId: Int, deviceId: String): DevicePairing? =
        newSuspendedTransaction(Dispatchers.IO) {
            DevicePairingTable.selectAll()
                .where { (DevicePairingTable.userId eq userId) and (DevicePairingTable.deviceId eq deviceId) }
                .singleOrNull()
                ?.toDevicePairing()
        }

    suspend fun findByUserId(userId: Int): List<DevicePairing> = newSuspendedTransaction(Dispatchers.IO) {
        DevicePairingTable.selectAll().where { DevicePairingTable.userId eq userId }.map { it.toDevicePairing() }
    }

    suspend fun findAllByDeviceId(deviceId: String): List<DevicePairing> = newSuspendedTransaction(Dispatchers.IO) {
        DevicePairingTable.selectAll().where { DevicePairingTable.deviceId eq deviceId }.map { it.toDevicePairing() }
    }

    suspend fun create(pairing: DevicePairing): DevicePairing = newSuspendedTransaction(Dispatchers.IO) {
        val insertedId = DevicePairingTable.insert {
            it[userId] = pairing.userId
            it[deviceId] = pairing.deviceId
            it[deviceName] = pairing.deviceName
            it[isActive] = true
            it[pairedAt] = LocalDateTime.now()
        }[DevicePairingTable.id]

        DevicePairingTable.selectAll().where { DevicePairingTable.id eq insertedId }.single().toDevicePairing()
    }
}