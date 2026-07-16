package id.minion.data.datasource

import id.minion.data.table.LockEventLogTable
import id.minion.domain.model.LogRequest
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * Data source for logging lock events.
 *
 * This class handles the insertion of lock event logs into the database,
 * ensuring all database operations are performed within a suspended transaction on the IO dispatcher.
 */
class LockLogDataSource {

    /**
     * Inserts a new lock event log entry into the database.
     *
     * @param logRequest The LogRequest object containing the details of the lock event.
     */
    suspend fun insert(logRequest: LogRequest) = newSuspendedTransaction(Dispatchers.IO) {
        LockEventLogTable.insert {
            it[deviceId] = logRequest.deviceId
            it[event] = logRequest.event
            it[eventSource] = logRequest.eventSource
            it[success] = logRequest.success
            it[detail] = logRequest.detail
            it[timestamp] = logRequest.timeStamp.toLocalDateTimeOrNow()
        }
    }

    /**
     * Converts a string timestamp to a LocalDateTime object.
     *
     * If the string is not a perfectly formed ISO-8601 string, it falls back to the current time
     * to prevent data loss.
     *
     * @return The parsed LocalDateTime or the current time if parsing fails.
     */
    private fun String.toLocalDateTimeOrNow(): LocalDateTime =
        runCatching { LocalDateTime.parse(this) }.getOrElse { LocalDateTime.now(ZoneOffset.UTC) }
}