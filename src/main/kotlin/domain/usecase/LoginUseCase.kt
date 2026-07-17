package id.minion.domain.usecase
import id.minion.i18n.Msg

import id.minion.domain.model.User
import id.minion.domain.repository.UserRepository
import id.minion.exception.AppException
import id.minion.security.PasswordHasher

/**
 * Use case responsible for handling user login authentication.
 *
 * It verifies the provided email and raw password against the stored user data
 * and password hash.
 *
 * @property repository The UserRepository used to interact with the data layer.
 * @property passwordHasher The utility used to verify the raw password.
 */
class LoginUseCase(
    private val repository: UserRepository,
    private val passwordHasher: PasswordHasher
) {
    /**
     * Executes the login process.
     *
     * It attempts to find the user by email and then verifies the password.
     * It handles potential security issues like user enumeration by throwing
     * a generic Unauthorized exception for both incorrect email and incorrect password.
     *
     * @param email The user's email address.
     * @param rawPassword The plain-text password provided by the user.
     * @return The authenticated User object.
     * @throws AppException.Unauthorized if the email is invalid or the password is incorrect.
     * @throws AppException.Forbidden if the user account is deactivated.
     */
    suspend operator fun invoke(email: String, rawPassword: String): User {
        // Same error for "no such user" and "wrong password" — avoids leaking
        // which emails are registered (user enumeration).
        val user = repository.findByEmail(email.trim().lowercase())
            ?: throw AppException.Unauthorized(Msg.InvalidCredentials)

        if (!user.isActive) {
            throw AppException.Forbidden(Msg.AccountDeactivated)
        }

        if (!passwordHasher.verify(rawPassword, user.passwordHash)) {
            throw AppException.Unauthorized(Msg.InvalidCredentials)
        }

        return user
    }
}