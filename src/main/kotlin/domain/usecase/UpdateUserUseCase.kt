package id.minion.domain.usecase

import id.minion.domain.model.User
import id.minion.domain.repository.UserRepository
import id.minion.exception.AppException

class UpdateUserUseCase(private val repository: UserRepository) {
    suspend operator fun invoke(id: Int, user: User): User =
        repository.update(id, user) ?: throw AppException.NotFound("User $id not found")
}