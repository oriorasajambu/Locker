package id.minion.data.dto

import id.minion.domain.model.User
import kotlinx.serialization.Serializable

/**
 * Data transfer object representing a user's response data.
 *
 * This class is used to serialize user information for API responses.
 *
 * @property id The unique identifier of the user.
 * @property name The full name of the user.
 * @property email The email address of the user.
 * @property role The role of the user (e.g., "ADMIN", "USER").
 * @property createdAt The timestamp when the user was created.
 */
@Serializable
data class UserResponse(
    val id: Int,
    val name: String,
    val email: String,
    val referralCode: String? = null,
    val role: String,
    val isActive: Boolean,
    val createdAt: Long
)

/**
 * Converts a domain model User object into a UserResponse DTO.
 *
 * This extension function is used to map internal domain models to external API response formats.
 *
 * @return A UserResponse object containing the user's data.
 */
fun User.toResponse() = UserResponse(
    id = id,
    name = name,
    email = email,
    referralCode = referralCode,
    role = role.name,
    isActive  = isActive,
    createdAt = createdAt
)