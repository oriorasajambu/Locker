package id.minion.di.module

import id.minion.data.datasource.MqttDataSource
import id.minion.data.datasource.TokenBlacklistDataSource
import id.minion.data.datasource.UserDataSource
import id.minion.data.datasource.UserLogDataSource
import org.koin.dsl.module

val databaseModule = module {
    single { TokenBlacklistDataSource() }
    single { UserDataSource() }
    single { UserLogDataSource() }
    // single { ProductDataSource() }
    // single { OrderDataSource() }
}