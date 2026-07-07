package id.minion.data.repository

import id.minion.domain.repository.LockOtpRepository

/**
 * TODO: replace with real verification (e.g. hashed OTP + expiry lookup).
 * Mirrors the original placeholder behavior — always accepts, for now.
 */
class LockOtpRepositoryImpl : LockOtpRepository {
    override suspend fun verify(deviceId: String, otp: String): Boolean = true
}