package id.minion.data.repository

import id.minion.data.datasource.MqttDataSource
import id.minion.data.mapper.*
import id.minion.domain.model.*
import id.minion.domain.repository.LockMessagingRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.*



class LockMessagingRepositoryImpl(
    private val dataSource: MqttDataSource,
    scope: CoroutineScope
) : LockMessagingRepository {

    private val rawMessages = dataSource.observeMessages()
        .shareIn(scope, SharingStarted.Eagerly, replay = 0)

    override val logRequest: SharedFlow<LogRequest> = rawMessages
        .filter { it.topic.endsWith(TOPIC_LOG_SUFFIX) }
        .mapNotNull { it.toLogPayload() }
        .shareIn(scope, SharingStarted.Eagerly, replay = 0)

    override val stateUpdates: SharedFlow<LockStateUpdate> = rawMessages
        .filter { it.topic.endsWith(TOPIC_STATE_SUFFIX) }
        .mapNotNull { it.toLockStateUpdateOrNull() }
        .shareIn(scope, SharingStarted.Eagerly, replay = 0)

    override val statusUpdates: SharedFlow<LockStatusUpdate> = rawMessages
        .filter { it.topic.endsWith(TOPIC_STATUS_SUFFIX) }
        .mapNotNull { it.toLockStatusUpdateOrNull() }
        .shareIn(scope, SharingStarted.Eagerly, replay = 0)

    override val otpRequests: SharedFlow<OtpVerificationRequest> = rawMessages
        .filter { it.topic.endsWith(TOPIC_VERIFY_SUFFIX) }
        .mapNotNull { it.toOtpVerificationRequestOrNull() }
        .shareIn(scope, SharingStarted.Eagerly, replay = 0)

    override fun connect() {
        dataSource.connect(
            topics = listOf(
                TOPIC_LOG_WILDCARD,
                TOPIC_STATE_WILDCARD,
                TOPIC_STATUS_WILDCARD,
                TOPIC_VERIFY_WILDCARD,
            )
        )
    }

    override suspend fun sendCommand(deviceId: String, action: LockAction) {
        dataSource.publish(topic = "$BASE_TOPIC/$deviceId/cmd", payload = action.toPayload())
    }

    companion object {
        private const val BASE_TOPIC = "home/lock"
        private const val TOPIC_LOG_WILDCARD = "$BASE_TOPIC/+/log"
        private const val TOPIC_STATE_WILDCARD = "$BASE_TOPIC/+/state"
        private const val TOPIC_STATUS_WILDCARD = "$BASE_TOPIC/+/status"
        private const val TOPIC_VERIFY_WILDCARD = "$BASE_TOPIC/+/guest_pin/status"
        private const val TOPIC_LOG_SUFFIX = "/log"
        private const val TOPIC_STATE_SUFFIX = "/state"
        private const val TOPIC_STATUS_SUFFIX = "/status"
        private const val TOPIC_VERIFY_SUFFIX = "/guest_pin/status"
    }
}