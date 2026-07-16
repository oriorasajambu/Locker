package id.minion.security

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/**
 * Unit tests for [CommandSigner] — the HMAC signing/verification primitives.
 * Each case follows Given / When / Then.
 */
class CommandSignerTest {

    private val cmdKey = CommandSigner.generateCmdKey()
    private val otp = "654321"
    private val nonce = 42L

    // ---------- verifyGuestOtp ----------

    @Test
    fun `verifyGuestOtp accepts a correctly signed otp and nonce`() {
        // Given a signature over "otp|nonce" produced with the device's cmdKey
        val sig = CommandSigner.signCommand(cmdKey, otp, nonce) // signs "$otp|$nonce"
        // When verifying with the same inputs
        val result = CommandSigner.verifyGuestOtp(cmdKey, otp, nonce, sig)
        // Then it passes
        assertTrue(result)
    }

    @Test
    fun `verifyGuestOtp rejects a tampered otp`() {
        // Given a valid signature for one otp
        val sig = CommandSigner.signCommand(cmdKey, otp, nonce)
        // When verifying against a different otp
        // Then it fails
        assertFalse(CommandSigner.verifyGuestOtp(cmdKey, "000000", nonce, sig))
    }

    @Test
    fun `verifyGuestOtp rejects a replayed or altered nonce`() {
        // Given a valid signature for nonce N
        val sig = CommandSigner.signCommand(cmdKey, otp, nonce)
        // When verifying against a different nonce
        // Then it fails
        assertFalse(CommandSigner.verifyGuestOtp(cmdKey, otp, nonce + 1, sig))
    }

    @Test
    fun `verifyGuestOtp rejects a wrong signature`() {
        // Given a garbage signature
        // When verifying
        // Then it fails
        assertFalse(CommandSigner.verifyGuestOtp(cmdKey, otp, nonce, "deadbeef"))
    }

    @Test
    fun `verifyGuestOtp rejects a signature made with a different key`() {
        // Given a signature produced with a different cmdKey
        val otherKey = CommandSigner.generateCmdKey()
        val sig = CommandSigner.signCommand(otherKey, otp, nonce)
        // When verifying with our key
        // Then it fails
        assertFalse(CommandSigner.verifyGuestOtp(cmdKey, otp, nonce, sig))
    }

    // ---------- signUpdatePin ----------

    @Test
    fun `signUpdatePin binds the pin into the signature`() {
        // Given the update_pin preimage is "update_pin|<pin>|<nonce>"
        val expected = CommandSigner.signCommand(cmdKey, "update_pin|1234", nonce) // signs "update_pin|1234|$nonce"
        // When signing an update_pin for that pin
        val actual = CommandSigner.signUpdatePin(cmdKey, "1234", nonce)
        // Then it matches the expected HMAC, and a different pin yields a different signature
        assertEquals(expected, actual)
        assertNotEquals(actual, CommandSigner.signUpdatePin(cmdKey, "5678", nonce))
    }
}
