package id.minion.domain.model

/**
 * Represents a log entry for a user action.
 *
 * @property id The unique identifier of the log entry.
 * @property userId The ID of the user who performed the action.
 * @property action A description of the action performed.
 */
data class UserLog(
    val id: Int,
    val userId: Int,
    val action: String,
)