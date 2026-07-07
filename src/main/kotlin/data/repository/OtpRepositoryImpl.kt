package id.minion.data.repository

import id.minion.data.datasource.OtpRemoteDataSource
import id.minion.data.dto.OtpResponse
import id.minion.domain.repository.OtpRepository

class OtpRepositoryImpl(
    private val dataSource: OtpRemoteDataSource
) : OtpRepository {
    override suspend fun createOtp(userId: Int, deviceId: String, code: String): OtpResponse {
        return dataSource.insertOtp(userId, deviceId, code)
    }
}