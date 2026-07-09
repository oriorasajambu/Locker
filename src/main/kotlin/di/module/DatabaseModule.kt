package id.minion.di.module

import id.minion.data.datasource.*
import org.koin.dsl.module

val databaseModule = module {
    single { TokenBlacklistDataSource() }
    single { UserDataSource() }
    single { LockLogDataSource() }
    single { DevicePairingRequestDataSource() }
    single { DevicePairingDataSource() }
    single { OtpRemoteDataSource() }
}