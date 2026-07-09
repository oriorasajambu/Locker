package id.minion.data.repository

import id.minion.data.datasource.LockLogDataSource
import id.minion.domain.model.LogRequest
import id.minion.domain.repository.LockLogRepository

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
}