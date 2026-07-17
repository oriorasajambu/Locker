package id.minion.domain.usecase
import id.minion.i18n.Msg

import id.minion.domain.model.User
import id.minion.domain.repository.UserRepository
import id.minion.exception.AppException
import id.minion.security.PasswordHasher
import id.minion.utils.generateUUIDReferral

/**
 * Use case responsible for registering a new user.
 *
 * It handles user creation, email uniqueness checks, and password hashing.
 *
 * @property repository The UserRepository used to interact with the data layer.
 * @property passwordHasher The utility used to hash the raw password.
 */
class SignUpUseCase(
    private val repository: UserRepository,
    private val passwordHasher: PasswordHasher
) {
    /**
     * Registers a new user in the system.
     *
     * Checks if the email is already registered. If not, it hashes the password
     * and creates the user, generating a referral code if none is provided.
     *
     * @param name The full name of the new user.
     * @param email The unique email address for the new user.
     * @param referralCode An optional referral code to assign to the user.
     * @param rawPassword The plain-text password for the new user.
     * @return The newly created User object.
     * @throws AppException.Conflict if the email is already registered.
     */
    suspend operator fun invoke(
        name: String,
        email: String,
        referralCode: String? = null,
        rawPassword: String
    ): User {
        val normalizedEmail = email.trim().lowercase()
        repository.findByEmail(normalizedEmail)?.let {
            throw AppException.Conflict(Msg.EmailAlreadyRegistered(normalizedEmail))
        }
        return repository.create(
            User(
                name = name.trim(),
                email = normalizedEmail,
                referralCode = referralCode ?: generateUUIDReferral(),
                passwordHash = passwordHasher.hash(rawPassword)
            )
        )
    }
}