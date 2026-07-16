package id.minion.data.mapper

import id.minion.constant.AppConstants
import id.minion.data.datasource.RawMqttMessage
import id.minion.data.dto.DevicePairingRequest
import id.minion.data.dto.DevicePairingResponse
import id.minion.data.table.DevicePairingRequestTable
import id.minion.data.table.DevicePairingTable
import id.minion.domain.model.DevicePairing
import id.minion.domain.model.PairingCompletionEvent
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.jetbrains.exposed.sql.ResultRow
import java.time.ZoneOffset

/**
 * Provides utility functions for mapping data between database rows, domain models,
 * and Data Transfer Objects (DTOs) within the device pairing module.
 */

/**
 * Converts an Exposed SQL [ResultRow] into a [DevicePairing] domain model.
 *
 * This function maps the database fields to the internal domain representation.
 *
 * @receiver The SQL result row containing device pairing data.
 * @return A fully populated [DevicePairing] object.
 */
fun ResultRow.toDevicePairing(): DevicePairing = DevicePairing(
    id = this[DevicePairingTable.id],
    userId = this[DevicePairingTable.userId],
    deviceId = this[DevicePairingTable.deviceId],
    deviceName = this[DevicePairingTable.deviceName],
    pin = this[DevicePairingTable.pin],
    cmdKey = this[DevicePairingTable.cmdKey],
    isActive = this[DevicePairingTable.isActive],
    pairedAt = this[DevicePairingTable.pairedAt].toInstant(ZoneOffset.UTC).toEpochMilli(),
    lastNonce = this[DevicePairingTable.lastNonce]
)

/**
 * Converts an Exposed SQL [ResultRow] into a [DevicePairingRequest] DTO.
 *
 * This function maps the database fields to the external data transfer object used for requests.
 *
 * @receiver The SQL result row containing device pairing request data.
 * @return A fully populated [DevicePairingRequest] object.
 */
fun ResultRow.toDevicePairingRequest(): DevicePairingRequest = DevicePairingRequest(
    id = this[DevicePairingRequestTable.id],
    userId = this[DevicePairingRequestTable.userId],
    deviceId = this[DevicePairingRequestTable.deviceId],
    deviceName = this[DevicePairingRequestTable.deviceName],
    pin = this[DevicePairingRequestTable.pin],
    cmdKey = this[DevicePairingRequestTable.cmdKey],
    status = this[DevicePairingRequestTable.status],
    requestedAt = this[DevicePairingRequestTable.requestedAt].toInstant(ZoneOffset.UTC).toEpochMilli(),
    expiresAt = this[DevicePairingRequestTable.expiresAt].toInstant(ZoneOffset.UTC).toEpochMilli()
)

/**
 * Converts a list of [DevicePairing] domain models into a list of [DevicePairingResponse] DTOs.
 *
 * This is typically used when preparing data for an API response.
 *
 * @param deviceList The list of domain models to convert.
 * @return A list of [DevicePairingResponse] objects suitable for API response.
 */
fun List<DevicePairing>.toResponse(): List<DevicePairingResponse> {
    return this.map { device ->
        DevicePairingResponse(
            id = device.id,
            deviceId = device.deviceId,
            deviceName = device.deviceName,
            isActive = device.isActive,
            pairedAt = device.pairedAt
        )
    }
}

/**
 * Internal data class representing the expected JSON payload received from the MQTT topic
 * for pairing completion events.
 */
@Serializable
private data class PairingCompletePayload(
    val deviceId: String,
    val status: String? = null,
    val timeStamp: String
)

/**
 * JSON parser instance configured to ignore unknown keys during deserialization,
 * ensuring robustness against schema changes in the MQTT payload.
 */
private val pairingJson = Json { ignoreUnknownKeys = true }

/**
 * Parses a raw MQTT message into a [PairingCompletionEvent] if the message format is valid.
 *
 * It extracts the device ID from the MQTT topic structure and deserializes the JSON payload.
 *
 * @receiver The raw MQTT message containing the payload.
 * @return A [PairingCompletionEvent] if parsing is successful, otherwise null.
 */
fun RawMqttMessage.toPairingCompletionEventOrNull(): PairingCompletionEvent? {
    val deviceId = topic.split("/").getOrNull(AppConstants.Topic.TOPIC_INDEX) ?: return null
    val parsed =
        runCatching { pairingJson.decodeFromString<PairingCompletePayload>(payload) }.getOrNull() ?: return null
    return PairingCompletionEvent(deviceId = deviceId, success = true, detail = parsed.status)
}