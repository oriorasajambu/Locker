package id.minion.domain.usecase

import id.minion.domain.model.LockAction
import id.minion.domain.repository.LockMessagingRepository

class SendLockCommandUseCase(
    private val repository: LockMessagingRepository
) {
    suspend operator fun invoke(deviceId: String, action: LockAction) {
        // You can add validation logic here later if needed (e.g., checking user permissions)
        repository.sendCommand(deviceId, action)
    }
}