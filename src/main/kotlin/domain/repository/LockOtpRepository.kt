package id.minion.domain.repository

interface LockOtpRepository {
    suspend fun verify(deviceId: String, otp: String): Boolean
}