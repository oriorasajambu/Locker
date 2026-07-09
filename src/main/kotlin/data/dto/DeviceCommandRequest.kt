package id.minion.data.dto

import id.minion.domain.model.LockAction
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
)