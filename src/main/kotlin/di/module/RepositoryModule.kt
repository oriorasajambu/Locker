package id.minion.di.module

import id.minion.data.repository.TokenBlacklistRepositoryImpl
import id.minion.data.repository.UserLogRepositoryImpl
import id.minion.data.repository.UserRepositoryImpl
import id.minion.domain.repository.TokenBlacklistRepository
import id.minion.domain.repository.UserLogRepository
import id.minion.domain.repository.UserRepository
import org.koin.dsl.module

val repositoryModule = module {
    single<TokenBlacklistRepository> { TokenBlacklistRepositoryImpl(dataSource = get()) }
    single<UserRepository> { UserRepositoryImpl(dataSource = get()) }
    single<UserLogRepository> { UserLogRepositoryImpl(dataSource = get()) }
    // single<ProductRepository> { ProductRepositoryImpl(get()) }
}