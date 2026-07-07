package id.minion.data.repository

import id.minion.data.datasource.LockLogDataSource
import id.minion.domain.model.LogRequest
import id.minion.domain.repository.LockLogRepository

class LockLogRepositoryImpl(
    private val dataSource: LockLogDataSource
) : LockLogRepository {
    override suspend fun insert(logRequest: LogRequest) = dataSource.insert(logRequest)
}