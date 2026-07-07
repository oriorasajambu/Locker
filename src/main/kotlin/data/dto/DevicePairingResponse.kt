package id.minion.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class DevicePairingResponse(
    val id: Int = 0,
    val deviceId: String,
    val deviceName: String? = null,
    val isActive: Boolean = true,
    val pairedAt: Long = System.currentTimeMillis()
)
