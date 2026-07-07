package id.minion.data.dto

import id.minion.domain.model.LockAction
import kotlinx.serialization.Serializable

@Serializable
data class DeviceCommandRequest(
    val action: LockAction // Ensure LockAction is @Serializable or map a String to it
)