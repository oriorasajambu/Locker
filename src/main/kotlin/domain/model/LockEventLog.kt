package id.minion.domain.model

import java.time.LocalDateTime

/**
 * Data class representing a single entry of the lock event audit trail.
 *
 * The trail is keyed by [deviceId] (an ESP32 identifier), not by user — there is no user column on
 * `lock_event_logs`. Ownership is resolved at the use-case layer by intersecting with the caller's
 * device pairings.
 *
 * Unlike [User] and [DevicePairing], which carry epoch-millis timestamps, [timestamp] is kept as a
 * [LocalDateTime] here and rendered to an ISO-8601 UTC string only at the DTO boundary
 * (`LockEventLog.toResponse()`), so no serialization decision leaks into the domain layer. The
 * value is always UTC: it is written as `LocalDateTime.now(ZoneOffset.UTC)` or parsed from an ISO
 * instant by `LockLogDataSource.insert`.
 *
 * @property id The unique identifier of the log entry.
 * @property deviceId The device the event relates to.
 * @property event A short label describing the event (e.g., "otp_verify", "unlock").
 * @property eventSource Where the event originated (e.g., "keypad", "app", "server").
 * @property success Outcome of the event, as reported by the source.
 * @property detail Free-text detail about the event.
 * @property timestamp The time the event occurred, in UTC (no zone attached).
 */
data class LockEventLog(
    val id: Int,
    val deviceId: String,
    val event: String,
    val eventSource: String,
    val success: String,
    val detail: String,
    val timestamp: LocalDateTime,
)

/**
 * Data class representing a single device a caller is entitled to read logs for.
 *
 * Each pairing carries its own [since] cutoff (the pairing date), so a device that was unpaired and
 * re-paired to another account does not expose the previous owner's history.
 *
 * @property deviceId The device the caller owns.
 * @property since The earliest instant the caller may see, in UTC.
 */
data class LogScope(
    val deviceId: String,
    val since: LocalDateTime,
)
