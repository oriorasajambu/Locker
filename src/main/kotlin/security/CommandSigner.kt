package id.minion.security

import java.security.SecureRandom
import java.util.Locale
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.text.HexFormat
import kotlin.text.lowercase
import kotlin.text.toHexString

object CommandSigner {
    private val secureRandom = SecureRandom()

    /**
     * Generates a 32-byte (256-bit) cryptographically secure random key
     * and returns it as a 64-character lowercase hex string.
     */
    @OptIn(ExperimentalStdlibApi::class)
    fun generateCmdKey(): String {
        val bytes = ByteArray(32)
        secureRandom.nextBytes(bytes)
        return bytes.toHexString(HexFormat.Default).lowercase(Locale.ROOT)
    }

    /**
     * Computes HMAC-SHA256(cmdKey, action + "|" + nonce)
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