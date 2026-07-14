package id.minion.data.table

object DevicePairingRequestColumn {
    const val DEVICE_PAIRING_REQUESTS = "device_pairing_requests"
    const val ID = "id"
    const val USER_ID = "user_id"
    const val DEVICE_ID = "device_id"
    const val DEVICE_NAME = "device_name"
    const val PIN = "pin"
    const val CMD_KEY = "cmd_key"
    const val STATUS = "status"
    const val REQUESTED_AT = "requested_at"
    const val EXPIRES_AT = "expires_at"

    const val MAX_DEVICE_ID_LENGTH = 64
    const val MAX_DEVICE_NAME_LENGTH = 100
    const val MAX_CMD_KEY_LENGTH = 64
    const val MAX_PIN_LENGTH = 8
    const val MAX_STATUS_LENGTH = 20
}