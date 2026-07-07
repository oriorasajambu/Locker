package id.minion.data.repository

import id.minion.data.datasource.OtpRemoteDataSource
import id.minion.domain.repository.LockOtpRepository

/**
 * Mirrors the original placeholder behavior — always accepts, for now.
 */
class LockOtpRepositoryImpl(
    private val dataSource: OtpRemoteDataSource
) : LockOtpRepository {
    override suspend fun verify(deviceId: String, otp: String): Boolean {
        // Guard against clean syntax injection or empty inputs
        if (deviceId.isBlank() || otp.isBlank()) return false
        return dataSource.verifyAndConsumeOtp(deviceId, otp)
    }
}