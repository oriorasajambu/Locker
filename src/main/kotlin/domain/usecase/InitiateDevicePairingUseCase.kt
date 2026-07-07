package id.minion.domain.usecase

import id.minion.domain.model.DevicePairingRequest
import id.minion.domain.repository.DevicePairingRepository
import id.minion.domain.repository.DevicePairingRequestRepository
import id.minion.exception.AppException

/** Triggered by the authenticated user tapping "Add Device" in the app. */
class InitiateDevicePairingUseCase(
    private val pairingRepository: DevicePairingRepository,
    private val requestRepository: DevicePairingRequestRepository
) {
    suspend operator fun invoke(userId: Int, deviceId: String, deviceName: String?): DevicePairingRequest {
        pairingRepository.findByUserAndDevice(userId, deviceId)?.let {
            throw AppException.Conflict("You have already paired device '$deviceId'")
        }

        requestRepository.findActivePendingByDeviceId(deviceId)?.let { existing ->
            if (existing.userId != userId) {
                throw AppException.Conflict("Device '$deviceId' is currently being paired by another user")
            }
        }

        return requestRepository.create(
            DevicePairingRequest(
                userId = userId,
                deviceId = deviceId,
                deviceName = deviceName?.trim(),
                expiresAt = System.currentTimeMillis() + PAIRING_WINDOW_MS
            )
        )
    }

    companion object {
        private const val PAIRING_WINDOW_MS = 5 * 60 * 1000L // 5-minute pairing window
    }
}