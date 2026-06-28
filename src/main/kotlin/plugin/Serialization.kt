package id.minion.plugin

import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.Application
import io.ktor.server.application.install
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import kotlinx.serialization.json.Json

/**
 * Extension function on Ktor's Application to configure JSON serialization.
 *
 * This function installs the ContentNegotiation plugin and configures it to use
 * Kotlinx Serialization with specific settings (pretty printing, lenient parsing,
 * ignoring unknown keys) to handle data exchange between the client and server.
 */
fun Application.configureSerialization() {
    install(ContentNegotiation) {
        json(Json {
            prettyPrint    = true
            isLenient      = true
            ignoreUnknownKeys = true
            encodeDefaults = true
        })
    }
}