package id.minion.data.dto

import id.minion.constant.AppConstants
import id.minion.utils.validation.Validatable
import id.minion.utils.validation.Validator
import kotlinx.serialization.Serializable

/**
 * Data Transfer Objects (DTOs) related to the device pairing process.
 *
 * This file contains the request and response structures for initiating and managing
 * the pairing of a new device.
 */

/**
 * Request object used to initiate the device pairing process.
 *
 * This DTO includes the unique device ID and an optional name for the device.
 * It implements [Validatable] to enforce business rules on the input data.
 *
 * @property deviceId The unique identifier of the device to be paired. Must not be blank and must be <= 64 characters.
 * @property deviceName An optional human-readable name for the device.
 */
@Serializable
data class InitiateDevicePairingRequest(
    val deviceId: String,
    val deviceName: String? = null,
    val pin: String
) : Validatable {
    override fun Validator.rules() {
        rule("deviceId", deviceId.isNotBlank()) { AppConstants.Message.BLANK_MESSAGE }
        rule("deviceId", deviceId.length <= 64) { AppConstants.Message.EXCEED_CHAR_MESSAGE.format(64) }
        rule("deviceName", deviceName == null || deviceName.isNotBlank()) { AppConstants.Message.BLANK_MESSAGE }
        pinRules(pin)
    }
}

/**
 * Shared PIN validation rules for pairing and PIN updates: non-blank, digits only, and within the
 * firmware's length bounds. Mirrors the ESP32 keypad PIN contract.
 */
fun Validator.pinRules(pin: String) {
    rule("pin", pin.isNotBlank()) { AppConstants.Message.BLANK_MESSAGE }
    rule("pin", pin.all { it in '0'..'9' }) { AppConstants.Message.PIN_DIGITS_ONLY }
    rule("pin", pin.length >= AppConstants.Pin.MIN_LENGTH) {
        AppConstants.Message.MINIMUM_CHAR_MESSAGE.format(AppConstants.Pin.MIN_LENGTH)
    }
    rule("pin", pin.length <= AppConstants.Pin.MAX_LENGTH) {
        AppConstants.Message.EXCEED_CHAR_MESSAGE.format(AppConstants.Pin.MAX_LENGTH)
    }
}

/**
 * Request to change the keypad PIN of a device already paired to the caller.
 *
 * @property deviceId The target device.
 * @property pin The new keypad PIN (digits only, within the configured length bounds).
 */
@Serializable
data class UpdatePinRequest(
    val deviceId: String,
    val pin: String
) : Validatable {
    override fun Validator.rules() {
        rule("deviceId", deviceId.isNotBlank()) { AppConstants.Message.BLANK_MESSAGE }
        pinRules(pin)
    }
}

/**
 * Response object returned after a device pairing request.
 *
 * Contains the device ID, the current status of the pairing, and the expiration time of the pairing session.
 *
 * @property deviceId The unique identifier of the device.
 * @property status The current status of the pairing (e.g., PENDING, SUCCESS).
 * @property expiresAt The timestamp (in milliseconds) when the pairing session expires.
 */
@Serializable
data class DevicePairingRequestResponse(
    val deviceId: String,
    val status: String,
    val expiresAt: Long
)

/**
 * Converts a DevicePairingRequest object into a DevicePairingRequestResponse object.
 *
 * This function maps the internal state of the request to the external response format.
 *
 * @receiver The DevicePairingRequest instance to convert.
 * @return A DevicePairingRequestResponse object.
 */
fun DevicePairingRequest.toResponse() = DevicePairingRequestResponse(
    deviceId = deviceId,
    status = status.name,
    expiresAt = expiresAt
)