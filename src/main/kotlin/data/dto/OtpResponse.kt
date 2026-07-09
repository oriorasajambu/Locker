package id.minion.data.dto

import kotlinx.serialization.Serializable

/**
 * Data Transfer Object (DTO) representing the response after requesting an OTP.
 *
 * This object contains the generated OTP code and its associated metadata.
 * It is designed to be serializable for network communication.
 *
 * @property deviceId The unique identifier of the device associated with the OTP.
 * @property code The One-Time Password (OTP) code generated for the device.
 * @property expiresAt The expiration time of the OTP code (as a string).
 * @property isUsed Indicates whether the OTP code has already been used.
 */
@Serializable
data class OtpResponse(
    val deviceId: String,
    val code: String,
    val expiresAt: String,
    val isUsed: Boolean
)