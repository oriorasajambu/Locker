package id.minion.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class OtpResponse(
    val deviceId: String,
    val code: String,
    val expiresAt: String,
    val isUsed: Boolean
)