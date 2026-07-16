package id.minion.security

import id.minion.constant.AppConstants
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.text.HexFormat
import kotlin.text.lowercase
import kotlin.text.toHexString

/**
 * Utility object for generating and signing cryptographic commands.
 *
 * This object is used to create secure, verifiable keys and signatures
 * for device commands, ensuring that only authorized clients can send
 * commands to the devices.
 */
object CommandSigner {
    private val secureRandom = SecureRandom()

    /**
     * Generates a 32-byte (256-bit) cryptographically secure random key
     * and returns it as a 64-character lowercase hex string.
     *
     * @return The generated command key string.
     */
    @OptIn(ExperimentalStdlibApi::class)
    fun generateCmdKey(): String {
        val bytes = ByteArray(32)
        secureRandom.nextBytes(bytes)
        return bytes.toHexString(HexFormat.Default).lowercase(Locale.ROOT)
    }

    /**
     * Computes the HMAC-SHA256 signature for a given command.
     *
     * The signature is calculated using the command key, the action, and a nonce.
     *
     * @param cmdKey The secret key used for signing.
     * @param action The command action (e.g., "LOCK", "UNLOCK").
     * @param nonce A unique, time-based number to prevent replay attacks.
     * @return The hexadecimal string representation of the computed signature.
     */
    @OptIn(ExperimentalStdlibApi::class)
    fun signCommand(cmdKey: String, action: String, nonce: Long): String =
        hmacHex(cmdKey, "$action|$nonce")

    /**
     * Computes the HMAC-SHA256 signature for an `update_pin` command.
     *
     * The new PIN is folded into the signed string — `update_pin|<newPin>|<nonce>` — so a tampered
     * PIN fails verification on the device. This preimage must match the ESP32 firmware exactly.
     *
     * @param cmdKey The device's per-pairing command key (hex).
     * @param newPin The new keypad PIN being set.
     * @param nonce A unique, increasing number for replay protection.
     * @return The hexadecimal signature string.
     */
    @OptIn(ExperimentalStdlibApi::class)
    fun signUpdatePin(cmdKey: String, newPin: String, nonce: Long): String =
        hmacHex(cmdKey, "${AppConstants.Command.UPDATE_PIN}|$newPin|$nonce")

    /**
     * Verifies the HMAC-SHA256 signature of an inbound guest OTP submission (Layer 3).
     *
     * The ESP32 signs `otp|nonce` with the shared [cmdKey]; the backend recomputes it and compares
     * using a constant-time equality check. Callers must additionally enforce nonce monotonicity.
     *
     * @param cmdKey The device's per-pairing command key (hex).
     * @param otp The submitted one-time password.
     * @param nonce The device's outgoing nonce for this message.
     * @param sig The hex signature accompanying the message.
     * @return True if [sig] matches the recomputed signature.
     */
    @OptIn(ExperimentalStdlibApi::class)
    fun verifyGuestOtp(cmdKey: String, otp: String, nonce: Long, sig: String): Boolean {
        val expected = hmacHex(cmdKey, "$otp|$nonce")
        return MessageDigest.isEqual(
            expected.toByteArray(Charsets.UTF_8),
            sig.lowercase(Locale.ROOT).toByteArray(Charsets.UTF_8)
        )
    }

    /**
     * Computes a lowercase-hex HMAC-SHA256 of [payload] using the hex-encoded [cmdKey].
     */
    @OptIn(ExperimentalStdlibApi::class)
    private fun hmacHex(cmdKey: String, payload: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        // Convert the lowercase hex string back to a ByteArray
        mac.init(SecretKeySpec(cmdKey.hexToByteArray(HexFormat.Default), "HmacSHA256"))
        val sigBytes = mac.doFinal(payload.toByteArray(Charsets.UTF_8))
        return sigBytes.toHexString(HexFormat.Default).lowercase(Locale.ROOT)
    }
}