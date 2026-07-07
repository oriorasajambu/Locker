package id.minion.di.module

import id.minion.data.datasource.DevicePairingDataSource
import id.minion.data.datasource.DevicePairingRequestDataSource
import id.minion.data.datasource.LockLogDataSource
import id.minion.data.datasource.MqttDataSource
import id.minion.data.datasource.OtpRemoteDataSource
import id.minion.data.datasource.TokenBlacklistDataSource
import id.minion.data.datasource.UserDataSource
import id.minion.data.table.DevicePairingRequestTable
import org.koin.dsl.module

val databaseModule = module {
    single { TokenBlacklistDataSource() }
    single { UserDataSource() }
    single { LockLogDataSource() }
    single { DevicePairingRequestDataSource() }
    single { DevicePairingDataSource() }
    single { OtpRemoteDataSource() }
}