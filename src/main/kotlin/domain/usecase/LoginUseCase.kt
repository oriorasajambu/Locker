package id.minion.domain.usecase

import id.minion.domain.model.User
import id.minion.domain.repository.UserRepository
import id.minion.exception.AppException
import id.minion.security.PasswordHasher

class LoginUseCase(
    private val repository: UserRepository,
    private val passwordHasher: PasswordHasher
) {
    suspend operator fun invoke(email: String, rawPassword: String): User {
        // Same error for "no such user" and "wrong password" — avoids leaking
        // which emails are registered (user enumeration).
        val user = repository.findByEmail(email.trim().lowercase())
            ?: throw AppException.Unauthorized("Invalid email or password")

        if (!user.isActive) {
            throw AppException.Forbidden("Account is deactivated")
        }

        if (!passwordHasher.verify(rawPassword, user.passwordHash)) {
            throw AppException.Unauthorized("Invalid email or password")
        }

        return user
    }
}