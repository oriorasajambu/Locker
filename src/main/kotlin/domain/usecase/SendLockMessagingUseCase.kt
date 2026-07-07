package id.minion.domain.usecase

import id.minion.domain.model.LockAction
import id.minion.domain.repository.LockMessagingRepository

class SendLockCommandUseCase(
    private val repository: LockMessagingRepository
) {
    suspend operator fun invoke(deviceId: String, action: LockAction) {
        repository.sendCommand(deviceId, action)
    }
}