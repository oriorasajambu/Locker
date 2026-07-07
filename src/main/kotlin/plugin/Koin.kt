package id.minion.plugin

import id.minion.di.module.databaseModule
import id.minion.di.module.mqttModule
import id.minion.di.module.repositoryModule
import id.minion.di.module.securityModule
import id.minion.di.module.useCaseModule
import io.ktor.server.application.Application
import io.ktor.server.application.install
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger

/**
 * Extension function on Ktor's Application to configure Koin dependency injection.
 *
 * This function installs the Koin plugin and registers all necessary modules
 * (database, repository, use case) to manage dependencies throughout the application.
 */
fun Application.configureKoin() {
    install(Koin) {
        slf4jLogger()
        modules(
            databaseModule,
            repositoryModule,
            mqttModule,
            useCaseModule,
            securityModule(environment.config),
        )
    }
}