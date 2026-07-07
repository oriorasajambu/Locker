package id.minion.domain.repository

import id.minion.domain.model.UserLog // Assuming a UserLog model exists or will be created
import id.minion.utils.PageRequest
import id.minion.utils.PagedResponse

interface UserLogRepository {
    /**
     * Retrieves all user log entries.
     */
    suspend fun findAll(id: Int): List<UserLog>

    /**
     * Retrieves user log entries based on pagination criteria.
     */
    suspend fun findAll(id: Int, pageRequest: PageRequest): PagedResponse<UserLog>

    /**
     * Finds a specific log entry by its ID.
     */
    suspend fun findById(id: Int): UserLog?

    /**
     * Finds all log entries associated with a specific user ID.
     */
    suspend fun findByUserId(userId: Int): List<UserLog>

    /**
     * Creates a new user log entry.
     */
    suspend fun create(log: UserLog): UserLog

    /**
     * Deletes a log entry by its ID.
     */
    suspend fun delete(id: Int): Boolean
}