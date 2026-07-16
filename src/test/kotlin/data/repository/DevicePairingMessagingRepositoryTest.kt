package id.minion.data.repository

import app.cash.turbine.test
import id.minion.data.datasource.MqttDataSource
import id.minion.data.datasource.RawMqttMessage
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Unit tests for [DevicePairingMessagingRepositoryImpl] — the `pairingCompletions` subscribe stream
 * and the `publishPaired` publish path. Given / When / Then.
 */
class DevicePairingMessagingRepositoryTest {

    private fun field(payload: String, key: String): String? =
        Json.parseToJsonElement(payload).jsonObject[key]?.jsonPrimitive?.content

    // ---------- subscribe ----------

    @Test
    fun `pairingCompletions emits for a pairing-complete topic`() = runTest(UnconfinedTestDispatcher()) {
        val raw = MutableSharedFlow<RawMqttMessage>(extraBufferCapacity = 8)
        val repo = DevicePairingMessagingRepositoryImpl(mockk(relaxed = true), raw, backgroundScope)
        repo.pairingCompletions.test {
            // Given a valid pairing-complete message
            raw.emit(
                RawMqttMessage(
                    "home/lock/lock-3/pairing-complete",
                    """{"deviceId":"lock-3","status":"paired","timeStamp":"2026-01-01T00:00:00Z"}"""
                )
            )
            // Then it surfaces as a completion event
            assertEquals("lock-3", awaitItem().deviceId)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `pairingCompletions ignores a non-pairing topic`() = runTest(UnconfinedTestDispatcher()) {
        val raw = MutableSharedFlow<RawMqttMessage>(extraBufferCapacity = 8)
        val repo = DevicePairingMessagingRepositoryImpl(mockk(relaxed = true), raw, backgroundScope)
        repo.pairingCompletions.test {
            // Given a /log message on the shared upstream
            raw.emit(RawMqttMessage("home/lock/lock-3/log", """{"state":"x"}"""))
            // Then pairingCompletions never emits
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ---------- publish ----------

    @Test
    fun `publishPaired publishes the pairing payload to the paired topic`() = runTest(UnconfinedTestDispatcher()) {
        val ds = mockk<MqttDataSource>(relaxed = true)
        val repo = DevicePairingMessagingRepositoryImpl(ds, MutableSharedFlow(), backgroundScope)
        val topicSlot = slot<String>()
        val payloadSlot = slot<String>()

        // When publishing a pairing message
        repo.publishPaired(deviceId = "lock-5", userId = 7, pairedAt = 1000L, cmdKey = "a".repeat(64), pin = "123456")

        // Then it goes to the paired topic with all pairing fields
        verify { ds.publish(capture(topicSlot), capture(payloadSlot), any()) }
        assertEquals("home/lock/lock-5/paired", topicSlot.captured)
        assertEquals("true", field(payloadSlot.captured, "paired"))
        assertEquals("7", field(payloadSlot.captured, "userId"))
        assertEquals("1000", field(payloadSlot.captured, "pairedAt"))
        assertEquals("a".repeat(64), field(payloadSlot.captured, "cmdKey"))
        assertEquals("123456", field(payloadSlot.captured, "pin"))
    }
}
