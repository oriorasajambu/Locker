package id.minion.domain.repository

/**
 * Repository for verifying One-Time Passwords (OTP).
 *
 * This interface provides the core logic for OTP validation.
 */
interface LockOtpRepository {
    /**
     * Verifies if a given OTP is valid for a specific device.
     *
     * @param deviceId The ID of the device.
     * @param otp The OTP code provided by the user.
     * @return True if the OTP is valid and has not been used, false otherwise.
     */
    suspend fun verify(deviceId: String, otp: String): Boolean
}