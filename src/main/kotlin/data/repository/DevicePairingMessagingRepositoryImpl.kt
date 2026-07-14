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

/**
 * Implementation of the [DevicePairingMessagingRepository] interface.
 *
 * This repository handles the asynchronous processing of MQTT messages related to
 * device pairing events, including filtering, mapping, and publishing pairing completion status.
 */
class DevicePairingMessagingRepositoryImpl(
    private val dataSource: MqttDataSource,
    rawMessages: SharedFlow<RawMqttMessage>,
    scope: CoroutineScope
) : DevicePairingMessagingRepository {

    /**
     * A shared flow that emits [PairingCompletionEvent] whenever a relevant MQTT message
     * is received and successfully parsed.
     *
     * The flow filters messages based on the pairing complete topic and maps them
     * using the `toPairingCompletionEventOrNull` extension function.
     *
     * @return A [SharedFlow] of [PairingCompletionEvent].
     */
    override val pairingCompletions: SharedFlow<PairingCompletionEvent> = rawMessages
        .filter { it.topic.endsWith(AppConstants.Topic.TOPIC_PAIRING_COMPLETE) }
        .mapNotNull { it.toPairingCompletionEventOrNull() }
        .shareIn(scope, SharingStarted.Eagerly, replay = 0)

    /**
     * Publishes a pairing completion event to the designated MQTT topic.
     *
     * This function sends a structured payload indicating the pairing status
     * to the relevant device.
     *
     * @param deviceId The ID of the device involved in the pairing.
     * @param userId The ID of the user associated with the pairing.
     * @param pairedAt The timestamp when the pairing occurred.
     * @throws Exception if the MQTT publishing fails.
     */
    override suspend fun publishPaired(
        deviceId: String,
        userId: Int,
        pairedAt: Long,
        cmdKey: String,
        pin: String
    ) = withContext(Dispatchers.IO) {
        dataSource.publish(
            topic = AppConstants.Topic.PUBLISH_TOPIC_PAIRING.format(deviceId),
            payload = Json.encodeToString(
                DevicePairedPayload.serializer(),
                DevicePairedPayload(true, userId, pairedAt, cmdKey, pin)
            )
        )
    }
}

/**
 * Internal data class representing the payload published when a device pairing is completed.
 */
@Serializable
private data class DevicePairedPayload(
    val paired: Boolean,
    val userId: Int,
    val pairedAt: Long,
    val cmdKey: String,
    val pin: String,
)