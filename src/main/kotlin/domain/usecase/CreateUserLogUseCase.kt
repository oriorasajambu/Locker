package id.minion.domain.usecase

import id.minion.domain.model.UserLog
import id.minion.domain.repository.UserLogRepository
import id.minion.exception.AppException

/**
 * Use case responsible for creating a new user log entry.
 *
 * @property repository The UserLogRepository used to interact with the data layer.
 */
class CreateUserLogUseCase(private val repository: UserLogRepository) {
    /**
     * Executes the creation of a new user log entry.
     *
     * @param log The UserLog object containing the data for the new log.
     * @return The newly created UserLog object.
     * @throws AppException if the creation fails due to underlying data issues.
     */
    suspend operator fun invoke(log: UserLog): UserLog {
        return repository.create(log)
    }
}