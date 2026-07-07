package id.minion.domain.usecase

import id.minion.domain.model.UserLog
import id.minion.domain.repository.UserLogRepository
import id.minion.utils.PageRequest
import id.minion.utils.PagedResponse

/**
 * Use case responsible for retrieving a list of user log entries.
 *
 * Provides methods for fetching all logs or fetching logs with pagination.
 *
 * @property repository The UserLogRepository used to interact with the data layer.
 */
class GetAllUserLogUseCase(private val repository: UserLogRepository) {
    /**
     * Retrieves all user log entries without pagination.
     *
     * @return A list of all user logs.
     */
    suspend operator fun invoke(id: Int): List<UserLog> = repository.findAll(id)

    /**
     * Retrieves a paginated list of user log entries.
     *
     * @param pageRequest The request object containing pagination details.
     * @return A PagedResponse containing the list of user logs and pagination metadata.
     */
    suspend operator fun invoke(id: Int, pageRequest: PageRequest): PagedResponse<UserLog> =
        repository.findAll(id, pageRequest)
}