package id.minion.data.datasource

import id.minion.di.module.MqttConfig
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import org.eclipse.paho.client.mqttv3.*

/**
 * Represents a raw message received from an MQTT topic.
 *
 * @property topic The topic the message was published to.
 * @property payload The raw string payload of the message.
 */
data class RawMqttMessage(val topic: String, val payload: String)

/**
 * A thin wrapper around the Paho MQTT client.
 *
 * This class is responsible for handling the low-level MQTT communication:
 * connecting, subscribing, publishing, and emitting incoming messages.
 * It is agnostic to the application's business logic (locks, OTPs, etc.).
 *
 * @property client The underlying Paho IMqttClient instance.
 */
class MqttDataSource(
    private val mqttConfig: MqttConfig,
    private val client: IMqttClient
) {

    /**
     * Observes incoming MQTT messages as a Kotlin Flow.
     *
     * This method sets up the MQTT callback and emits a new {@link RawMqttMessage}
     * whenever a message is received. The flow is closed if the connection is lost.
     *
     * @return A Flow of {@link RawMqttMessage} objects.
     */
    fun observeMessages(): Flow<RawMqttMessage> = callbackFlow {
        client.setCallback(object : MqttCallback {
            override fun messageArrived(topic: String, message: MqttMessage) {
                trySend(RawMqttMessage(topic, String(message.payload)))
            }

            override fun connectionLost(cause: Throwable?) {
                close(cause)
            }

            override fun deliveryComplete(token: IMqttDeliveryToken?) = Unit
        })
        awaitClose { /* connection lifecycle owned by connect()/disconnect() */ }
    }

    /**
     * Connects the MQTT client and subscribes to the specified topics.
     *
     * @param topics A list of MQTT topics to subscribe to.
     */
    fun connect(topics: List<String>) {
        val options = MqttConnectOptions().apply {
            userName = mqttConfig.username
            password = mqttConfig.password.toCharArray()
            isAutomaticReconnect = true
            isCleanSession = true
            connectionTimeout = CONNECTION_TIMEOUT_SECONDS
            keepAliveInterval = KEEP_ALIVE_SECONDS
        }
        client.connect(options)
        topics.forEach { client.subscribe(it) }
    }

    /**
     * Publishes a message to a specified MQTT topic.
     *
     * @param topic The target MQTT topic.
     * @param payload The string payload of the message.
     * @param qos The Quality of Service level (default is 1).
     */
    fun publish(topic: String, payload: String, qos: Int = DEFAULT_QOS) {
        val message = MqttMessage(payload.toByteArray()).apply {
            this.qos = qos
            isRetained = false
        }
        client.publish(topic, message)
    }

    companion object {
        private const val CONNECTION_TIMEOUT_SECONDS = 10
        private const val KEEP_ALIVE_SECONDS = 300
        private const val DEFAULT_QOS = 1
    }
}