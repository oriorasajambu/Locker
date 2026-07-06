package id.minion.data.dto

import id.minion.domain.model.UserLog
import kotlinx.serialization.Serializable
import java.time.LocalDateTime

/**
 * Data Transfer Object (DTO) representing a user log entry for API responses.
 *
 * This class is used to serialize user log information for API responses.
 *
 * @property id The unique identifier of the log entry.
 * @property userId The ID of the user who performed the action.
 * @property action A description of the action performed.
 */
@Serializable
data class UserLogResponse(
    val id: Int,
    val userId: Int,
    val action: String,
)

/**
 * Converts a domain model UserLog object into a UserLogResponse DTO.
 *
 * This extension function is used to map internal domain models to external API response formats.
 *
 * @return A UserLogResponse object containing the log entry's data.
 */
fun UserLog.toResponse() = UserLogResponse(
    id = id,
    userId = userId,
    action = action,
)