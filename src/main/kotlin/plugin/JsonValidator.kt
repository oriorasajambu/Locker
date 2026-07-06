package id.minion.plugin

import id.minion.utils.ApiResponse
import id.minion.utils.respondCatching
import io.ktor.http.ContentType
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.createRouteScopedPlugin
import io.ktor.server.request.contentType
import io.ktor.server.request.httpMethod
import io.ktor.server.response.respond

private const val ERROR_PAYLOAD = "error_payload"

/**
 * Configuration class for [JsonHeaderValidator].
 *
 * Defines which HTTP methods require the `Content-Type: application/json` header.
 * By default, it includes POST, PUT, and PATCH as these are typically used for requests with a body.
 */
class JsonHeaderValidatorConfig {
    /**
     * The set of HTTP methods that must include an `application/json` Content-Type header.
     */
    var methods: Set<HttpMethod> = setOf(
        HttpMethod.Post,
        HttpMethod.Put,
        HttpMethod.Patch
    )
}

/**
 * Route-scoped plugin that enforces the presence of a valid `Content-Type: application/json`
 * header for specific HTTP request methods.
 *
 * If the Content-Type does not match `application/json`, this plugin intercepts the call
 * and responds with an `UnsupportedMediaType` (415) status code, preventing the route handler from executing.
 *
 * Installation:
 * ```kotlin
 * install(JsonHeaderValidator) // Uses default methods (POST, PUT, PATCH)
 * install(JsonHeaderValidator) { // Custom configuration
 *     methods = setOf(HttpMethod.Post, HttpMethod.Put)
 * }
 * ```
 */
val JsonHeaderValidator = createRouteScopedPlugin(
    name = "JsonHeaderValidator",
    createConfiguration = ::JsonHeaderValidatorConfig
) {
    val targetMethods = pluginConfig.methods

    onCall { call ->
        if (call.request.httpMethod !in targetMethods) return@onCall

        if (!call.request.contentType().match(ContentType.Application.Json)) {
            call.respond(
                HttpStatusCode.UnsupportedMediaType,
                ApiResponse.error("use application/json header")
            )
        }
    }
}