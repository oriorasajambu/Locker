package id.minion

import id.minion.domain.usecase.StartLockMessagingUseCase
import id.minion.plugin.configureCORS
import id.minion.plugin.configureCallLogging
import id.minion.plugin.configureDatabase
import id.minion.plugin.configureKoin
import id.minion.plugin.configureMqtt
import id.minion.plugin.configureRouting
import id.minion.plugin.configureSecurity
import id.minion.plugin.configureSerialization
import id.minion.plugin.configureStatusPages
import io.ktor.server.application.Application
import io.ktor.server.application.ApplicationStarted
import io.ktor.server.netty.EngineMain
import kotlinx.coroutines.launch
import org.koin.ktor.ext.inject

/**
 * Main entry point for the application.
 *
 * This function starts the Ktor Netty server.
 */
fun main(args: Array<String>): Unit = EngineMain.main(args)

/**
 * Configures and initializes all application plugins and services.
 *
 * The order of configuration is critical:
 * 1. {@link configureKoin}: Dependency Injection must be set up first.
 * 2. {@link configureDatabase}: Database setup relies on services provided by Koin.
 * 3. {@link configureSerialization}: Enables JSON handling.
 * 4. {@link configureStatusPages}: Sets up global exception handling.
 * 5. {@link configureCORS}: Configures Cross-Origin Resource Sharing.
 * 6. {@link configureCallLogging}: Enables request logging.
 * 7. {@link configureRouting}: Defines all API endpoints, which depend on all previous configurations.
 */
fun Application.module() {
    configureKoin()           // Must be first — other plugins may depend on DI
    configureDatabase()       // Schema creation needs repos from Koin
    configureSerialization()
    configureSecurity()
    configureMqtt()
    configureStatusPages()
    configureCORS()
    configureCallLogging()
    configureRouting()        // Must be last — routes depend on everything else
}