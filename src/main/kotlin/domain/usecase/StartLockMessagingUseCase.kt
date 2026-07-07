package id.minion.domain.usecase

import id.minion.domain.model.LockAction
import id.minion.domain.repository.LockMessagingRepository
import id.minion.domain.repository.LockOtpRepository
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/**
 * The business rule that used to live inside MqttService:
 * an OTP request comes in → verify it → respond with unlock or deny.
 */
class StartLockMessagingUseCase(
    private val repository: LockMessagingRepository,
    private val otpRepository: LockOtpRepository
) {
    // Making this a suspend function keeps CoroutineScope out of your domain layer
    suspend fun execute() = coroutineScope {

        launch {
            repository.logRequest.collect { request ->
                println("Log request: $request")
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
                val isValid = otpRepository.verify(request.deviceId, request.otp)
                val action = if (isValid) LockAction.UNLOCK else LockAction.DENY
                repository.sendCommand(request.deviceId, action)
            }
        }

        // 3. Connect ONLY after your collectors are active and listening
        repository.connect()
    }
}