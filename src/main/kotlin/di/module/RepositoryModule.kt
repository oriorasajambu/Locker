package id.minion.di.module

import id.minion.data.repository.UserLogRepositoryImpl
import id.minion.data.repository.UserRepositoryImpl
import id.minion.domain.repository.UserLogRepository
import id.minion.domain.repository.UserRepository
import org.koin.dsl.module

val repositoryModule = module {
    single<UserRepository> { UserRepositoryImpl(dataSource = get()) }
    single<UserLogRepository> { UserLogRepositoryImpl(dataSource = get()) }
    // single<ProductRepository> { ProductRepositoryImpl(get()) }
}