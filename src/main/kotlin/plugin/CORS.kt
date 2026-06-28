package id.minion.plugin

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.cors.routing.*

/**
 * Extension function on Ktor's Application to configure Cross-Origin Resource Sharing (CORS).
 *
 * This function installs the CORS plugin and configures it to allow various HTTP methods
 * and headers, which is essential for allowing frontend applications running on different
 * domains to communicate with the backend API.
 *
 * It currently allows all hosts for development purposes.
 */
fun Application.configureCORS() {
    install(CORS) {
        allowMethod(HttpMethod.Options)
        allowMethod(HttpMethod.Get)
        allowMethod(HttpMethod.Post)
        allowMethod(HttpMethod.Put)
        allowMethod(HttpMethod.Delete)
        allowMethod(HttpMethod.Patch)
        allowHeader(HttpHeaders.Authorization)
        allowHeader(HttpHeaders.ContentType)
        allowCredentials = true
        // Allow all hosts in development; restrict in production:
        anyHost()
        // Production example:
        // allowHost("api.yourdomain.com", schemes = listOf("https"))
    }
}