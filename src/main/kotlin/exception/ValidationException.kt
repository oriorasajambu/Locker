package id.minion.exception

/**
 * Thrown when one or more request fields fail business/schema validation.
 * Caught by [id.minion.utils.errorMapper] and mapped to 422 Unprocessable Entity.
 *
 * @property errors List of human-readable field-level error messages.
 */
class ValidationException(
    val errors: List<String>
) : IllegalArgumentException(errors.joinToString(", "))