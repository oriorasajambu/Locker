package id.minion.exception

/**
 * Exception thrown when one or more request fields fail business or schema validation.
 *
 * This exception is typically used in the service layer and is intended to be
 * caught by the global exception handler (e.g., in {@link id.minion.plugin.StatusPage})
 * and mapped to a 422 Unprocessable Entity HTTP status code.
 *
 * @property errors One [FieldError] per failed field, carrying a localization key + args. The
 *   exception's own message joins field+key for logging; user-facing text is resolved at the boundary.
 */
class ValidationException(
    val errors: List<FieldError>
) : IllegalArgumentException(errors.joinToString(", ") { "${it.field}: ${it.msg.key}" })