package id.minion.domain.usecase

import id.minion.domain.repository.UserRepository
import id.minion.exception.AppException

class DeleteUserUseCase(private val repository: UserRepository) {
    suspend operator fun invoke(id: Int): Boolean {
        repository.findById(id) ?: throw AppException.NotFound("User $id not found")
        return repository.delete(id)
    }
}