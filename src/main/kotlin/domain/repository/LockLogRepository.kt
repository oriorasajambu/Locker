package id.minion.domain.repository

import id.minion.domain.model.LogRequest
import org.jetbrains.exposed.sql.statements.InsertStatement

/**
 * Repository for logging lock-related events.
 *
 * This interface handles the persistence of audit trails for lock actions.
 */
interface LockLogRepository {
    /**
     * Inserts a new log request into the database.
     *
     * @param logRequest The structured log data to be recorded.
     * @return An InsertStatement object representing the database insertion.
     */
    suspend fun insert(logRequest: LogRequest): InsertStatement<Number>
}