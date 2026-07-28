package id.minion.data.table

import id.minion.data.table.LockEventLogTable.detail
import id.minion.data.table.LockEventLogTable.deviceId
import id.minion.data.table.LockEventLogTable.event
import id.minion.data.table.LockEventLogTable.eventSource
import id.minion.data.table.LockEventLogTable.id
import id.minion.data.table.LockEventLogTable.success
import id.minion.data.table.LockEventLogTable.timestamp
import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime

/**
 * Exposed SQL table definition for the 'lock_event_logs' table.
 *
 * Audit trail for lock-related events (OTP attempts, unlock/deny decisions,
 * device status). Kept separate from [UserLogTable] because entries are
 * keyed by [deviceId] (an ESP32 identifier), not a [UserTable] row.
 *
 * @property id The unique identifier of the log entry (Primary Key).
 * @property deviceId The device the event relates to.
 * @property event Short label for what happened (e.g. "otp_verify", "unlock").
 * @property eventSource Where the event originated (e.g. "keypad", "app", "server").
 * @property success Outcome of the event, as reported by the source.
 * @property detail Free-text detail about the event.
 * @property timestamp The time the event occurred.
 */
object LockEventLogTable : Table(LockEventLogColumn.LOCK_EVENT_LOGS) {
    val id = integer(LockEventLogColumn.ID).autoIncrement()
    val deviceId = varchar(LockEventLogColumn.DEVICE_ID, LockEventLogColumn.MAX_DEVICE_ID_LENGTH)
    val event = varchar(LockEventLogColumn.EVENT, LockEventLogColumn.MAX_EVENT_LENGTH)
    val eventSource = varchar(LockEventLogColumn.EVENT_SOURCE, LockEventLogColumn.MAX_SOURCE_LENGTH)
    val success = varchar(LockEventLogColumn.SUCCESS, LockEventLogColumn.MAX_SUCCESS_LENGTH)
    val detail = varchar(LockEventLogColumn.DETAIL, LockEventLogColumn.MAX_DETAIL_LENGTH)

    val timestamp = datetime(LockEventLogColumn.TIMESTAMP)

    override val primaryKey = PrimaryKey(id)

    init {
        // Serves the owner-scoped log read: filter by device, order by recency.
        // This is an append-only audit trail that grows unbounded, so the scan matters.
        index(isUnique = false, deviceId, timestamp)
    }
}