package id.minion.domain.usecase

import id.minion.domain.model.DevicePairing
import id.minion.domain.repository.DevicePairingRepository

class GetAllPairedDeviceUseCase(
    private val repository: DevicePairingRepository
) {
    suspend operator fun invoke(id: Int): List<DevicePairing> = repository.findByUserId(id)
}