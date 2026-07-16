package id.minion.domain.usecase

import id.minion.domain.model.LockAction
import id.minion.domain.model.LogRequest
import id.minion.domain.model.OtpVerificationRequest
import id.minion.domain.repository.*
import id.minion.security.CommandSigner
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import org.slf4j.LoggerFactory
import java.time.Instant

/**
 * The central messaging handler use case.
 *
 * This use case acts as the main listener for all real-time events from the messaging system
 * (logs, state updates, OTP requests, pairing completions) and orchestrates the corresponding
 * business logic.
 *
 * @property repository The LockMessagingRepository providing access to event streams.
 * @property devicePairRepository Repository for retrieving device pairing information.
 * @property otpRepository Repository for verifying OTPs.
 * @property logRepository Repository for persisting log requests.
 * @property devicePairingMessagingRepository Repository for handling pairing completion events.
 * @property pairDevice The use case responsible for finalizing a pairing.
 */
class StartLockMessagingUseCase(
    private val repository: LockMessagingRepository,
    private val devicePairRepository: DevicePairingRepository,
    private val otpRepository: LockOtpRepository,
    private val logRepository: LockLogRepository,
    private val devicePairingMessagingRepository: DevicePairingMessagingRepository,
    private val pairDevice: PairDeviceUseCase
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    /**
     * Starts the event collection and processing loops.
     *
     * This method launches concurrent coroutines to listen to various SharedFlows
     * and executes the necessary business logic upon receiving an event.
     *
     * @return A scope that manages the lifecycle of the listening coroutines.
     */
    suspend fun execute() = supervisorScope {

        launch {
            repository.logRequest.collect { request ->
                runCatching { logRepository.insert(request) }
                    .onFailure { logger.error("Failed to persist log request: ${it.message}", it) }
            }
        }

        launch {
            repository.stateUpdates.collect { update ->
                logger.info("Lock state update: {} -> {}", update.deviceId, update.state)
            }
        }

        launch {
            repository.statusUpdates.collect { update ->
                logger.info("Lock status update: {} -> {}", update.deviceId, update.status)
            }
        }

        launch {
            repository.otpRequests.collect { request ->
                // Guard the whole handler so a transient DB/MQTT failure (or a malformed cmdKey)
                // can't kill this collector and silently stop all future guest_pin processing.
                runCatching { handleGuestOtp(request) }
                    .onFailure { logger.error("Failed to handle guest_pin for ${request.deviceId}: ${it.message}", it) }
            }
        }

        launch {
            devicePairingMessagingRepository.pairingCompletions.collect { event ->
                runCatching { pairDevice(event) }
                    .onFailure { logger.error("Failed to finalize pairing for ${event.deviceId}: ${it.message}", it) }
            }
        }

        // 3. Connect ONLY after your collectors are active and listening
        repository.connect()
    }

    /**
     * Handles a single inbound guest OTP submission (Layer 3).
     *
     * Rejects a replayed nonce first (cheap), then a forged signature, before trusting the OTP —
     * either rejection is logged as `guest_pin_rejected` and answered with DENY. A verified message
     * consumes its nonce regardless of whether the OTP itself is correct.
     */
    private suspend fun handleGuestOtp(request: OtpVerificationRequest) {
        val device = devicePairRepository.findByUserAndDevice(request.userId, request.deviceId) ?: return

        if (request.nonce <= device.lastNonce) {
            rejectGuestOtp(device.cmdKey, request.deviceId, "stale nonce ${request.nonce}")
            return
        }
        if (!CommandSigner.verifyGuestOtp(device.cmdKey, request.otp, request.nonce, request.sig)) {
            rejectGuestOtp(device.cmdKey, request.deviceId, "invalid signature")
            return
        }

        devicePairRepository.updateLastNonce(request.userId, request.deviceId, request.nonce)
        val action = if (otpRepository.verify(request.deviceId, request.otp)) LockAction.UNLOCK else LockAction.DENY
        repository.sendCommand(request.deviceId, action, System.currentTimeMillis(), device.cmdKey)
    }

    /**
     * Logs a rejected guest OTP submission and replies DENY on the device `cmd` topic.
     */
    private suspend fun rejectGuestOtp(cmdKey: String, deviceId: String, reason: String) {
        log(deviceId, "guest_pin_rejected", success = false, detail = reason)
        repository.sendCommand(deviceId, LockAction.DENY, System.currentTimeMillis(), cmdKey)
    }

    /**
     * Persists an event to the lock event log (mirrors PairDeviceUseCase.log).
     */
    private suspend fun log(deviceId: String, event: String, success: Boolean, detail: String) {
        logRepository.insert(
            LogRequest(
                timeStamp = Instant.now().toString(),
                deviceId = deviceId,
                event = event,
                eventSource = "server",
                success = success.toString(),
                detail = detail
            )
        )
    }
}