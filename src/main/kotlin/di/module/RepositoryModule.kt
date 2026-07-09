package id.minion.di.module

import id.minion.data.repository.*
import id.minion.domain.repository.*
import org.koin.dsl.module

/**
 * Koin module for providing all repository implementations.
 *
 * This module maps domain repository interfaces to their concrete data source implementations,
 * ensuring the domain layer only interacts with abstract contracts.
 */
val repositoryModule = module {
    single<TokenBlacklistRepository> { TokenBlacklistRepositoryImpl(dataSource = get()) }
    single<UserRepository> { UserRepositoryImpl(dataSource = get()) }
    single<LockMessagingRepository> {
        LockMessagingRepositoryImpl(
            dataSource = get(),
            rawMessages = get(),
            scope = get()
        )
    }
    single<LockOtpRepository> { LockOtpRepositoryImpl(dataSource = get()) }
    single<LockLogRepository> { LockLogRepositoryImpl(dataSource = get()) }
    single<DevicePairingRequestRepository> { DevicePairingRequestRepositoryImpl(dataSource = get()) }
    single<DevicePairingRepository> { DevicePairingRepositoryImpl(dataSource = get()) }
    single<DevicePairingMessagingRepository> {
        DevicePairingMessagingRepositoryImpl(
            dataSource = get(),
            rawMessages = get(),
            scope = get()
        )
    }
    single<OtpRepository> { OtpRepositoryImpl(dataSource = get()) }
}