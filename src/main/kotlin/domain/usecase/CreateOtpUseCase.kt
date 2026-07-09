package id.minion.domain.usecase

import id.minion.data.dto.OtpResponse
import id.minion.domain.repository.DevicePairingRepository
import id.minion.domain.repository.OtpRepository
import id.minion.exception.AppException

class CreateOtpUseCase(
    private val repository: OtpRepository,
    private val devicePairingRepository: DevicePairingRepository
) {
    suspend operator fun invoke(userId: Int, deviceId: String): OtpResponse {
        val devices = devicePairingRepository.findAllByDeviceId(deviceId)
        if (devices.isEmpty()) throw AppException.NotFound("device not found")
        return repository.createOtp(userId, deviceId)
    }
}