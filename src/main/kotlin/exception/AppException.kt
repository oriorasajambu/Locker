package id.minion.exception

sealed class AppException(message: String) : RuntimeException(message) {
    /** 404 — Resource does not exist */
    class NotFound(message: String) : AppException(message)
    /** 400 — Client sent invalid input */
    class BadRequest(message: String) : AppException(message)
    /** 409 — State conflict (e.g., duplicate email) */
    class Conflict(message: String) : AppException(message)
    /** 401 — Missing or invalid credentials */
    class Unauthorized(message: String = "Unauthorized") : AppException(message)
    /** 403 — Authenticated but not allowed */
    class Forbidden(message: String = "Forbidden") : AppException(message)
    /** 422 — Request understood but semantically invalid */
    class UnprocessableEntity(message: String) : AppException(message)
    /** 500 — Unexpected server-side failure */
    class Internal(message: String = "Internal server error") : AppException(message)
}