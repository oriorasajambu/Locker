package id.minion.domain.usecase

import id.minion.domain.model.DevicePairing
import id.minion.domain.model.LogRequest
import id.minion.domain.model.PairingCompletionEvent
import id.minion.domain.model.PairingRequestStatus
import id.minion.domain.repository.DevicePairingMessagingRepository
import id.minion.domain.repository.DevicePairingRepository
import id.minion.domain.repository.DevicePairingRequestRepository
import id.minion.domain.repository.LockLogRepository
import id.minion.security.CommandSigner
import java.time.Instant

/**
 * Use case responsible for finalizing a device pairing process.
 *
 * This use case is designed to be triggered by the real-time stream of pairing completion events.
 * It handles the business logic of confirming the pairing, creating the pairing record,
 * and logging the event.
 *
 * @property pairingRepository Repository for managing DevicePairing records.
 * @property requestRepository Repository for managing DevicePairingRequest records.
 * @property messagingRepository Repository for publishing pairing completion events.
 * @property logRepository Repository for logging pairing events.
 */
class PairDeviceUseCase(
    private val pairingRepository: DevicePairingRepository,
    private val requestRepository: DevicePairingRequestRepository,
    private val messagingRepository: DevicePairingMessagingRepository,
    private val logRepository: LockLogRepository
) {
    /**
     * Executes the pairing finalization logic based on a completion event.
     *
     * This method is idempotent and handles various failure scenarios (e.g., no pending request,
     * expired request, or device already paired).
     *
     * @param event The PairingCompletionEvent received from the messaging system.
     */
    suspend operator fun invoke(event: PairingCompletionEvent) {
        if (!event.success) {
            log(event.deviceId, "pairing_failed", success = false, detail = event.detail ?: "Device reported failure")
            return
        }

        val pendingRequest = requestRepository.findActivePendingByDeviceId(event.deviceId)
        if (pendingRequest == null) {
            log(
                event.deviceId,
                "pairing_complete_no_pending",
                success = false,
                detail = "No pending request for this device"
            )
            return
        }

        if (pendingRequest.expiresAt < System.currentTimeMillis()) {
            requestRepository.updateStatus(pendingRequest.id, PairingRequestStatus.EXPIRED)
            log(
                event.deviceId,
                "pairing_expired",
                success = false,
                detail = "Confirmation arrived after the pairing window closed"
            )
            return
        }

        // Idempotent: a retained/republished MQTT message shouldn't create a duplicate row.
        val pairing = pairingRepository.findByUserAndDevice(pendingRequest.userId, pendingRequest.deviceId)
            ?: pairingRepository.create(
                DevicePairing(
                    userId = pendingRequest.userId,
                    deviceId = pendingRequest.deviceId,
                    deviceName = pendingRequest.deviceName,
                    cmdKey = CommandSigner.generateCmdKey()
                )
            )

        requestRepository.updateStatus(pendingRequest.id, PairingRequestStatus.CONFIRMED)
        messagingRepository.publishPaired(pairing.deviceId, pairing.userId, pairing.pairedAt, pairing.cmdKey)
        log(
            event.deviceId,
            "device_paired",
            success = true,
            detail = "userId=${pairing.userId},deviceName=${pairing.deviceName}"
        )
    }

    /**
     * Helper function to log events to the LockLogRepository.
     *
     * @param deviceId The ID of the device involved.
     * @param event The name of the event.
     * @param success Whether the event was successful.
     * @param detail Additional details about the event.
     */
    private suspend fun log(deviceId: String, event: String, success: Boolean, detail: String) {
        logRepository.insert(
            LogRequest(
                timeStamp = Instant.now().toString(),
                deviceId = deviceId,
                event = event,
                eventSource = "esp32",
                success = success.toString(),
                detail = detail
            )
        )
    }
}