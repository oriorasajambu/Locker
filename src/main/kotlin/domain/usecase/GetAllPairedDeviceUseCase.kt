package id.minion.domain.usecase

import id.minion.domain.model.DevicePairing
import id.minion.domain.repository.DevicePairingRepository

/**
 * Use case responsible for retrieving all devices paired to a specific user.
 *
 * @property repository The DevicePairingRepository used to interact with the data layer.
 */
class GetAllPairedDeviceUseCase(
    private val repository: DevicePairingRepository
) {
    /**
     * Retrieves a list of all devices paired to a specific user.
     *
     * @param id The ID of the user.
     * @return A list of DevicePairing objects associated with the user.
     */
    suspend operator fun invoke(id: Int): List<DevicePairing> = repository.findByUserId(id)
}