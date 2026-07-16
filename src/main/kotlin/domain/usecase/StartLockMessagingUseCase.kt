package id.minion.domain.usecase

import id.minion.domain.model.LockAction
import id.minion.domain.repository.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope
import org.slf4j.LoggerFactory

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
                val device =
                    devicePairRepository.findByUserAndDevice(request.userId, request.deviceId) ?: return@collect
                val isValid = otpRepository.verify(request.deviceId, request.otp)
                val action = if (isValid) LockAction.UNLOCK else LockAction.DENY
                repository.sendCommand(request.deviceId, action, System.currentTimeMillis(), device.cmdKey)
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
}