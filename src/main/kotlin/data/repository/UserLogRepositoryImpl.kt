package id.minion.data.repository

import id.minion.data.datasource.UserLogDataSource
import id.minion.domain.model.UserLog
import id.minion.domain.repository.UserLogRepository
import id.minion.utils.PageRequest
import id.minion.utils.PagedResponse

/**
 * Implementation of the UserLogRepository interface.
 *
 * This class acts as a data repository, mediating between the domain layer
 * and the data source (e.g., database or external service).
 *
 * @property dataSource The underlying data source used for user log operations.
 */
class UserLogRepositoryImpl(private val dataSource: UserLogDataSource) : UserLogRepository {
    /**
     * Retrieves all user log entries from the data source.
     *
     * @return A list of all user logs.
     */
    override suspend fun findAll(id: Int): List<UserLog> = dataSource.findAll(id)

    /**
     * Retrieves a paginated list of user log entries from the data source.
     *
     * @param pageRequest The request object containing pagination details (page, size, etc.).
     * @return A paged response of user logs.
     */
    override suspend fun findAll(id: Int, pageRequest: PageRequest): PagedResponse<UserLog> = dataSource.findAll(id, pageRequest)

    /**
     * Finds a specific log entry by its ID.
     *
     * @param id The ID of the log entry to find.
     * @return The found UserLog object, or null if not found.
     */
    override suspend fun findById(id: Int): UserLog? = dataSource.findById(id)

    /**
     * Finds all log entries associated with a specific user ID.
     *
     * @param userId The ID of the user whose logs to find.
     * @return A list of UserLog objects.
     */
    override suspend fun findByUserId(userId: Int): List<UserLog> = dataSource.findByUserId(userId)

    /**
     * Creates a new user log entry in the data source.
     *
     * @param log The UserLog object to be created.
     * @return The created UserLog object.
     */
    override suspend fun create(log: UserLog): UserLog = dataSource.create(log)

    /**
     * Deletes a log entry by its ID.
     *
     * @param id The ID of the log entry to delete.
     * @return A boolean indicating if the deletion was successful.
     */
    override suspend fun delete(id: Int): Boolean = dataSource.delete(id)
}