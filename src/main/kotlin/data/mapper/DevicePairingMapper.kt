package id.minion.data.mapper

import id.minion.constant.AppConstants
import id.minion.data.datasource.RawMqttMessage
import id.minion.data.table.DevicePairingRequestTable
import id.minion.data.table.DevicePairingTable
import id.minion.domain.model.DevicePairing
import id.minion.domain.model.DevicePairingRequest
import id.minion.domain.model.PairingCompletionEvent
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.jetbrains.exposed.sql.ResultRow
import java.time.ZoneOffset

fun ResultRow.toDevicePairing() = DevicePairing(
    id = this[DevicePairingTable.id],
    userId = this[DevicePairingTable.userId],
    deviceId = this[DevicePairingTable.deviceId],
    deviceName = this[DevicePairingTable.deviceName],
    isActive = this[DevicePairingTable.isActive],
    pairedAt = this[DevicePairingTable.pairedAt].toInstant(ZoneOffset.UTC).toEpochMilli()
)

fun ResultRow.toDevicePairingRequest() = DevicePairingRequest(
    id = this[DevicePairingRequestTable.id],
    userId = this[DevicePairingRequestTable.userId],
    deviceId = this[DevicePairingRequestTable.deviceId],
    deviceName = this[DevicePairingRequestTable.deviceName],
    status = this[DevicePairingRequestTable.status],
    requestedAt = this[DevicePairingRequestTable.requestedAt].toInstant(ZoneOffset.UTC).toEpochMilli(),
    expiresAt = this[DevicePairingRequestTable.expiresAt].toInstant(ZoneOffset.UTC).toEpochMilli()
)

@Serializable
private data class PairingCompletePayload(val success: Boolean, val detail: String? = null)

private val pairingJson = Json { ignoreUnknownKeys = true }

fun RawMqttMessage.toPairingCompletionEventOrNull(): PairingCompletionEvent? {
    val deviceId = topic.split("/").getOrNull(AppConstants.Topic.TOPIC_INDEX) ?: return null
    val parsed = runCatching { pairingJson.decodeFromString<PairingCompletePayload>(payload) }.getOrNull() ?: return null
    return PairingCompletionEvent(deviceId = deviceId, success = parsed.success, detail = parsed.detail)
}