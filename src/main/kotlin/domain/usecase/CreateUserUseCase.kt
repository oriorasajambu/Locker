package id.minion.domain.usecase

import id.minion.constant.AppConstants
import id.minion.domain.model.User
import id.minion.domain.repository.UserRepository
import id.minion.exception.AppException

/**
 * Use case responsible for creating a new user.
 *
 * It ensures that the provided email is not already in use before persisting the user.
 *
 * @property repository The UserRepository used to interact with the data layer.
 */
class CreateUserUseCase(private val repository: UserRepository) {
    /**
     * Executes the user creation process.
     *
     * Checks for email conflicts and, if none exist, creates the user via the repository.
     *
     * @param user The User object containing the data for the new user.
     * @return The newly created User object.
     * @throws AppException.Conflict if a user with the same email already exists.
     */
    suspend operator fun invoke(user: User): User {
        repository.findByEmail(user.email)?.let {
            throw AppException.Conflict(
                AppConstants.Message.EMAIL_IN_USED.format(user.email)
            )
        }
        return repository.create(user)
    }
}