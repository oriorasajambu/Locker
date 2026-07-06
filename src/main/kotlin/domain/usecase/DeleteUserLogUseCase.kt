package id.minion.domain.usecase

import id.minion.domain.model.UserLog
import id.minion.domain.repository.UserLogRepository
import id.minion.exception.AppException

/**
 * Use case responsible for deleting a user log entry.
 *
 * It first verifies the existence of the log before attempting deletion.
 *
 * @property repository The UserLogRepository used to interact with the data layer.
 */
class DeleteUserLogUseCase(private val repository: UserLogRepository) {
    /**
     * Executes the user log deletion process.
     *
     * Checks if the log exists by ID. If not found, throws a NotFound exception.
     * If found, it calls the repository to delete the log.
     *
     * @param id The ID of the log entry to delete.
     * @return True if the log was successfully deleted.
     * @throws AppException.NotFound if no log entry with the given ID is found.
     */
    suspend operator fun invoke(id: Int): Boolean {
        repository.findById(id) ?: throw AppException.NotFound("UserLog not found")
        return repository.delete(id)
    }
}