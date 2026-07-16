package id.minion.domain.model

/**
 * Represents a pairing relationship between a user and a device.
 *
 * @property id The unique identifier of the pairing record.
 * @property userId The ID of the user.
 * @property deviceId The unique identifier of the device.
 * @property deviceName The optional human-readable name assigned to the device.
 * @property cmdKey The command key used for device communication.
 * @property isActive Flag indicating if the pairing is currently active.
 * @property pairedAt The timestamp when the device was successfully paired.
 */
data class DevicePairing(
    val id: Int = 0,
    val userId: Int,
    val deviceId: String,
    val deviceName: String? = null,
    val cmdKey: String,
    val isActive: Boolean = true,
    val pairedAt: Long = System.currentTimeMillis(),
    val pin: String,
    val lastNonce: Long = 0,
)