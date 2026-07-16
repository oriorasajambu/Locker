package id.minion.data.mapper

import id.minion.constant.AppConstants
import id.minion.data.datasource.RawMqttMessage
import id.minion.domain.model.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * Mapper class providing utility functions for converting between raw MQTT messages
 * and various domain models and request objects related to device locking and logging.
 */

/**
 * Internal data class representing the expected JSON payload for a device log event.
 */
@Serializable
private data class LogPayload(
    val timeStamp: String,
    val deviceId: String,
    val event: String,
    val source: String,
    val success: String,
    val detail: String,
)

/**
 * Internal data class representing the expected JSON payload for an OTP verification request.
 */
@Serializable
private data class OtpPayload(
    val userId: Int,
    val otp: String,
    // Optional so an unsigned/malformed-but-identifiable submission still parses and can be
    // rejected + logged by the Layer-3 check, rather than being silently dropped here.
    val nonce: Long? = null,
    val sig: String? = null
)

/**
 * Internal data class representing the expected JSON payload for a device state update.
 */
@Serializable
private data class StatePayload(val state: String)

/**
 * Internal data class representing the expected JSON payload for a device status update.
 */
@Serializable
private data class StatusPayload(val status: String)

/**
 * Internal data class representing the expected JSON payload for a lock command action.
 */
@Serializable
private data class LockCommandPayload(
    val timeStamp: String,
    val action: String,
    val nonce: Long,
    val sig: String,
)

/**
 * Internal data class representing the outgoing `update_pin` command payload.
 *
 * Matches the ESP32 contract exactly: `{"action":"update_pin","pin":...,"nonce":...,"sig":...}`.
 */
@Serializable
private data class PinCommandPayload(
    val action: String,
    val pin: String,
    val nonce: Long,
    val sig: String,
)

/**
 * JSON parser instance configured to ignore unknown keys during deserialization,
 * ensuring robustness against schema changes in the MQTT payloads.
 */
private val json = Json { ignoreUnknownKeys = true }

/**
 * Parses a raw MQTT message into a [LogRequest] object.
 *
 * It extracts the device ID from the topic and deserializes the JSON payload.
 *
 * @receiver The raw MQTT message containing the payload.
 * @return A [LogRequest] object if parsing is successful, otherwise null.
 */
fun RawMqttMessage.toLogPayload(): LogRequest? {
    val deviceId = topic.split("/").getOrNull(AppConstants.Topic.TOPIC_INDEX) ?: return null
    val log = runCatching { json.decodeFromString<LogPayload>(payload) }.getOrNull() ?: return null
    return LogRequest(
        timeStamp = log.timeStamp,
        deviceId = deviceId,
        event = log.event,
        eventSource = log.source,
        success = log.success,
        detail = log.detail
    )
}

/**
 * Parses a raw MQTT message into a [LockStateUpdate] object.
 *
 * It extracts the device ID from the topic and deserializes the JSON payload.
 *
 * @receiver The raw MQTT message containing the payload.
 * @return A [LockStateUpdate] object if parsing is successful, otherwise null.
 */
fun RawMqttMessage.toLockStateUpdateOrNull(): LockStateUpdate? {
    val deviceId = topic.split("/").getOrNull(AppConstants.Topic.TOPIC_INDEX) ?: return null
    val state = runCatching { json.decodeFromString<StatePayload>(payload).state }.getOrNull() ?: return null
    return LockStateUpdate(deviceId, state)
}

/**
 * Parses a raw MQTT message into a [LockStatusUpdate] object.
 *
 * It extracts the device ID from the topic and deserializes the JSON payload.
 *
 * @receiver The raw MQTT message containing the payload.
 * @return A [LockStatusUpdate] object if parsing is successful, otherwise null.
 */
fun RawMqttMessage.toLockStatusUpdateOrNull(): LockStatusUpdate? {
    val deviceId = topic.split("/").getOrNull(AppConstants.Topic.TOPIC_INDEX) ?: return null
    val status = runCatching { json.decodeFromString<StatusPayload>(payload).status }.getOrNull() ?: return null
    return LockStatusUpdate(deviceId, status)
}

/**
 * Parses a raw MQTT message into an [OtpVerificationRequest] object.
 *
 * It extracts the device ID from the topic and deserializes the JSON payload.
 *
 * @receiver The raw MQTT message containing the payload.
 * @return An [OtpVerificationRequest] object if parsing is successful, otherwise null.
 */
fun RawMqttMessage.toOtpVerificationRequestOrNull(): OtpVerificationRequest? {
    val deviceId = topic.split("/").getOrNull(AppConstants.Topic.TOPIC_INDEX) ?: return null
    val payload = runCatching { json.decodeFromString<OtpPayload>(payload) }.getOrNull() ?: return null
    // Missing nonce/sig map to values that always fail the Layer-3 check (empty sig never matches
    // the HMAC), so the collector rejects + logs the submission instead of it being dropped here.
    return OtpVerificationRequest(payload.userId, deviceId, payload.otp, payload.nonce ?: 0L, payload.sig ?: "")
}

/**
 * Converts a [LockAction] enum value into a JSON payload string for sending a lock command.
 *
 * The payload includes a timestamp and the action value.
 *
 * @return A JSON string representing the lock command payload.
 */
fun toPayload(action: LockAction, nonce: Long, sig: String): String {
    return json.encodeToString(
        LockCommandPayload(
            timeStamp = LocalDateTime.now(ZoneOffset.UTC).toString(),
            action = action.toWireValue(),
            nonce = nonce,
            sig = sig,
        )
    )
}

/**
 * Builds the JSON payload for an `update_pin` command published on the device `cmd` topic.
 *
 * @param pin The new keypad PIN.
 * @param nonce The command nonce (also part of the signed string).
 * @param sig The HMAC signature over `update_pin|<pin>|<nonce>`.
 * @return A JSON string matching the ESP32 `update_pin` contract.
 */
fun toPinUpdatePayload(pin: String, nonce: Long, sig: String): String {
    return json.encodeToString(
        PinCommandPayload(
            action = AppConstants.Command.UPDATE_PIN,
            pin = pin,
            nonce = nonce,
            sig = sig,
        )
    )
}