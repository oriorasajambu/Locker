package id.minion.data.datasource

import id.minion.data.mapper.toLockEventLog
import id.minion.data.table.LockEventLogTable
import id.minion.domain.model.LockEventLog
import id.minion.domain.model.LogRequest
import id.minion.domain.model.LogScope
import id.minion.utils.PageRequest
import id.minion.utils.PagedResponse
import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.sql.Op
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.greaterEq
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.or
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * Data source for reading and logging lock events.
 *
 * This class handles the insertion and paginated retrieval of lock event logs,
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
     * Retrieves a page of lock event logs for the given scopes, newest first.
     *
     * Each [LogScope] pairs a device with the earliest instant the caller may see, so devices that
     * changed hands only expose events from the current owner's pairing date onward.
     *
     * Ordering is `timestamp DESC, id DESC`. The secondary key matters: MQTT-ingested events
     * frequently share a timestamp, and a non-deterministic tie-break makes rows shift between
     * pages under `LIMIT`/`OFFSET`.
     *
     * An empty [scopes] short-circuits to an empty page — no query is issued.
     *
     * @param scopes The devices to include, each with its own cutoff. Callers are responsible for
     *   having already restricted this list to devices the requester owns.
     * @param pageRequest Contains pagination details (limit, offset, page).
     * @return A [PagedResponse] containing the log entries and pagination metadata.
     */
    suspend fun findByScopes(scopes: List<LogScope>, pageRequest: PageRequest): PagedResponse<LockEventLog> {
        if (scopes.isEmpty()) return PagedResponse(emptyList(), pageRequest.page, pageRequest.limit, 0L)

        val condition: Op<Boolean> = scopes.fold(Op.FALSE as Op<Boolean>) { acc, scope ->
            acc or ((LockEventLogTable.deviceId eq scope.deviceId) and
                    (LockEventLogTable.timestamp greaterEq scope.since))
        }

        return newSuspendedTransaction(Dispatchers.IO) {
            val total = LockEventLogTable.selectAll().where(condition).count()
            val data = LockEventLogTable.selectAll()
                .where(condition)
                .orderBy(
                    LockEventLogTable.timestamp to SortOrder.DESC,
                    LockEventLogTable.id to SortOrder.DESC
                )
                .limit(pageRequest.limit)
                .offset(pageRequest.offset)
                .map { it.toLockEventLog() }
            PagedResponse(data, pageRequest.page, pageRequest.limit, total)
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