package id.minion.data.mapper

import id.minion.data.datasource.RawMqttMessage
import id.minion.domain.model.LockAction
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * Unit tests for the pure MQTT message mappers: what a SUBSCRIBED payload parses into, and what
 * PUBLISHED payloads serialize to. Each case follows Given / When / Then.
 */
class LockMessageMapperTest {

    private val json = Json { ignoreUnknownKeys = true }

    private fun field(payload: String, key: String): String? =
        Json.parseToJsonElement(payload).jsonObject[key]?.jsonPrimitive?.content

    // ---------- subscribe: /log ----------

    @Test
    fun `toLogPayload parses a valid log message and takes deviceId from the topic`() {
        // Given a log message whose JSON body carries a DIFFERENT deviceId than the topic
        val msg = RawMqttMessage(
            topic = "home/lock/lock-9/log",
            payload = """{"timeStamp":"2026-01-01T00:00:00Z","deviceId":"WRONG","event":"unlock","source":"esp32","success":"true","detail":"ok"}"""
        )
        // When mapped
        val result = msg.toLogPayload()
        // Then the deviceId comes from the topic, not the payload
        assertEquals("lock-9", result?.deviceId)
        assertEquals("unlock", result?.event)
        assertEquals("esp32", result?.eventSource)
        assertEquals("true", result?.success)
        assertEquals("ok", result?.detail)
    }

    @Test
    fun `toLogPayload returns null for malformed json`() {
        // Given a non-JSON payload
        val msg = RawMqttMessage("home/lock/lock-9/log", "{not-json")
        // When mapped / Then null
        assertNull(msg.toLogPayload())
    }

    @Test
    fun `toLogPayload returns null when the topic has no device segment`() {
        // Given a topic too short to contain a deviceId at index 2
        val msg = RawMqttMessage("home/lock", """{"timeStamp":"t","deviceId":"x","event":"e","source":"s","success":"true","detail":"d"}""")
        // When mapped / Then null
        assertNull(msg.toLogPayload())
    }

    // ---------- subscribe: /state and /status ----------

    @Test
    fun `toLockStateUpdateOrNull parses state`() {
        // Given a state message
        val msg = RawMqttMessage("home/lock/lock-1/state", """{"state":"locked"}""")
        // When mapped / Then deviceId + state
        val result = msg.toLockStateUpdateOrNull()
        assertEquals("lock-1", result?.deviceId)
        assertEquals("locked", result?.state)
    }

    @Test
    fun `toLockStatusUpdateOrNull parses status`() {
        // Given a status message
        val msg = RawMqttMessage("home/lock/lock-1/status", """{"status":"online"}""")
        // When mapped / Then deviceId + status
        val result = msg.toLockStatusUpdateOrNull()
        assertEquals("lock-1", result?.deviceId)
        assertEquals("online", result?.status)
    }

    // ---------- subscribe: /guest_pin ----------

    @Test
    fun `toOtpVerificationRequestOrNull parses otp with nonce and sig`() {
        // Given a signed guest_pin submission
        val msg = RawMqttMessage(
            topic = "home/lock/lock-7/guest_pin",
            payload = """{"userId":2,"otp":"654321","nonce":42,"sig":"abc123"}"""
        )
        // When mapped
        val result = msg.toOtpVerificationRequestOrNull()
        // Then all fields including nonce/sig are parsed, deviceId from topic
        assertEquals(2, result?.userId)
        assertEquals("lock-7", result?.deviceId)
        assertEquals("654321", result?.otp)
        assertEquals(42L, result?.nonce)
        assertEquals("abc123", result?.sig)
    }

    @Test
    fun `toOtpVerificationRequestOrNull parses an unsigned payload with empty sig so it can be rejected downstream`() {
        // Given an unsigned payload with no nonce/sig (identifiable: has userId + otp)
        val msg = RawMqttMessage("home/lock/lock-7/guest_pin", """{"userId":2,"otp":"654321"}""")
        // When mapped
        val result = msg.toOtpVerificationRequestOrNull()
        // Then it still parses (so Layer 3 can reject + log it) with an empty sig that never verifies
        assertEquals("lock-7", result?.deviceId)
        assertEquals(0L, result?.nonce)
        assertEquals("", result?.sig)
    }

    // ---------- publish payloads ----------

    @Test
    fun `toPayload builds a lock command payload with wire action, nonce and sig`() {
        // Given an UNLOCK action
        // When building the payload
        val payload = toPayload(LockAction.UNLOCK, nonce = 100L, sig = "deadbeef")
        // Then it carries the lowercase wire action, nonce and sig (timestamp is non-deterministic)
        assertEquals("unlock", field(payload, "action"))
        assertEquals("100", field(payload, "nonce"))
        assertEquals("deadbeef", field(payload, "sig"))
    }

    @Test
    fun `toPinUpdatePayload builds an update_pin payload without a timestamp`() {
        // Given a new pin
        // When building the payload
        val payload = toPinUpdatePayload(pin = "739155", nonce = 200L, sig = "cafe")
        // Then it matches the firmware contract's four fields
        val obj = json.parseToJsonElement(payload).jsonObject
        assertEquals("update_pin", field(payload, "action"))
        assertEquals("739155", field(payload, "pin"))
        assertEquals("200", field(payload, "nonce"))
        assertEquals("cafe", field(payload, "sig"))
        assertNull(obj["timeStamp"])
    }
}
