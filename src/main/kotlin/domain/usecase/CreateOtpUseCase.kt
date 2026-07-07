package id.minion.domain.usecase

import id.minion.data.dto.OtpResponse
import id.minion.domain.repository.OtpRepository
import java.security.SecureRandom

class CreateOtpUseCase(private val repository: OtpRepository) {
    suspend operator fun invoke(userId: Int, deviceId: String): OtpResponse {
        val secureCode = String.format("%06d", SecureRandom().nextInt(999999))
        return repository.createOtp(userId, deviceId, secureCode)
    }
}