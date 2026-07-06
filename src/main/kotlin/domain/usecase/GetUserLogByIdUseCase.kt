package id.minion.domain.usecase

import id.minion.domain.model.UserLog
import id.minion.domain.repository.UserLogRepository
import id.minion.exception.AppException

/**
 * Use case responsible for retrieving a user log entry by its ID.
 *
 * @property repository The UserLogRepository used to interact with the data layer.
 */
class GetUserLogByIdUseCase(private val repository: UserLogRepository) {
    /**
     * Retrieves a user log entry based on its unique ID.
     *
     * @param id The ID of the log entry to retrieve.
     * @return The found UserLog object.
     * @throws AppException.NotFound if no log entry with the given ID is found.
     */
    suspend operator fun invoke(id: Int): UserLog =
        repository.findById(id) ?: throw AppException.NotFound("UserLog not found")
}