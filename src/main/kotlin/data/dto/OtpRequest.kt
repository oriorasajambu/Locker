package id.minion.data.dto

import id.minion.constant.AppConstants
import id.minion.data.table.OtpColumn
import id.minion.utils.validation.Validatable
import id.minion.utils.validation.Validator
import kotlinx.serialization.Serializable

@Serializable
data class OtpRequest(
    val deviceId: String
): Validatable {
    override fun Validator.rules() {
        rule(OtpColumn.DEVICE_ID, deviceId.isNotBlank()) { AppConstants.Message.BLANK_MESSAGE }
    }
}