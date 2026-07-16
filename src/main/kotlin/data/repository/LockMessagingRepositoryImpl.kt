package id.minion.data.repository

import id.minion.constant.AppConstants
import id.minion.data.datasource.MqttDataSource
import id.minion.data.datasource.RawMqttMessage
import id.minion.data.mapper.*
import id.minion.domain.model.*
import id.minion.domain.repository.LockMessagingRepository
import id.minion.security.CommandSigner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.*

/**
 * Implementation of the [LockMessagingRepository] interface.
 *
 * This repository manages all MQTT communication related to device locking,
 * including subscribing to various event streams (logs, state, status, OTP requests)
 * and publishing commands to devices.
 */
class LockMessagingRepositoryImpl(
    private val dataSource: MqttDataSource,
    rawMessages: SharedFlow<RawMqttMessage>,
    scope: CoroutineScope
) : LockMessagingRepository {

    /**
     * A shared flow emitting [LogRequest] objects parsed from MQTT messages
     * related to device locking events.
     *
     * Filters messages based on the log suffix and maps them using `toLogPayload()`.
     *
     * @return A [SharedFlow] of [LogRequest].
     */
    override val logRequest: SharedFlow<LogRequest> = rawMessages
        .filter { it.topic.endsWith(AppConstants.Topic.TOPIC_LOG_SUFFIX) }
        .mapNotNull { it.toLogPayload() }
        .shareIn(scope, SharingStarted.Eagerly, replay = 0)

    /**
     * A shared flow emitting [LockStateUpdate] objects parsed from MQTT messages
     * indicating changes in device state.
     *
     * Filters messages based on the state suffix and maps them using `toLockStateUpdateOrNull()`.
     *
     * @return A [SharedFlow] of [LockStateUpdate].
     */
    override val stateUpdates: SharedFlow<LockStateUpdate> = rawMessages
        .filter { it.topic.endsWith(AppConstants.Topic.TOPIC_STATE_SUFFIX) }
        .mapNotNull { it.toLockStateUpdateOrNull() }
        .shareIn(scope, SharingStarted.Eagerly, replay = 0)

    /**
     * A shared flow emitting [LockStatusUpdate] objects parsed from MQTT messages
     * indicating the current status of a device.
     *
     * Filters messages based on the status suffix and maps them using `toLockStatusUpdateOrNull()`.
     *
     * @return A [SharedFlow] of [LockStatusUpdate].
     */
    override val statusUpdates: SharedFlow<LockStatusUpdate> = rawMessages
        .filter { it.topic.endsWith(AppConstants.Topic.TOPIC_STATUS_SUFFIX) }
        .mapNotNull { it.toLockStatusUpdateOrNull() }
        .shareIn(scope, SharingStarted.Eagerly, replay = 0)

    /**
     * A shared flow emitting [OtpVerificationRequest] objects parsed from MQTT messages
     * requesting OTP verification.
     *
     * Filters messages based on the verification suffix and maps them using `toOtpVerificationRequestOrNull()`.
     *
     * @return A [SharedFlow] of [OtpVerificationRequest].
     */
    override val otpRequests: SharedFlow<OtpVerificationRequest> = rawMessages
        .filter { it.topic.endsWith(AppConstants.Topic.TOPIC_VERIFY_SUFFIX) }
        .mapNotNull { it.toOtpVerificationRequestOrNull() }
        .shareIn(scope, SharingStarted.Eagerly, replay = 0)

    /**
     * Establishes the necessary MQTT connections and subscribes to all relevant topics.
     *
     * This method ensures the repository is listening for all required device events.
     */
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

    /**
     * Sends a command (e.g., lock/unlock) to a specific device via MQTT.
     *
     * The command payload is generated using the `toPayload()` extension function
     * on the provided [LockAction].
     *
     * @param deviceId The ID of the target device.
     * @param action The specific lock action to perform.
     */
    override suspend fun sendCommand(deviceId: String, action: LockAction, nonce: Long, cmdKey: String) {
        val sig = CommandSigner.signCommand(cmdKey, action.toWireValue(), nonce)
        dataSource.publish(
            topic = AppConstants.Topic.PUBLISH_TOPIC_COMMAND.format(deviceId),
            payload = toPayload(action, nonce, sig)
        )
    }

    /**
     * Publishes a signed `update_pin` command on the device `cmd` topic.
     *
     * The signature binds the new PIN (`update_pin|<pin>|<nonce>`) so a tampered PIN is rejected.
     */
    override suspend fun sendPinUpdate(deviceId: String, pin: String, nonce: Long, cmdKey: String) {
        val sig = CommandSigner.signUpdatePin(cmdKey, pin, nonce)
        dataSource.publish(
            topic = AppConstants.Topic.PUBLISH_TOPIC_COMMAND.format(deviceId),
            payload = toPinUpdatePayload(pin, nonce, sig)
        )
    }
}