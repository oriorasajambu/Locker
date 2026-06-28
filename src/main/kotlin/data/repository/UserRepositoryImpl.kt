package id.minion.data.repository

import id.minion.data.datasource.UserDataSource
import id.minion.domain.model.User
import id.minion.domain.repository.UserRepository
import id.minion.utils.PageRequest

class UserRepositoryImpl(private val dataSource: UserDataSource) : UserRepository {
    override suspend fun findAll() = dataSource.findAll()
    override suspend fun findAll(pageRequest: PageRequest) = dataSource.findAll(pageRequest)
    override suspend fun findById(id: Int) = dataSource.findById(id)
    override suspend fun findByEmail(email: String) = dataSource.findByEmail(email)
    override suspend fun create(user: User) = dataSource.create(user)
    override suspend fun update(id: Int, user: User) = dataSource.update(id, user)
    override suspend fun delete(id: Int) = dataSource.delete(id)
}