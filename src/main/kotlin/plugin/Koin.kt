package id.minion.plugin

import id.minion.di.module.databaseModule
import id.minion.di.module.repositoryModule
import id.minion.di.module.useCaseModule
import io.ktor.server.application.Application
import io.ktor.server.application.install
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger

fun Application.configureKoin() {
    install(Koin) {
        slf4jLogger()
        modules(
            databaseModule,
            repositoryModule,
            useCaseModule
        )
    }
}