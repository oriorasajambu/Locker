package id.minion.di.module

import id.minion.data.datasource.MqttDataSource
import id.minion.data.datasource.RawMqttMessage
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

val mqttModule = module {
    single<IMqttClient> { MqttClient("tcp://localhost:1883", "ktor-server-01", MemoryPersistence()) }
    single<MqttDataSource> { MqttDataSource(client = get()) }
    single<CoroutineScope> { CoroutineScope(SupervisorJob() + Dispatchers.IO) }
    single<SharedFlow<RawMqttMessage>> {
        get<MqttDataSource>().observeMessages().shareIn(get(), SharingStarted.Eagerly, replay = 0)
    }
}

