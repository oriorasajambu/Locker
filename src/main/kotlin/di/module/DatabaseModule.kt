package id.minion.di.module

import id.minion.data.datasource.*
import org.koin.dsl.module

/**
 * Koin module for providing all data source implementations.
 *
 * This module acts as the bridge between the repository layer and the underlying
 * data storage mechanisms (e.g., SQL, remote APIs, MQTT).
 */
val databaseModule = module {
    single { TokenBlacklistDataSource() }
    single { UserDataSource() }
    single { LockLogDataSource() }
    single { DevicePairingRequestDataSource() }
    single { DevicePairingDataSource() }
    single { OtpRemoteDataSource() }
}