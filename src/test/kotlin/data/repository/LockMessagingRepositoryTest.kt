package id.minion.data.repository

import app.cash.turbine.test
import id.minion.data.datasource.MqttDataSource
import id.minion.data.datasource.RawMqttMessage
import id.minion.domain.model.LockAction
import id.minion.security.CommandSigner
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
 * Unit tests for [LockMessagingRepositoryImpl] — inbound topic routing (subscribe) and outbound
 * command publishing. The Paho-free repo is driven with a [MutableSharedFlow] upstream + the
 * runTest [backgroundScope] (Unconfined) as the sharing scope, so shareIn is deterministic.
 * Given / When / Then.
 */
class LockMessagingRepositoryTest {

    private val cmdKey = "a".repeat(64)

    private fun field(payload: String, key: String): String? =
        Json.parseToJsonElement(payload).jsonObject[key]?.jsonPrimitive?.content

    // ---------- subscribe routing ----------

    @Test
    fun `logRequest emits a parsed log for a log topic`() = runTest(UnconfinedTestDispatcher()) {
        val raw = MutableSharedFlow<RawMqttMessage>(extraBufferCapacity = 8)
        val repo = LockMessagingRepositoryImpl(mockk(relaxed = true), raw, backgroundScope)
        repo.logRequest.test {
            // Given a valid /log message
            raw.emit(
                RawMqttMessage(
                    "home/lock/lock-1/log",
                    """{"timeStamp":"t","deviceId":"lock-1","event":"unlock","source":"esp32","success":"true","detail":"d"}"""
                )
            )
            // Then it surfaces on logRequest with the topic's deviceId
            assertEquals("lock-1", awaitItem().deviceId)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `stateUpdates emits for a state topic`() = runTest(UnconfinedTestDispatcher()) {
        val raw = MutableSharedFlow<RawMqttMessage>(extraBufferCapacity = 8)
        val repo = LockMessagingRepositoryImpl(mockk(relaxed = true), raw, backgroundScope)
        repo.stateUpdates.test {
            raw.emit(RawMqttMessage("home/lock/lock-1/state", """{"state":"locked"}"""))
            assertEquals("locked", awaitItem().state)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `statusUpdates emits for a status topic`() = runTest(UnconfinedTestDispatcher()) {
        val raw = MutableSharedFlow<RawMqttMessage>(extraBufferCapacity = 8)
        val repo = LockMessagingRepositoryImpl(mockk(relaxed = true), raw, backgroundScope)
        repo.statusUpdates.test {
            raw.emit(RawMqttMessage("home/lock/lock-1/status", """{"status":"online"}"""))
            assertEquals("online", awaitItem().status)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `otpRequests emits a signed guest_pin submission`() = runTest(UnconfinedTestDispatcher()) {
        val raw = MutableSharedFlow<RawMqttMessage>(extraBufferCapacity = 8)
        val repo = LockMessagingRepositoryImpl(mockk(relaxed = true), raw, backgroundScope)
        repo.otpRequests.test {
            raw.emit(RawMqttMessage("home/lock/lock-7/guest_pin", """{"userId":2,"otp":"654321","nonce":5,"sig":"abc"}"""))
            val item = awaitItem()
            assertEquals("lock-7", item.deviceId)
            assertEquals(5L, item.nonce)
            assertEquals("abc", item.sig)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `logRequest ignores a non-log topic`() = runTest(UnconfinedTestDispatcher()) {
        val raw = MutableSharedFlow<RawMqttMessage>(extraBufferCapacity = 8)
        val repo = LockMessagingRepositoryImpl(mockk(relaxed = true), raw, backgroundScope)
        repo.logRequest.test {
            // Given a /state message (wrong suffix for this stream)
            raw.emit(RawMqttMessage("home/lock/lock-1/state", """{"state":"locked"}"""))
            // Then logRequest never emits
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `otpRequests drops a malformed payload`() = runTest(UnconfinedTestDispatcher()) {
        val raw = MutableSharedFlow<RawMqttMessage>(extraBufferCapacity = 8)
        val repo = LockMessagingRepositoryImpl(mockk(relaxed = true), raw, backgroundScope)
        repo.otpRequests.test {
            // Given a guest_pin topic with unparseable JSON
            raw.emit(RawMqttMessage("home/lock/lock-7/guest_pin", "{broken"))
            // Then nothing is emitted (mapNotNull drops it)
            expectNoEvents()
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ---------- subscribe wiring ----------

    @Test
    fun `connect subscribes to all five wildcard topics`() = runTest(UnconfinedTestDispatcher()) {
        val ds = mockk<MqttDataSource>(relaxed = true)
        val repo = LockMessagingRepositoryImpl(ds, MutableSharedFlow(), backgroundScope)
        val topicsSlot = slot<List<String>>()

        // When connecting
        repo.connect()

        // Then it subscribes to log/state/status/guest_pin/pairing-complete wildcards
        verify { ds.connect(capture(topicsSlot)) }
        assertEquals(
            listOf(
                "home/lock/+/log",
                "home/lock/+/state",
                "home/lock/+/status",
                "home/lock/+/guest_pin",
                "home/lock/+/pairing-complete"
            ),
            topicsSlot.captured
        )
    }

    // ---------- publish ----------

    @Test
    fun `sendCommand publishes a signed command to the cmd topic`() = runTest(UnconfinedTestDispatcher()) {
        val ds = mockk<MqttDataSource>(relaxed = true)
        val repo = LockMessagingRepositoryImpl(ds, MutableSharedFlow(), backgroundScope)
        val topicSlot = slot<String>()
        val payloadSlot = slot<String>()

        // When sending an UNLOCK command
        repo.sendCommand("lock-001", LockAction.UNLOCK, nonce = 123L, cmdKey = cmdKey)

        // Then it publishes to the cmd topic with the correctly signed payload
        verify { ds.publish(capture(topicSlot), capture(payloadSlot), any()) }
        assertEquals("home/lock/lock-001/cmd", topicSlot.captured)
        assertEquals("unlock", field(payloadSlot.captured, "action"))
        assertEquals("123", field(payloadSlot.captured, "nonce"))
        assertEquals(CommandSigner.signCommand(cmdKey, "unlock", 123L), field(payloadSlot.captured, "sig"))
    }

    @Test
    fun `sendPinUpdate publishes a signed update_pin to the cmd topic`() = runTest(UnconfinedTestDispatcher()) {
        val ds = mockk<MqttDataSource>(relaxed = true)
        val repo = LockMessagingRepositoryImpl(ds, MutableSharedFlow(), backgroundScope)
        val topicSlot = slot<String>()
        val payloadSlot = slot<String>()

        // When sending a PIN update
        repo.sendPinUpdate("lock-001", pin = "739155", nonce = 200L, cmdKey = cmdKey)

        // Then it publishes an update_pin payload signed with signUpdatePin
        verify { ds.publish(capture(topicSlot), capture(payloadSlot), any()) }
        assertEquals("home/lock/lock-001/cmd", topicSlot.captured)
        assertEquals("update_pin", field(payloadSlot.captured, "action"))
        assertEquals("739155", field(payloadSlot.captured, "pin"))
        assertEquals(CommandSigner.signUpdatePin(cmdKey, "739155", 200L), field(payloadSlot.captured, "sig"))
    }
}
