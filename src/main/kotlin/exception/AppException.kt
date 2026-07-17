package id.minion.exception

import id.minion.i18n.Msg

/**
 * Base sealed class for all application-specific exceptions.
 *
 * These exceptions are used to represent specific HTTP error statuses
 * (e.g., 404 Not Found, 400 Bad Request) in a structured way, allowing
 * the application to map them cleanly to appropriate HTTP responses.
 *
 * @property msg The localizable message resolved at the response boundary (see [id.minion.i18n.Localizer]).
 */
sealed class AppException(
    val msg: Msg
) : RuntimeException(msg.key) {
    /**
     * Represents a 404 Not Found error.
     * Thrown when a requested resource does not exist.
     */
    class NotFound(msg: Msg) : AppException(msg)

    /**
     * Represents a 400 Bad Request error.
     * Thrown when the client sends invalid or malformed input.
     */
    class BadRequest(msg: Msg) : AppException(msg)

    /**
     * Represents a 409 Conflict error.
     * Thrown when the request conflicts with the current state of the server
     * (e.g., trying to register a user with an existing email).
     */
    class Conflict(msg: Msg) : AppException(msg)

    /**
     * Represents a 401 Unauthorized error.
     * Thrown when authentication credentials are missing or invalid.
     */
    class Unauthorized(msg: Msg = Msg.Unauthorized) : AppException(msg)

    /**
     * Represents a 403 Forbidden error.
     * Thrown when the user is authenticated but does not have permission to perform the action.
     */
    class Forbidden(msg: Msg = Msg.Forbidden) : AppException(msg)

    /**
     * Represents a 422 Unprocessable Entity error.
     * Thrown when the request is syntactically correct but semantically invalid
     * (e.g., a required field is missing a value).
     */
    class UnprocessableEntity(msg: Msg) : AppException(msg)

    /**
     * Represents a 500 Internal Server Error.
     * Used for unexpected server-side failures.
     */
    class Internal(msg: Msg = Msg.Internal) : AppException(msg)
}