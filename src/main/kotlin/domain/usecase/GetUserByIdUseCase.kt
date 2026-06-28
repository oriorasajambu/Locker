package id.minion.domain.usecase

import id.minion.domain.model.User
import id.minion.domain.repository.UserRepository
import id.minion.exception.AppException

class GetUserByIdUseCase(private val repository: UserRepository) {
    suspend operator fun invoke(id: Int): User =
        repository.findById(id) ?: throw AppException.NotFound("User $id not found")
}