package id.minion.domain.usecase

import id.minion.constant.AppConstants
import id.minion.domain.repository.UserRepository
import id.minion.exception.AppException

/**
 * Use case responsible for deleting a user account.
 *
 * It ensures the user exists before proceeding with the deletion.
 *
 * @property repository The UserRepository used to interact with the data layer.
 */
class DeleteUserUseCase(private val repository: UserRepository) {
    /**
     * Executes the user deletion process.
     *
     * First verifies the existence of the user by ID. If not found, throws a NotFound exception.
     * If found, it calls the repository to delete the user.
     *
     * @param id The ID of the user to delete.
     * @return True if the user was successfully deleted.
     * @throws AppException.NotFound if no user with the given ID is found.
     */
    suspend operator fun invoke(id: Int): Boolean {
        repository.findById(id) ?: throw AppException.NotFound(AppConstants.Message.USER_NOT_FOUND)
        return repository.delete(id)
    }
}