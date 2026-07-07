package id.minion.domain.repository

import id.minion.domain.model.LockAction
import id.minion.domain.model.LockStateUpdate
import id.minion.domain.model.LockStatusUpdate
import id.minion.domain.model.LogRequest
import id.minion.domain.model.OtpVerificationRequest
import kotlinx.coroutines.flow.SharedFlow

interface LockMessagingRepository {
    val logRequest: SharedFlow<LogRequest>
    val otpRequests: SharedFlow<OtpVerificationRequest>
    val stateUpdates: SharedFlow<LockStateUpdate>
    val statusUpdates: SharedFlow<LockStatusUpdate>

    fun connect()
    suspend fun sendCommand(deviceId: String, action: LockAction)
}