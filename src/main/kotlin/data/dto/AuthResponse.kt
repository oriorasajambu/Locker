package id.minion.data.dto

import kotlinx.serialization.Serializable

/**
 * Data Transfer Object (DTO) representing the response after a successful authentication.
 *
 * This object contains the authentication token and the associated user details.
 * It is designed to be serializable for network communication.
 *
 * @property token The authentication token (e.g., JWT) issued to the user.
 * @property user The response object containing the user's profile information.
 */
@Serializable
data class AuthResponse(
    val token: String,
    val user: UserResponse
)