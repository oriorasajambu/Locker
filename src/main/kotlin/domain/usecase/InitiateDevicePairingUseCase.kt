package id.minion.domain.usecase
import id.minion.i18n.Msg

import id.minion.data.dto.DevicePairingRequest
import id.minion.domain.repository.DevicePairingMessagingRepository
import id.minion.domain.repository.DevicePairingRepository
import id.minion.domain.repository.DevicePairingRequestRepository
import id.minion.exception.AppException
import id.minion.security.CommandSigner

/**
 * Use case responsible for initiating the device pairing process.
 *
 * This is the entry point for a user wanting to pair a new device. It checks for
 * existing pairings and pending requests to ensure a clean pairing flow.
 *
 * @property pairingRepository Repository for retrieving existing device pairings.
 * @property requestRepository Repository for managing pairing requests.
 */
class InitiateDevicePairingUseCase(
    private val pairingRepository: DevicePairingRepository,
    private val requestRepository: DevicePairingRequestRepository,
    private val messagingRepository: DevicePairingMessagingRepository,
) {
    /**
     * Initiates a new device pairing request.
     *
     * Checks if the device is already paired to the user. It also checks if there is
     * an existing pending request for the device, ensuring only one pairing attempt
     * is active at a time.
     *
     * @param userId The ID of the user initiating the pairing.
     * @param deviceId The ID of the device to be paired.
     * @param deviceName The optional name of the device.
     * @return The created DevicePairingRequest object.
     * @throws AppException.Conflict if the device is already paired to the user.
     * @throws AppException.Conflict if the device is currently being paired by another user.
     */
    suspend operator fun invoke(
        userId: Int,
        deviceId: String,
        deviceName: String?,
        pin: String
    ): DevicePairingRequest {
        pairingRepository.findByUserAndDevice(userId, deviceId)?.let {
            throw AppException.Conflict(Msg.DeviceAlreadyPaired(deviceId))
        }

        requestRepository.findActivePendingByDeviceId(deviceId)?.let { existing ->
            if (existing.userId != userId) {
                throw AppException.Conflict(Msg.DeviceBeingPaired(deviceId))
            }
        }

        val cmdKey = CommandSigner.generateCmdKey()
        val request = requestRepository.create(
            DevicePairingRequest(
                userId = userId,
                deviceId = deviceId,
                deviceName = deviceName?.trim(),
                pin = pin,
                cmdKey = cmdKey,
                expiresAt = System.currentTimeMillis() + PAIRING_WINDOW_MS
            )
        )

        messagingRepository.publishPaired(
            deviceId,
            userId,
            System.currentTimeMillis(),
            cmdKey,
            pin
        )

        return request
    }

    companion object {
        private const val PAIRING_WINDOW_MS = 10 * 60 * 1000L // 10 minutes pairing window
    }
}