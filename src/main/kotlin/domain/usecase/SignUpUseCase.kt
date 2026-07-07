package id.minion.domain.usecase

import id.minion.domain.model.User
import id.minion.domain.repository.UserRepository
import id.minion.exception.AppException
import id.minion.security.PasswordHasher
import id.minion.utils.generateUUIDReferral

class SignUpUseCase(
    private val repository: UserRepository,
    private val passwordHasher: PasswordHasher
) {
    suspend operator fun invoke(
        name: String,
        email: String,
        referralCode: String? = null,
        rawPassword: String
    ): User {
        val normalizedEmail = email.trim().lowercase()
        repository.findByEmail(normalizedEmail)?.let {
            throw AppException.Conflict("Email '$normalizedEmail' is already registered")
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