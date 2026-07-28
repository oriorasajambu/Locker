package id.minion.domain.repository

import id.minion.domain.model.LockEventLog
import id.minion.domain.model.LogRequest
import id.minion.domain.model.LogScope
import id.minion.utils.PageRequest
import id.minion.utils.PagedResponse
import org.jetbrains.exposed.sql.statements.InsertStatement

/**
 * Repository for reading and logging lock-related events.
 *
 * This interface handles the persistence and retrieval of audit trails for lock actions.
 */
interface LockLogRepository {
    /**
     * Inserts a new log request into the database.
     *
     * @param logRequest The structured log data to be recorded.
     * @return An InsertStatement object representing the database insertion.
     */
    suspend fun insert(logRequest: LogRequest): InsertStatement<Number>

    /**
     * Retrieves a page of lock event logs for the given scopes, newest first.
     *
     * @param scopes The devices to include, each with the earliest instant the caller may see.
     *   An empty list yields an empty page.
     * @param pageRequest Contains pagination details (limit, offset, page).
     * @return A [PagedResponse] containing the log entries and pagination metadata.
     */
    suspend fun findByScopes(scopes: List<LogScope>, pageRequest: PageRequest): PagedResponse<LockEventLog>
}