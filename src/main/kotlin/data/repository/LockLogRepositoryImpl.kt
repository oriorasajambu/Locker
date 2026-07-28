package id.minion.data.repository

import id.minion.data.datasource.LockLogDataSource
import id.minion.domain.model.LogRequest
import id.minion.domain.model.LogScope
import id.minion.domain.repository.LockLogRepository
import id.minion.utils.PageRequest

/**
 * Implementation of the [LockLogRepository] interface.
 *
 * This repository handles data access operations for device lock logs,
 * delegating database interactions to the [LockLogDataSource].
 */
class LockLogRepositoryImpl(
    private val dataSource: LockLogDataSource
) : LockLogRepository {
    /**
     * Inserts a new log request into the database.
     *
     * @param logRequest The [LogRequest] object containing the log details to be saved.
     * @return The result of the insertion operation.
     */
    override suspend fun insert(logRequest: LogRequest) = dataSource.insert(logRequest)

    /**
     * Retrieves a page of lock event logs for the given scopes, newest first.
     *
     * @param scopes The devices to include, each with the earliest instant the caller may see.
     * @param pageRequest Contains pagination details (limit, offset, page).
     * @return A [PagedResponse] containing the log entries and pagination metadata.
     */
    override suspend fun findByScopes(scopes: List<LogScope>, pageRequest: PageRequest) =
        dataSource.findByScopes(scopes, pageRequest)
}