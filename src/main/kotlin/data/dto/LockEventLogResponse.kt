package id.minion.data.dto

import kotlinx.serialization.Serializable

/**
 * Data Transfer Object (DTO) representing a single lock event log entry in an API response.
 *
 * This object contains the details of one audit-trail row.
 * It is designed to be serializable for network communication.
 *
 * Unlike [DevicePairingResponse.pairedAt] and [UserResponse.createdAt], which are epoch
 * milliseconds, [timestamp] is an ISO-8601 UTC instant string. Logs are read by humans as often as
 * by machines, so a self-describing format was chosen deliberately.
 *
 * @property id The unique identifier of the log entry.
 * @property deviceId The unique identifier of the device the event relates to.
 * @property event A short label describing the event (e.g., "otp_verify", "unlock").
 * @property eventSource Where the event originated (e.g., "keypad", "app", "server").
 * @property success Outcome of the event, as reported by the source.
 * @property detail Free-text detail about the event.
 * @property timestamp The time the event occurred, as an ISO-8601 UTC instant (always suffixed `Z`).
 */
@Serializable
data class LockEventLogResponse(
    val id: Int,
    val deviceId: String,
    val event: String,
    val eventSource: String,
    val success: String,
    val detail: String,
    val timestamp: String,
)
