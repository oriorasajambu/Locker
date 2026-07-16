package id.minion.security

import id.minion.data.datasource.RawMqttMessage
import id.minion.security.MqttTrafficController.filterPublishAbuse
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.count
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Unit tests for [MqttTrafficController.filterPublishAbuse] — the per-client rate limiter.
 *
 * The controller holds shared singleton cache state (10s window, no reset hook), so each test uses
 * a unique device/client id to stay isolated. Each case follows Given / When / Then.
 */
class MqttTrafficControllerTest {

    private fun uniqueTopic(): String = "home/lock/rate-${UUID.randomUUID()}/log"

    @Test
    fun `filterPublishAbuse passes up to the threshold and drops the rest`() = runBlocking {
        // Given 60 messages from a single client within one window
        val topic = uniqueTopic()
        val passed = (1..60).asFlow()
            .map { RawMqttMessage(topic, "x") }
            .filterPublishAbuse()
            .count()
        // Then exactly the first 50 (MAX_MESSAGES_PER_WINDOW) propagate; the remaining 10 are dropped
        assertEquals(50, passed)
    }

    @Test
    fun `filterPublishAbuse tracks each client independently`() = runBlocking {
        // Given two different clients, each sending 30 messages (under the threshold)
        val topicA = uniqueTopic()
        val topicB = uniqueTopic()
        val messages = buildList {
            repeat(30) { add(RawMqttMessage(topicA, "x")) }
            repeat(30) { add(RawMqttMessage(topicB, "x")) }
        }
        // When filtered together
        val passed = messages.asFlow().filterPublishAbuse().count()
        // Then all 60 pass — one client's count does not spill into the other's
        assertEquals(60, passed)
    }
}
