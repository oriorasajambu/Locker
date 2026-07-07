package id.minion.domain.repository

import id.minion.domain.model.LogRequest
import org.jetbrains.exposed.sql.statements.InsertStatement

interface LockLogRepository {
    suspend fun insert(logRequest: LogRequest): InsertStatement<Number>
}