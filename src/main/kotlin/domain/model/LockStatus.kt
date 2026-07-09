package id.minion.domain.model

/**
 * Represents the current lock status of a device.
 *
 * @property deviceId The unique identifier of the device.
 * @property status The current state of the device (e.g., "LOCKED", "UNLOCKED").
 */
data class LockStatus(
    val deviceId: String,
    val status: String // e.g., "LOCKED", "UNLOCKED"
)