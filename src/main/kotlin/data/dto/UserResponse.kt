package id.minion.data.dto

import id.minion.domain.model.User
import kotlinx.serialization.Serializable

/**
 * Data Transfer Object (DTO) representing a user's response data for API consumption.
 *
 * This class is used to serialize and expose user information from the backend
 * to the client.
 *
 * @property id The unique identifier of the user.
 * @property name The full name of the user.
 * @property email The email address of the user.
 * @property referralCode An optional referral code associated with the user.
 * @property role The role of the user (e.g., "ADMIN", "USER").
 * @property isActive Indicates whether the user account is currently active.
 * @property createdAt The timestamp (in milliseconds) when the user was created.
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
 * Converts a domain model [User] object into a [UserResponse] DTO.
 *
 * This extension function facilitates the mapping of internal domain models
 * to the external API response format, ensuring data consistency.
 *
 * @return A [UserResponse] object containing the user's data.
 */
fun User.toResponse() = UserResponse(
    id = id,
    name = name,
    email = email,
    referralCode = referralCode,
    role = role.name,
    isActive = isActive,
    createdAt = createdAt
)