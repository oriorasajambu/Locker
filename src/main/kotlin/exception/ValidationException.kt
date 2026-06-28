package id.minion.exception

/**
 * Exception thrown when one or more request fields fail business or schema validation.
 *
 * This exception is typically used in the service layer and is intended to be
 * caught by the global exception handler (e.g., in {@link id.minion.plugin.StatusPage})
 * and mapped to a 422 Unprocessable Entity HTTP status code.
 *
 * @property errors A list of human-readable error messages, one for each failed field.
 */
class ValidationException(
    val errors: List<String>
) : IllegalArgumentException(errors.joinToString(", "))