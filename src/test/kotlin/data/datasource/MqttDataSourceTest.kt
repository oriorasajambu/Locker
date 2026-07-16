package id.minion.data.datasource

import id.minion.di.module.MqttConfig
import io.mockk.Runs
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.eclipse.paho.client.mqttv3.IMqttClient
import org.eclipse.paho.client.mqttv3.MqttCallback
import org.eclipse.paho.client.mqttv3.MqttConnectOptions
import org.eclipse.paho.client.mqttv3.MqttMessage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Unit tests for [MqttDataSource] — the thin Paho wrapper — with a mocked [IMqttClient].
 * Verifies raw publish/subscribe mechanics without a broker. Given / When / Then.
 */
class MqttDataSourceTest {

    private val config = MqttConfig(
        brokerUrl = "tcp://localhost:1883",
        clientId = "test-client",
        username = "backend_service",
        password = "secret"
    )

    // ---------- publish ----------

    @Test
    fun `publish sends a QoS1 non-retained message with the given topic and payload`() {
        // Given a mocked client
        val client = mockk<IMqttClient>(relaxed = true)
        val ds = MqttDataSource(config, client)
        val msgSlot = slot<MqttMessage>()

        // When publishing
        ds.publish("home/lock/lock-1/cmd", "hello")

        // Then the client publishes the exact topic + payload at QoS 1, not retained
        verify { client.publish("home/lock/lock-1/cmd", capture(msgSlot)) }
        assertEquals("hello", String(msgSlot.captured.payload))
        assertEquals(1, msgSlot.captured.qos)
        assertFalse(msgSlot.captured.isRetained)
    }

    // ---------- connect + subscribe ----------

    @Test
    fun `connect authenticates and subscribes to every topic`() {
        // Given a mocked client
        val client = mockk<IMqttClient>(relaxed = true)
        val ds = MqttDataSource(config, client)
        val optsSlot = slot<MqttConnectOptions>()
        val topics = listOf("home/lock/+/log", "home/lock/+/state", "home/lock/+/guest_pin")

        // When connecting with a topic list
        ds.connect(topics)

        // Then it connects with the configured credentials and subscribes to each topic
        verify { client.connect(capture(optsSlot)) }
        topics.forEach { topic -> verify { client.subscribe(topic) } }
        assertEquals("backend_service", optsSlot.captured.userName)
        assertEquals("secret", String(optsSlot.captured.password))
        assertTrue(optsSlot.captured.isAutomaticReconnect)
        assertTrue(optsSlot.captured.isCleanSession)
    }

    // ---------- observeMessages ----------

    @Test
    fun `observeMessages emits a RawMqttMessage when the Paho callback fires`() =
        runTest(UnconfinedTestDispatcher()) {
            // Given a client whose MqttCallback we can capture
            val client = mockk<IMqttClient>(relaxed = true)
            val callbackSlot = slot<MqttCallback>()
            every { client.setCallback(capture(callbackSlot)) } just Runs
            val ds = MqttDataSource(config, client)

            val received = mutableListOf<RawMqttMessage>()
            val job = launch { ds.observeMessages().collect { received.add(it) } }

            // When the broker delivers a message via the callback
            callbackSlot.captured.messageArrived("home/lock/lock-1/log", MqttMessage("hi".toByteArray()))

            // Then the flow emits the corresponding RawMqttMessage
            assertEquals(1, received.size)
            assertEquals("home/lock/lock-1/log", received[0].topic)
            assertEquals("hi", received[0].payload)
            job.cancel()
        }
}
