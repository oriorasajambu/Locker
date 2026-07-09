package id.minion.di.module

import id.minion.data.datasource.MqttDataSource
import id.minion.data.datasource.RawMqttMessage
import id.minion.security.MqttTrafficController.filterPublishAbuse
import io.ktor.server.config.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.shareIn
import org.eclipse.paho.client.mqttv3.IMqttClient
import org.eclipse.paho.client.mqttv3.MqttClient
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence
import org.koin.dsl.module

/**
 * Configuration data class for MQTT connection parameters.
 *
 * @property brokerUrl The URL of the MQTT broker.
 * @property clientId The unique client ID for the MQTT connection.
 * @property username The username for MQTT authentication.
 * @property password The password for MQTT authentication.
 */
data class MqttConfig(
    val brokerUrl: String,
    val clientId: String,
    val username: String,
    val password: String
)

/**
 * Koin module for providing MQTT-related dependencies.
 *
 * This module configures and provides the MQTT client, the configuration object,
 * the data source for raw MQTT messages, and a shared flow of incoming messages.
 */
val mqttModule = module {
    single {
        val config = get<ApplicationConfig>()
        MqttConfig(
            brokerUrl = config.property("mqtt.brokerUrl").getString(),
            clientId = config.property("mqtt.clientId").getString(),
            username = config.property("mqtt.username").getString(),
            password = config.property("mqtt.password").getString(),
        )
    }
    single<IMqttClient> {
        val config = get<MqttConfig>()
        MqttClient(config.brokerUrl, config.clientId, MemoryPersistence())
    }
    single<MqttDataSource> { MqttDataSource(mqttConfig = get(), client = get()) }
    single<CoroutineScope> { CoroutineScope(SupervisorJob() + Dispatchers.IO) }
    single<SharedFlow<RawMqttMessage>> {
        get<MqttDataSource>()
            .observeMessages()
            .filterPublishAbuse()
            .shareIn(get(), SharingStarted.Eagerly, replay = 0)
    }
}