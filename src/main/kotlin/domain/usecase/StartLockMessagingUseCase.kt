package id.minion.domain.usecase

import id.minion.domain.model.LockAction
import id.minion.domain.repository.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope

/**
 * The business rule that used to live inside MqttService:
 * an OTP request comes in → verify it → respond with unlock or deny.
 */
class StartLockMessagingUseCase(
    private val repository: LockMessagingRepository,
    private val devicePairRepository: DevicePairingRepository,
    private val otpRepository: LockOtpRepository,
    private val logRepository: LockLogRepository,
    private val devicePairingMessagingRepository: DevicePairingMessagingRepository,
    private val pairDevice: PairDeviceUseCase
) {
    suspend fun execute() = supervisorScope {

        launch {
            repository.logRequest.collect { request ->
                runCatching { logRepository.insert(request) }
                    .onFailure { println("Failed to persist log request: ${it.message}") }
            }
        }

        launch {
            repository.stateUpdates.collect { update ->
                println("Lock state update: ${update.deviceId} -> ${update.state}")
            }
        }

        launch {
            repository.statusUpdates.collect { update ->
                println("Lock status update: ${update.deviceId} -> ${update.status}")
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
                    .onFailure { println("Failed to finalize pairing for ${event.deviceId}: ${it.message}") }
            }
        }

        // 3. Connect ONLY after your collectors are active and listening
        repository.connect()
    }
}