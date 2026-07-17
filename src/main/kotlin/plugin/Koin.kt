package id.minion.plugin

import id.minion.di.module.*
import io.ktor.server.application.*
import io.ktor.server.config.*
import org.koin.dsl.module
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
            module { single<ApplicationConfig> { environment.config } },
            databaseModule,
            mqttModule,
            repositoryModule,
            useCaseModule,
            securityModule(environment.config),
            localizationModule,
        )
    }
}