package id.minion

import id.minion.plugin.configureCORS
import id.minion.plugin.configureCallLogging
import id.minion.plugin.configureDatabase
import id.minion.plugin.configureKoin
import id.minion.plugin.configureRouting
import id.minion.plugin.configureSerialization
import id.minion.plugin.configureStatusPages
import io.ktor.server.application.Application
import io.ktor.server.netty.EngineMain

fun main(args: Array<String>): Unit = EngineMain.main(args)

fun Application.module() {
    configureKoin()           // Must be first — other plugins may depend on DI
    configureDatabase()       // Schema creation needs repos from Koin
    configureSerialization()
    configureStatusPages()
    configureCORS()
    configureCallLogging()
    configureRouting()        // Must be last — routes depend on everything else
}