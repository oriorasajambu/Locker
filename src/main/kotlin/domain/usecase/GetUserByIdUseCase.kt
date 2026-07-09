package id.minion.domain.usecase

import id.minion.constant.AppConstants
import id.minion.domain.model.User
import id.minion.domain.repository.UserRepository
import id.minion.exception.AppException

/**
 * Use case responsible for retrieving a single user by their ID.
 *
 * @property repository The UserRepository used to interact with the data layer.
 */
class GetUserByIdUseCase(private val repository: UserRepository) {
    /**
     * Retrieves a user based on their unique ID.
     *
     * @param id The ID of the user to retrieve.
     * @return The found User object.
     * @throws AppException.NotFound if no user with the given ID is found.
     */
    suspend operator fun invoke(id: Int): User =
        repository.findById(id) ?: throw AppException.NotFound(AppConstants.Message.USER_NOT_FOUND)
}