package id.minion.data.datasource

import id.minion.data.dto.OtpResponse
import id.minion.data.table.OtpTable
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import org.jetbrains.exposed.sql.update
import java.security.SecureRandom
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * Data source for handling One-Time Password (OTP) operations.
 *
 * This class manages the insertion, verification, and consumption of OTP codes
 * in the database, ensuring all operations are performed within a suspended transaction.
 */
class OtpRemoteDataSource {
    /**
     * Inserts a new OTP code into the database.
     *
     * The OTP is set to expire 5 minutes from the time of insertion and is initially marked as unused.
     *
     * @param userId The ID of the user associated with the OTP.
     * @param deviceId The ID of the device requesting the OTP.
     * @return An OtpResponse object containing the details of the generated OTP.
     */
    suspend fun insertOtp(userId: Int, deviceId: String): OtpResponse = newSuspendedTransaction {
        // Invalidate any still-active OTPs for this device so only the newest code is usable.
        OtpTable.update({ (OtpTable.deviceId eq deviceId) and (OtpTable.isUsed eq false) }) {
            it[isUsed] = true
        }

        val expiryTime = LocalDateTime.now(ZoneOffset.UTC).plusMinutes(5)
        val plainOtpCode = String.format("%06d", SecureRandom().nextInt(1_000_000))

        OtpTable.insert {
            it[OtpTable.userId] = userId
            it[OtpTable.deviceId] = deviceId
            it[OtpTable.code] = plainOtpCode
            it[OtpTable.expiresAt] = expiryTime
            it[OtpTable.isUsed] = false
        }[OtpTable.id]

        OtpResponse(
            deviceId = deviceId,
            code = plainOtpCode,
            expiresAt = expiryTime.toString(),
            isUsed = false
        )
    }

    /**
     * Verifies a provided OTP code and consumes it if valid.
     *
     * An OTP is considered valid if:
     * 1. It matches the provided code.
     * 2. It belongs to the specified device.
     * 3. It has not been used previously.
     * 4. It has not expired.
     *
     * If valid, the OTP is marked as used in the database.
     *
     * @param deviceId The ID of the device.
     * @param providedCode The OTP code provided by the user/device.
     * @return True if the OTP was valid and consumed, false otherwise.
     */
    suspend fun verifyAndConsumeOtp(deviceId: String, providedCode: String): Boolean = newSuspendedTransaction {
        val now = LocalDateTime.now(ZoneOffset.UTC)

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