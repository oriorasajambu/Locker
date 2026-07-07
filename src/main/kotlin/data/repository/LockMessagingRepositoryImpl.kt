package id.minion.data.repository

import id.minion.constant.AppConstants
import id.minion.data.datasource.MqttDataSource
import id.minion.data.datasource.RawMqttMessage
import id.minion.data.mapper.*
import id.minion.domain.model.*
import id.minion.domain.repository.LockMessagingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.*

class LockMessagingRepositoryImpl(
    private val dataSource: MqttDataSource,
    rawMessages: SharedFlow<RawMqttMessage>,
    scope: CoroutineScope
) : LockMessagingRepository {

    override val logRequest: SharedFlow<LogRequest> = rawMessages
        .filter { it.topic.endsWith(AppConstants.Topic.TOPIC_LOG_SUFFIX) }
        .mapNotNull { it.toLogPayload() }
        .shareIn(scope, SharingStarted.Eagerly, replay = 0)

    override val stateUpdates: SharedFlow<LockStateUpdate> = rawMessages
        .filter { it.topic.endsWith(AppConstants.Topic.TOPIC_STATE_SUFFIX) }
        .mapNotNull { it.toLockStateUpdateOrNull() }
        .shareIn(scope, SharingStarted.Eagerly, replay = 0)

    override val statusUpdates: SharedFlow<LockStatusUpdate> = rawMessages
        .filter { it.topic.endsWith(AppConstants.Topic.TOPIC_STATUS_SUFFIX) }
        .mapNotNull { it.toLockStatusUpdateOrNull() }
        .shareIn(scope, SharingStarted.Eagerly, replay = 0)

    override val otpRequests: SharedFlow<OtpVerificationRequest> = rawMessages
        .filter { it.topic.endsWith(AppConstants.Topic.TOPIC_VERIFY_SUFFIX) }
        .mapNotNull { it.toOtpVerificationRequestOrNull() }
        .shareIn(scope, SharingStarted.Eagerly, replay = 0)

    override fun connect() {
        dataSource.connect(
            topics = listOf(
                AppConstants.Topic.TOPIC_LOG_WILDCARD,
                AppConstants.Topic.TOPIC_STATE_WILDCARD,
                AppConstants.Topic.TOPIC_STATUS_WILDCARD,
                AppConstants.Topic.TOPIC_VERIFY_WILDCARD,
                AppConstants.Topic.TOPIC_PAIRING_WILDCARD,
            )
        )
    }

    override suspend fun sendCommand(deviceId: String, action: LockAction) {
        dataSource.publish(
            topic = AppConstants.Topic.PUBLISH_TOPIC_COMMAND.format(deviceId),
            payload = action.toPayload()
        )
    }
}