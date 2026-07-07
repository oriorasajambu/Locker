package id.minion.data.table

object LockEventLogColumn {
    const val LOCK_EVENT_LOGS = "lock_event_logs"
    const val ID = "id"
    const val DEVICE_ID = "device_id"
    const val EVENT = "event"
    const val EVENT_SOURCE = "event_source"
    const val SUCCESS = "success"
    const val DETAIL = "detail"
    const val TIMESTAMP = "timestamp"

    const val MAX_DEVICE_ID_LENGTH = 64
    const val MAX_EVENT_LENGTH = 50
    const val MAX_SOURCE_LENGTH = 50
    const val MAX_SUCCESS_LENGTH = 10
    const val MAX_DETAIL_LENGTH = 255
}