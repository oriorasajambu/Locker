package id.minion.domain.usecase
import id.minion.i18n.Msg

import id.minion.domain.model.LockAction
import id.minion.domain.repository.DevicePairingRepository
import id.minion.domain.repository.LockMessagingRepository
import id.minion.exception.AppException

/**
 * Use case responsible for sending a lock command to a specific device.
 *
 * It first verifies that the device is paired to the user before sending the command.
 *
 * @property devicePairRepository Repository for retrieving device pairing information.
 * @property repository The LockMessagingRepository used to send the command.
 */
class SendLockCommandUseCase(
    private val devicePairRepository: DevicePairingRepository,
    private val repository: LockMessagingRepository
) {
    /**
     * Sends a lock command to a specific device.
     *
     * Retrieves the device's command key from the pairing record and sends the action
     * via the messaging repository.
     *
     * @param userId The ID of the user initiating the command.
     * @param deviceId The ID of the target device.
     * @param action The lock action to perform (e.g., LOCK, UNLOCK).
     * @throws AppException.BadRequest if the device is not found for the given user.
     */
    suspend operator fun invoke(userId: Int, deviceId: String, action: LockAction) {
        val device = devicePairRepository.findByUserAndDevice(userId, deviceId)
            ?: throw AppException.BadRequest(Msg.DeviceNotFound)
        repository.sendCommand(deviceId, action, System.currentTimeMillis(), device.cmdKey)
    }
}