package id.minion.domain.usecase

import id.minion.domain.model.User
import id.minion.domain.repository.UserRepository
import id.minion.utils.PageRequest
import id.minion.utils.PagedResponse

class GetAllUsersUseCase(private val repository: UserRepository) {
    suspend operator fun invoke(): List<User> = repository.findAll()
    suspend operator fun invoke(page: Int, limit: Int): PagedResponse<User> = repository.findAll(PageRequest(page, limit))
}