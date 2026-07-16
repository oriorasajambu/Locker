package id.minion.data.mapper

import id.minion.data.datasource.RawMqttMessage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Unit tests for [toPairingCompletionEventOrNull] — parsing inbound `/pairing-complete` messages.
 * Each case follows Given / When / Then.
 */
class DevicePairingMapperTest {

    @Test
    fun `toPairingCompletionEventOrNull parses a valid pairing-complete message`() {
        // Given a valid pairing-complete payload
        val msg = RawMqttMessage(
            topic = "home/lock/lock-3/pairing-complete",
            payload = """{"deviceId":"lock-3","status":"paired","timeStamp":"2026-01-01T00:00:00Z"}"""
        )
        // When mapped
        val result = msg.toPairingCompletionEventOrNull()
        // Then deviceId comes from the topic and detail from the payload status
        assertEquals("lock-3", result?.deviceId)
        assertEquals("paired", result?.detail)
        assertEquals(true, result?.success)
    }

    @Test
    fun `toPairingCompletionEventOrNull returns null for malformed json`() {
        // Given a non-JSON payload
        val msg = RawMqttMessage("home/lock/lock-3/pairing-complete", "nope")
        // When mapped / Then null
        assertNull(msg.toPairingCompletionEventOrNull())
    }

    @Test
    fun `toPairingCompletionEventOrNull returns null when required timeStamp is missing`() {
        // Given a payload missing the required timeStamp field
        val msg = RawMqttMessage("home/lock/lock-3/pairing-complete", """{"deviceId":"lock-3","status":"paired"}""")
        // When mapped / Then null (schema not satisfied)
        assertNull(msg.toPairingCompletionEventOrNull())
    }

    @Test
    fun `toPairingCompletionEventOrNull reports success=true even for a failed status`() {
        // Given a payload whose status indicates failure
        val msg = RawMqttMessage(
            topic = "home/lock/lock-3/pairing-complete",
            payload = """{"deviceId":"lock-3","status":"failed","timeStamp":"2026-01-01T00:00:00Z"}"""
        )
        // When mapped
        val result = msg.toPairingCompletionEventOrNull()
        // Then success is hardcoded true (documents current behavior — see note in the pub/sub plan)
        assertTrue(result?.success == true)
        assertEquals("failed", result?.detail)
    }
}
