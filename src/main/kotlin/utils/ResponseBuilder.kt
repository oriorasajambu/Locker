package id.minion.utils

import id.minion.exception.AppException
import id.minion.exception.ValidationException
import id.minion.i18n.Msg
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.response.*
import kotlin.coroutines.cancellation.CancellationException

/**
 * Maps a caught [Throwable] to an HTTP status and responds.
 * Centralises all error-to-HTTP translation so [respondCatching] stays slim.
 *
 * - [ValidationException]        → 422 Unprocessable Entity
 * - [AppException] subtypes      → their designated HTTP status (see [AppException.toHttpStatus])
 * - Anything else                → 500 Internal Server Error (detail hidden from client)
 */
suspend fun ApplicationCall.errorMapper(cause: Throwable) {
    when (cause) {
        is ValidationException -> {
            val message = cause.errors.joinToString(", ") { "${it.field}: ${t(it.msg)}" }
            respond(HttpStatusCode.UnprocessableEntity, ApiResponse.error(message))
        }

        is AppException ->
            respond(cause.toHttpStatus(), ApiResponse.error(t(cause.msg)))

        else ->
            respond(HttpStatusCode.InternalServerError, ApiResponse.error(t(Msg.Internal)))
    }
}

/** Maps each [AppException] subtype to its HTTP status code. */
fun AppException.toHttpStatus(): HttpStatusCode = when (this) {
    is AppException.NotFound -> HttpStatusCode.NotFound
    is AppException.BadRequest -> HttpStatusCode.BadRequest
    is AppException.Conflict -> HttpStatusCode.Conflict
    is AppException.Unauthorized -> HttpStatusCode.Unauthorized
    is AppException.Forbidden -> HttpStatusCode.Forbidden
    is AppException.UnprocessableEntity -> HttpStatusCode.UnprocessableEntity
    is AppException.Internal -> HttpStatusCode.InternalServerError
}

/**
 * Wraps a route handler in [runCatching], responds on success, and on failure:
 * logs at the correct severity then delegates to [errorMapper].
 *
 * Log severity:
 * - [ValidationException] and non-Internal [AppException] → **WARN** (expected client errors)
 * - [AppException.Internal] and unexpected [Throwable]    → **ERROR** with full stack trace
 *
 * [CancellationException] is always re-thrown so coroutine cancellation is never swallowed.
 *
 * @param payloadName Label shown in log messages to identify the operation (e.g. "CreateUser").
 * @param successStatus HTTP status to send on success (default: 200 OK).
 * @param block The suspend handler that produces the response body (returned value is serialized).
 */
suspend inline fun <reified T : Any?> ApplicationCall.respondCatching(
    payloadName: String = "request",
    successStatus: HttpStatusCode = HttpStatusCode.OK,
    crossinline block: suspend () -> T
) {
    runCatching { block() }
        .onSuccess { data ->
            respond(successStatus, ApiResponse.success(data, t(Msg.Success)))
        }
        .onFailure { cause ->
            if (cause is CancellationException) throw cause
            val label = "[$payloadName] ${cause::class.simpleName}: ${cause.message}"
            when (cause) {
                is ValidationException -> application.log.warn(label)
                is AppException if cause !is AppException.Internal -> application.log.warn(label)
                else -> application.log.error(label, cause)
            }
            errorMapper(cause)
        }
}