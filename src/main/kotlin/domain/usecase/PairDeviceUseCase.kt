package id.minion.domain.usecase

import id.minion.domain.model.DevicePairing
import id.minion.domain.model.LogRequest
import id.minion.domain.model.PairingCompletionEvent
import id.minion.domain.model.PairingRequestStatus
import id.minion.domain.repository.DevicePairingMessagingRepository
import id.minion.domain.repository.DevicePairingRepository
import id.minion.domain.repository.DevicePairingRequestRepository
import id.minion.domain.repository.LockLogRepository
import java.time.Instant

/**
 * The ONLY entry point that finalizes a pairing. Triggered exclusively by
 * [DevicePairingMessagingRepository.pairingCompletions] — never called from a route.
 */
class PairDeviceUseCase(
    private val pairingRepository: DevicePairingRepository,
    private val requestRepository: DevicePairingRequestRepository,
    private val messagingRepository: DevicePairingMessagingRepository,
    private val logRepository: LockLogRepository
) {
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

        println("Expires At (Raw): ${pendingRequest.expiresAt}")
        println("Current Time:     ${System.currentTimeMillis()}")
        println("Difference (ms):  ${pendingRequest.expiresAt - System.currentTimeMillis()}")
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
                    deviceName = pendingRequest.deviceName
                )
            )

        requestRepository.updateStatus(pendingRequest.id, PairingRequestStatus.CONFIRMED)
        messagingRepository.publishPaired(pairing.deviceId, pairing.userId, pairing.pairedAt)
        log(event.deviceId, "device_paired", success = true, detail = "userId=${pairing.userId}")
    }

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