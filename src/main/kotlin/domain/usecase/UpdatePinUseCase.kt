package id.minion.domain.usecase
import id.minion.i18n.Msg

import id.minion.domain.repository.DevicePairingRepository
import id.minion.domain.repository.LockMessagingRepository
import id.minion.exception.AppException

/**
 * Use case responsible for changing the keypad PIN of an already-paired device.
 *
 * It verifies the device is paired to the requesting user, publishes a signed `update_pin` command
 * to the device, and updates the stored PIN optimistically (the backend applies the same validation
 * as the firmware, so a validated PIN is accepted by the device).
 *
 * @property devicePairRepository Repository for retrieving/updating device pairing information.
 * @property messagingRepository Repository used to publish the signed command.
 */
class UpdatePinUseCase(
    private val devicePairRepository: DevicePairingRepository,
    private val messagingRepository: LockMessagingRepository
) {
    /**
     * Changes the PIN of a device paired to [userId].
     *
     * @param userId The ID of the requesting user (admin).
     * @param deviceId The ID of the target device.
     * @param pin The new keypad PIN (already validated by the caller).
     * @throws AppException.NotFound if the device is not paired to the user.
     */
    suspend operator fun invoke(userId: Int, deviceId: String, pin: String) {
        val device = devicePairRepository.findByUserAndDevice(userId, deviceId)
            ?: throw AppException.NotFound(Msg.DeviceNotFound)
        // Persist first: if the pairing vanished since the lookup (0 rows updated), fail before
        // publishing so we never report success while the stored PIN is unchanged. Idempotent on retry.
        if (!devicePairRepository.updatePin(userId, deviceId, pin)) {
            throw AppException.NotFound(Msg.DeviceNotFound)
        }
        messagingRepository.sendPinUpdate(deviceId, pin, System.currentTimeMillis(), device.cmdKey)
    }
}
