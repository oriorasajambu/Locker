package id.minion.plugin

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.config.*
import io.ktor.server.plugins.cors.routing.*

/**
 * Extension function on Ktor's Application to configure Cross-Origin Resource Sharing (CORS).
 *
 * Allowed origins are read from the `cors.allowedHosts` config key (comma-separated, overridable
 * via the `CORS_ALLOWED_HOSTS` environment variable). When at least one host is configured, only
 * those hosts are permitted. When none are configured, it falls back to `anyHost()` for local
 * development and logs a warning — production deployments must set `CORS_ALLOWED_HOSTS`.
 */
fun Application.configureCORS() {
    val allowedHosts = environment.config.tryGetString("cors.allowedHosts")
        ?.split(",")
        ?.map { it.trim() }
        ?.filter { it.isNotEmpty() }
        .orEmpty()

    if (allowedHosts.isEmpty()) {
        log.warn(
            "CORS: no 'cors.allowedHosts' configured — allowing any host. " +
                "Set CORS_ALLOWED_HOSTS to a comma-separated list of origins in production."
        )
    }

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

        if (allowedHosts.isEmpty()) {
            anyHost()
        } else {
            allowedHosts.forEach { host -> allowHost(host, schemes = listOf("http", "https")) }
        }
    }
}