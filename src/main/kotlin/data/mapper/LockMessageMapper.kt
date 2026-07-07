package id.minion.data.mapper

import id.minion.constant.AppConstants
import id.minion.data.datasource.RawMqttMessage
import id.minion.domain.model.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.LocalDateTime
import java.time.ZoneOffset

@Serializable
private data class LogPayload(
    val timeStamp: String,
    val deviceId: String,
    val event: String,
    val source: String,
    val success: String,
    val detail: String,
)

@Serializable
private data class OtpPayload(val otp: String)

@Serializable
private data class StatePayload(val state: String)

@Serializable
private data class StatusPayload(val status: String)

@Serializable
private data class LockCommandPayload(
    val timeStamp: String,
    val action: String
)

private val json = Json { ignoreUnknownKeys = true }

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

fun RawMqttMessage.toLockStateUpdateOrNull(): LockStateUpdate? {
    val deviceId = topic.split("/").getOrNull(AppConstants.Topic.TOPIC_INDEX) ?: return null
    val state = runCatching { json.decodeFromString<StatePayload>(payload).state }.getOrNull() ?: return null
    return LockStateUpdate(deviceId, state)
}

fun RawMqttMessage.toLockStatusUpdateOrNull(): LockStatusUpdate? {
    val deviceId = topic.split("/").getOrNull(AppConstants.Topic.TOPIC_INDEX) ?: return null
    val status = runCatching { json.decodeFromString<StatusPayload>(payload).status }.getOrNull() ?: return null
    return LockStatusUpdate(deviceId, status)
}

fun RawMqttMessage.toOtpVerificationRequestOrNull(): OtpVerificationRequest? {
    val deviceId = topic.split("/").getOrNull(AppConstants.Topic.TOPIC_INDEX) ?: return null
    val otp = runCatching { json.decodeFromString<OtpPayload>(payload).otp }.getOrNull() ?: return null
    return OtpVerificationRequest(deviceId, otp)
}

fun LockAction.toPayload(): String = json.encodeToString(
    LockCommandPayload(
        timeStamp = LocalDateTime.now(ZoneOffset.UTC).toString(),
        action = toWireValue()
    )
)