package id.minion.data.repository

import id.minion.data.datasource.OtpRemoteDataSource
import id.minion.domain.repository.LockOtpRepository

/**
 * Implementation of [LockOtpRepository] that handles OTP verification.
 *
 * This implementation delegates the verification and consumption of the OTP
 * to the [OtpRemoteDataSource].
 *
 * @property dataSource The remote data source used for OTP operations.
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