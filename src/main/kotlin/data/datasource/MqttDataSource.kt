package id.minion.data.datasource

import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import org.eclipse.paho.client.mqttv3.IMqttClient
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken
import org.eclipse.paho.client.mqttv3.MqttCallback
import org.eclipse.paho.client.mqttv3.MqttConnectOptions
import org.eclipse.paho.client.mqttv3.MqttMessage

data class RawMqttMessage(val topic: String, val payload: String)

/**
 * Thin wrapper around the Paho client. Knows nothing about locks, OTPs,
 * or business rules — just connects, subscribes, publishes, and emits
 * whatever bytes arrive.
 */
class MqttDataSource(private val client: IMqttClient) {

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

    fun connect(topics: List<String>) {
        val options = MqttConnectOptions().apply {
            isCleanSession = true
            connectionTimeout = CONNECTION_TIMEOUT_SECONDS
            keepAliveInterval = KEEP_ALIVE_SECONDS
        }
        client.connect(options)
        topics.forEach { client.subscribe(it) }
    }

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