package id.minion.domain.repository

import id.minion.domain.model.PairingCompletionEvent
import kotlinx.coroutines.flow.SharedFlow

/**
 * Repository for managing real-time events related to pairing completion.
 *
 * This interface provides a stream of events when a pairing process finishes.
 */
interface DevicePairingMessagingRepository {
    /**
     * A shared flow that emits events when a device pairing is successfully completed.
     */
    val pairingCompletions: SharedFlow<PairingCompletionEvent>

    /**
     * Publishes a successful pairing event to the messaging system.
     *
     * @param deviceId The ID of the paired device.
     * @param userId The ID of the user who paired the device.
     * @param pairedAt The timestamp of the pairing event.
     * @param cmdKey The command key associated with the pairing.
     */
    suspend fun publishPaired(
        deviceId: String,
        userId: Int,
        pairedAt: Long,
        cmdKey: String,
        pin: String,
    )
}