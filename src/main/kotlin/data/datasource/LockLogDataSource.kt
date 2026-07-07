package id.minion.data.datasource

import id.minion.data.table.LockEventLogTable
import id.minion.domain.model.LogRequest
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import java.time.LocalDateTime

class LockLogDataSource {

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

    /** Devices don't always send perfectly-formed ISO-8601 strings — fall back rather than lose the log. */
    private fun String.toLocalDateTimeOrNow(): LocalDateTime =
        runCatching { LocalDateTime.parse(this) }.getOrElse { LocalDateTime.now() }
}