package id.minion.data.dto

import id.minion.domain.model.DevicePairingRequest
import id.minion.utils.validation.Validatable
import id.minion.utils.validation.Validator
import kotlinx.serialization.Serializable

@Serializable
data class InitiateDevicePairingRequest(   // renamed from PairDeviceRequest for clarity
    val deviceId: String,
    val deviceName: String? = null
) : Validatable {
    override fun Validator.rules() {
        rule("deviceId", deviceId.isNotBlank()) { "cannot be blank" }
        rule("deviceId", deviceId.length <= 64) { "cannot exceed 64 characters" }
    }
}

@Serializable
data class DevicePairingRequestResponse(
    val deviceId: String,
    val status: String,
    val expiresAt: Long
)

fun DevicePairingRequest.toResponse() = DevicePairingRequestResponse(
    deviceId = deviceId,
    status = status.name,
    expiresAt = expiresAt
)