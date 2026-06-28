package id.minion.utils.validation

import id.minion.exception.ValidationException

class Validator {
    private val errors = mutableListOf<String>()

    /**
     * Registers a single field rule.
     * Records `"field: message"` when [condition] is false.
     *
     * @param field The field name used in the error message.
     * @param condition Must be true for the field to pass.
     * @param message Error text produced when the condition fails.
     */
    fun rule(field: String, condition: Boolean, message: () -> String) {
        if (!condition) errors.add("$field: ${message()}")
    }

    /**
     * Delegates validation to a nested [Validatable], prefixing all its errors
     * with [prefix] so paths read as `prefix.field: message`.
     *
     * ```
     * nest("scale", input.scale)
     * // → "scale.width: must be greater than 0"
     * ```
     */
    fun <T : Validatable> nest(prefix: String, item: T) {
        val nested = Validator()
        with(item) { nested.rules() }
        nested.errors.forEach { errors.add("$prefix.$it") }
    }

    /**
     * Validates each item in [items] as a [Validatable], prefixing errors
     * with the list name and index: `prefix[i].field: message`.
     *
     * ```
     * nest("poses", input.poses)
     * // → "poses[0].expression: cannot be blank"
     * ```
     */
    fun <T : Validatable> nest(prefix: String, items: List<T>) {
        items.forEachIndexed { index, item ->
            val nested = Validator()
            with(item) { nested.rules() }
            nested.errors.forEach { errors.add("$prefix[$index].$it") }
        }
    }

    /** Throws [ValidationException] if any rules have failed. */
    fun evaluate() {
        if (errors.isNotEmpty()) throw ValidationException(errors)
    }

    /** Returns all accumulated errors without throwing. */
    fun collectErrors(): List<String> = errors.toList()
}