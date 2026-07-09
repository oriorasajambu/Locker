package id.minion.domain.usecase

import id.minion.data.dto.OtpResponse
import id.minion.domain.repository.DevicePairingRepository
import id.minion.domain.repository.OtpRepository
import id.minion.exception.AppException

/**
 * Use case responsible for initiating the OTP creation process for a device.
 *
 * It first verifies that the device is paired to the user before requesting the OTP.
 *
 * @property repository The OtpRepository used to create the OTP.
 * @property devicePairRepository The DevicePairingRepository used to check device existence.
 */
class CreateOtpUseCase(
    private val repository: OtpRepository,
    private val devicePairRepository: DevicePairingRepository
) {
    /**
     * Creates an OTP for a specific user and device.
     *
     * Checks if the device is paired to the user. If not, throws a NotFound exception.
     *
     * @param userId The ID of the user.
     * @param deviceId The ID of the device.
     * @return An OtpResponse containing the generated OTP.
     * @throws AppException.NotFound if the device is not found in the pairing records.
     */
    suspend operator fun invoke(userId: Int, deviceId: String): OtpResponse {
        val devices = devicePairRepository.findAllByDeviceId(deviceId)
        if (devices.isEmpty()) throw AppException.NotFound("device not found")
        return repository.createOtp(userId, deviceId)
    }
}