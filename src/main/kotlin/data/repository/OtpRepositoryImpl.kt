package id.minion.data.repository

import id.minion.data.datasource.OtpRemoteDataSource
import id.minion.data.dto.OtpResponse
import id.minion.domain.repository.OtpRepository

/**
 * Implementation of [OtpRepository] that handles OTP creation and retrieval.
 *
 * This implementation delegates the OTP operations to the [OtpRemoteDataSource].
 *
 * @property dataSource The remote data source used for OTP operations.
 */
class OtpRepositoryImpl(
    private val dataSource: OtpRemoteDataSource
) : OtpRepository {
    /**
     * Creates and stores a new OTP for a given user and device.
     *
     * @param userId The ID of the user.
     * @param deviceId The ID of the device.
     * @return The OTP response containing the generated OTP details.
     */
    override suspend fun createOtp(userId: Int, deviceId: String): OtpResponse {
        return dataSource.insertOtp(userId, deviceId)
    }
}