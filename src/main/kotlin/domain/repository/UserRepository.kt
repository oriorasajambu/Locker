package id.minion.domain.repository

import id.minion.domain.model.User
import id.minion.utils.PageRequest
import id.minion.utils.PagedResponse

interface UserRepository {
    suspend fun findAll(id: Int): List<User>
    suspend fun findAll(id: Int, pageRequest: PageRequest): PagedResponse<User>
    suspend fun findById(id: Int): User?
    suspend fun findByEmail(email: String): User?
    suspend fun create(user: User): User
    suspend fun update(id: Int, user: User): User?
    suspend fun delete(id: Int): Boolean
}