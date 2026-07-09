package id.minion.domain.repository

import id.minion.domain.model.PairingCompletionEvent
import kotlinx.coroutines.flow.SharedFlow

interface DevicePairingMessagingRepository {
    val pairingCompletions: SharedFlow<PairingCompletionEvent>
    suspend fun publishPaired(deviceId: String, userId: Int, pairedAt: Long, cmdKey: String)
}