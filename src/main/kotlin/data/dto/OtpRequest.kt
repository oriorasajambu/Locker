package id.minion.data.dto

import id.minion.constant.AppConstants
import id.minion.data.table.OtpColumn
import id.minion.utils.validation.Validatable
import id.minion.utils.validation.Validator
import kotlinx.serialization.Serializable

/**
 * Data Transfer Object (DTO) used to request an OTP (One-Time Password) for a device.
 *
 * This object encapsulates the device ID required to initiate the OTP process.
 * It implements [Validatable] to ensure the device ID is provided.
 *
 * @property deviceId The unique identifier of the device for which the OTP is requested. Must not be blank.
 */
@Serializable
data class OtpRequest(
    val deviceId: String
) : Validatable {
    override fun Validator.rules() {
        rule(OtpColumn.DEVICE_ID, deviceId.isNotBlank()) { AppConstants.Message.BLANK_MESSAGE }
    }
}