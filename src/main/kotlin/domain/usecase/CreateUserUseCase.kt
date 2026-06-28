package id.minion.domain.usecase

import id.minion.domain.model.User
import id.minion.domain.repository.UserRepository
import id.minion.exception.AppException

class CreateUserUseCase(private val repository: UserRepository) {
    suspend operator fun invoke(user: User): User {
        repository.findByEmail(user.email)
            ?.let { throw AppException.Conflict("Email '${user.email}' already in use") }
        return repository.create(user)
    }
}