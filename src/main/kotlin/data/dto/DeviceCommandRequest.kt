package id.minion.data.dto

import id.minion.constant.AppConstants
import id.minion.domain.model.LockAction
import id.minion.utils.validation.Validatable
import id.minion.utils.validation.Validator
import kotlinx.serialization.Serializable

/**
 * Data Transfer Object (DTO) used to send commands to a device.
 *
 * This request encapsulates a specific action that the device should perform,
 * such as locking or unlocking.
 *
 * @property action The specific action to be performed by the device (e.g., LockAction.LOCK, LockAction.UNLOCK).
 */
@Serializable
data class DeviceCommandRequest(
    val deviceId: String,
    val action: LockAction
): Validatable {
    override fun Validator.rules() {
        rule("deviceId", deviceId.isNotEmpty()) { AppConstants.Message.BLANK_MESSAGE }
        rule("action", action in setOf(LockAction.LOCK, LockAction.UNLOCK)) {
            "must be LOCK or UNLOCK"
        }
    }
}