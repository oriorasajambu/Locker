package id.minion.domain.usecase

import id.minion.domain.model.LockAction
import id.minion.domain.repository.DevicePairingRepository
import id.minion.domain.repository.LockMessagingRepository
import id.minion.exception.AppException

class SendLockCommandUseCase(
    private val devicePairRepository: DevicePairingRepository,
    private val repository: LockMessagingRepository
) {
    suspend operator fun invoke(userId: Int, deviceId: String, action: LockAction) {
        val device = devicePairRepository.findByUserAndDevice(userId, deviceId)
            ?: throw AppException.BadRequest("Device not found")
        repository.sendCommand(deviceId, action, System.currentTimeMillis(), device.cmdKey)
    }
}