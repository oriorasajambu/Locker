package id.minion.data.repository

import id.minion.constant.AppConstants
import id.minion.data.datasource.MqttDataSource
import id.minion.data.datasource.RawMqttMessage
import id.minion.data.mapper.toPairingCompletionEventOrNull
import id.minion.domain.model.PairingCompletionEvent
import id.minion.domain.repository.DevicePairingMessagingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class DevicePairedPayload(val paired: Boolean, val userId: Int, val pairedAt: Long)

class DevicePairingMessagingRepositoryImpl(
    private val dataSource: MqttDataSource,
    rawMessages: SharedFlow<RawMqttMessage>,
    scope: CoroutineScope
) : DevicePairingMessagingRepository {

    override val pairingCompletions: SharedFlow<PairingCompletionEvent> = rawMessages
        .filter { it.topic.endsWith(AppConstants.Topic.TOPIC_PAIRING_COMPLETE) }
        .mapNotNull { it.toPairingCompletionEventOrNull() }
        .shareIn(scope, SharingStarted.Eagerly, replay = 0)

    override suspend fun publishPaired(deviceId: String, userId: Int, pairedAt: Long) = withContext(Dispatchers.IO) {
        dataSource.publish(
            topic = AppConstants.Topic.PUBLISH_TOPIC_PAIRING.format(deviceId),
            payload = Json.encodeToString(DevicePairedPayload.serializer(), DevicePairedPayload(true, userId, pairedAt))
        )
    }
}