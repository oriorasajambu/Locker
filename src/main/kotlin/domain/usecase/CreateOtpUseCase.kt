package id.minion.domain.usecase
import id.minion.i18n.Msg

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
     * Creates an OTP for a device paired to the requesting user.
     *
     * The device must be paired to [userId] (the authenticated admin), so an admin can only
     * issue OTPs for their own devices — not for devices belonging to another user. The ADMIN
     * role requirement is enforced at the route layer.
     *
     * @param userId The ID of the requesting user (admin).
     * @param deviceId The ID of the device.
     * @return An OtpResponse containing the generated OTP.
     * @throws AppException.NotFound if the device is not paired to the requesting user.
     */
    suspend operator fun invoke(userId: Int, deviceId: String): OtpResponse {
        devicePairRepository.findByUserAndDevice(userId, deviceId)
            ?: throw AppException.NotFound(Msg.DeviceNotFound)
        return repository.createOtp(userId, deviceId)
    }
}