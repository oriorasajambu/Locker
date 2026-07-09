package id.minion.domain.model

/**
 * Event generated when a device pairing process is completed.
 *
 * @property deviceId The unique identifier of the device.
 * @property success True if the pairing was successful, false otherwise.
 * @property detail Optional detailed message about the pairing outcome.
 */
data class PairingCompletionEvent(
    val deviceId: String,
    val success: Boolean,
    val detail: String? = null
)