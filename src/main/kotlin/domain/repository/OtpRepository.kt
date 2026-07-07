package id.minion.domain.repository

import id.minion.data.dto.OtpResponse

interface OtpRepository {
    suspend fun createOtp(userId: Int, deviceId: String, code: String): OtpResponse
}