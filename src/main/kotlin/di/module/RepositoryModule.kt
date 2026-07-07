package id.minion.di.module

import id.minion.data.repository.*
import id.minion.domain.repository.*
import org.koin.dsl.module

val repositoryModule = module {
    single<TokenBlacklistRepository> { TokenBlacklistRepositoryImpl(dataSource = get()) }
    single<UserRepository> { UserRepositoryImpl(dataSource = get()) }
    single<UserLogRepository> { UserLogRepositoryImpl(dataSource = get()) }
}