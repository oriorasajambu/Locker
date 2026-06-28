package id.minion.di.module

import id.minion.data.datasource.UserDataSource
import org.koin.dsl.module

val databaseModule = module {
    single { UserDataSource() }
    // single { ProductDataSource() }
    // single { OrderDataSource() }
}