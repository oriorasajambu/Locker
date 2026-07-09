package id.minion.security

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
    fun signCommand(cmdKey: String, action: String, nonce: Long): String {
        val mac = Mac.getInstance("HmacSHA256")
        // Convert the lowercase hex string back to a ByteArray
        val keyBytes = cmdKey.hexToByteArray(HexFormat.Default)
        mac.init(SecretKeySpec(keyBytes, "HmacSHA256"))
        val payload = "$action|$nonce"
        val sigBytes = mac.doFinal(payload.toByteArray(Charsets.UTF_8))
        return sigBytes.toHexString(HexFormat.Default).lowercase(Locale.ROOT)
    }
}