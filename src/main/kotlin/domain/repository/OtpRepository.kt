package id.minion.domain.repository

import id.minion.data.dto.OtpResponse

/**
 * Repository responsible for managing One-Time Password (OTP) operations.
 *
 * This interface defines methods for generating and verifying OTPs.
 */
interface OtpRepository {
    /**
     * Creates a new OTP for a specified user and device.
     *
     * @param userId The ID of the user requesting the OTP.
     * @param deviceId The ID of the device for which the OTP is required.
     * @return An OtpResponse containing the generated OTP and related information.
     */
    suspend fun createOtp(userId: Int, deviceId: String): OtpResponse
}