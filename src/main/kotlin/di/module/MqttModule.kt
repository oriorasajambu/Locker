package id.minion.di.module

import id.minion.data.datasource.MqttDataSource
import id.minion.data.datasource.RawMqttMessage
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

data class MqttConfig(
    val brokerUrl: String,
    val clientId: String,
    val username: String,
    val password: String
)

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
        get<MqttDataSource>().observeMessages().shareIn(get(), SharingStarted.Eagerly, replay = 0)
    }
}

