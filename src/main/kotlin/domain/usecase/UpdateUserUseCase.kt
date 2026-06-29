package id.minion.domain.usecase

import id.minion.constant.AppConstants
import id.minion.domain.model.User
import id.minion.domain.repository.UserRepository
import id.minion.exception.AppException

/**
 * Use case responsible for updating an existing user.
 *
 * @property repository The UserRepository used to interact with the data layer.
 */
class UpdateUserUseCase(private val repository: UserRepository) {
    /**
     * Updates the details of an existing user.
     *
     * @param id The ID of the user to update.
     * @param user The User object containing the updated data.
     * @return The updated User object.
     * @throws AppException.NotFound if no user with the given ID is found.
     */
    suspend operator fun invoke(id: Int, user: User): User =
        repository.update(id, user) ?: throw AppException.NotFound(AppConstants.Message.USER_NOT_FOUND)
}