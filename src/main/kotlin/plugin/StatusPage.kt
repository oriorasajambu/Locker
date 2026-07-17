package id.minion.plugin

import id.minion.constant.AppConstants
import id.minion.exception.AppException
import id.minion.i18n.Msg
import id.minion.utils.ApiResponse
import id.minion.utils.t
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.plugins.statuspages.*
import io.ktor.server.response.*

/**
 * Extension function on Ktor's Application to configure global status page handling.
 *
 * This function installs the StatusPages plugin to centrally handle exceptions
 * and HTTP status codes. It provides specific handlers for application-defined
 * exceptions (like {@link AppException}) and general fallbacks for unhandled
 * exceptions and missing routes (404).
 */
fun Application.configureStatusPages() {
    install(StatusPages) {
        // Typed AppException handler — maps each subtype to an HTTP status
        exception<AppException> { call, cause ->
            val status = when (cause) {
                is AppException.NotFound -> HttpStatusCode.NotFound
                is AppException.BadRequest -> HttpStatusCode.BadRequest
                is AppException.Conflict -> HttpStatusCode.Conflict
                is AppException.Unauthorized -> HttpStatusCode.Unauthorized
                is AppException.Forbidden -> HttpStatusCode.Forbidden
                is AppException.UnprocessableEntity -> HttpStatusCode.UnprocessableEntity
                is AppException.Internal -> HttpStatusCode.InternalServerError
            }
            call.respond(status, ApiResponse.error(call.t(cause.msg)))
        }

        // Fallback — catches anything not already handled
        exception<Throwable> { call, cause ->
            call.application.log.error(AppConstants.Log.UNHANDLED_EXCEPTION.format(cause::class.simpleName), cause)
            call.respond(
                HttpStatusCode.InternalServerError,
                ApiResponse.error(call.t(Msg.Internal))
            )
        }

        // Handle 404 for routes that don't exist (no matching handler)
        status(HttpStatusCode.NotFound) { call, _ ->
            call.respond(HttpStatusCode.NotFound, ApiResponse.error(call.t(Msg.EndpointNotFound)))
        }

        status(HttpStatusCode.MethodNotAllowed) { call, _ ->
            call.respond(HttpStatusCode.MethodNotAllowed, ApiResponse.error(call.t(Msg.MethodNotAllowed)))
        }
    }
}