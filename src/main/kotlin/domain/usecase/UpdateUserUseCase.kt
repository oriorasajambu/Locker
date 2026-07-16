package id.minion.domain.usecase

import id.minion.constant.AppConstants
import id.minion.domain.model.User
import id.minion.domain.repository.UserRepository
import id.minion.exception.AppException
import id.minion.security.PasswordHasher

/**
 * Use case responsible for updating an existing user's profile and credentials.
 *
 * It handles updating user details and securely hashing the new password.
 *
 * @property repository The UserRepository used to interact with the data layer.
 * @property passwordHasher The utility used to hash the new password.
 */
class UpdateUserUseCase(
    private val repository: UserRepository,
    private val passwordHasher: PasswordHasher
) {
    /**
     * Updates the details of a child user belonging to the requesting parent.
     *
     * It updates the child's name, email, and securely hashes the new password. The
     * operation is scoped so a parent (admin) can only update their own children.
     *
     * @param childId The ID of the child user to update.
     * @param parentId The ID of the requesting parent (admin).
     * @param name The new name for the user.
     * @param email The new email address for the user.
     * @param rawPassword The new plain-text password.
     * @param referralCode An optional new referral code.
     * @return The updated User object.
     * @throws AppException.NotFound if no matching child is found for the parent.
     */
    suspend operator fun invoke(
        childId: Int,
        parentId: Int,
        name: String,
        email: String,
        rawPassword: String,
        referralCode: String? = null
    ): User {
        return repository.update(
            childId, parentId, User(
                name = name.trim(),
                email = email.trim().lowercase(),
                referralCode = referralCode,
                passwordHash = passwordHasher.hash(rawPassword)
            )
        ) ?: throw AppException.NotFound(AppConstants.Message.USER_NOT_FOUND)
    }
}