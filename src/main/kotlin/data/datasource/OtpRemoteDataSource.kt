package id.minion.data.datasource

import id.minion.data.dto.OtpResponse
import id.minion.data.table.OtpTable
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import org.jetbrains.exposed.sql.update
import java.time.LocalDateTime

class OtpRemoteDataSource {
    suspend fun insertOtp(userId: Int, deviceId: String, generatedCode: String): OtpResponse = newSuspendedTransaction {
        val expiryTime = LocalDateTime.now().plusMinutes(5)

        val insertedStatement = OtpTable.insert {
            it[OtpTable.userId] = userId
            it[OtpTable.deviceId] = deviceId
            it[OtpTable.code] = generatedCode
            it[OtpTable.expiresAt] = expiryTime
            it[OtpTable.isUsed] = false
        }

        // Retrieve the auto-generated integer ID
        val generatedId = insertedStatement[OtpTable.id]

        OtpResponse(
            deviceId = deviceId, code = generatedCode, expiresAt = expiryTime.toString(), isUsed = false
        )
    }

    suspend fun verifyAndConsumeOtp(deviceId: String, providedCode: String): Boolean = newSuspendedTransaction {
        val now = LocalDateTime.now()

        val otpRow = OtpTable.selectAll().where {
            (OtpTable.deviceId eq deviceId) and
            (OtpTable.code eq providedCode) and
            (OtpTable.isUsed eq false) and
            (OtpTable.expiresAt greater now)
        }.singleOrNull()

        if (otpRow != null) {
            val otpId = otpRow[OtpTable.id]

            // Fixed syntax for update condition
            OtpTable.update({ OtpTable.id eq otpId }) {
                it[isUsed] = true
            }
            true
        } else {
            false
        }
    }
}