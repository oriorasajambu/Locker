package id.minion.data.dto

import kotlinx.serialization.Serializable

/**
 * Data Transfer Object (DTO) representing the response after a device pairing operation.
 *
 * This object contains the details of the paired device and its current status.
 * It is designed to be serializable for network communication.
 *
 * @property id The unique identifier of the pairing request/response (defaults to 0).
 * @property deviceId The unique identifier of the paired device.
 * @property deviceName An optional human-readable name assigned to the device.
 * @property isActive Indicates whether the device is currently active and paired.
 * @property pairedAt The timestamp (in milliseconds) when the device was paired.
 */
@Serializable
data class DevicePairingResponse(
    val id: Int = 0,
    val deviceId: String,
    val deviceName: String? = null,
    val isActive: Boolean = true,
    val pairedAt: Long = System.currentTimeMillis()
)