package id.minion.utils.validation

import id.minion.exception.FieldError
import id.minion.exception.ValidationException
import id.minion.i18n.Msg

class Validator {
    private val errors = mutableListOf<FieldError>()

    /**
     * Registers a single field rule.
     * Records a [FieldError] with [msg] when [condition] is false. The message is resolved to
     * localized text at the response boundary.
     *
     * @param field The field name used in the error path.
     * @param condition Must be true for the field to pass.
     * @param msg Localizable failure message (key + args).
     */
    fun rule(field: String, condition: Boolean, msg: Msg) {
        if (!condition) errors.add(FieldError(field, msg))
    }

    /**
     * Delegates validation to a nested [Validatable], prefixing all its error paths
     * with [prefix] so they read as `prefix.field`.
     */
    fun <T : Validatable> nest(prefix: String, item: T) {
        val nested = Validator()
        with(item) { nested.rules() }
        nested.errors.forEach { errors.add(it.copy(field = "$prefix.${it.field}")) }
    }

    /**
     * Validates each item in [items] as a [Validatable], prefixing error paths
     * with the list name and index: `prefix[i].field`.
     */
    fun <T : Validatable> nest(prefix: String, items: List<T>) {
        items.forEachIndexed { index, item ->
            val nested = Validator()
            with(item) { nested.rules() }
            nested.errors.forEach { errors.add(it.copy(field = "$prefix[$index].${it.field}")) }
        }
    }

    /** Throws [ValidationException] if any rules have failed. */
    fun evaluate() {
        if (errors.isNotEmpty()) throw ValidationException(errors)
    }

    /** Returns all accumulated errors without throwing. */
    fun collectErrors(): List<FieldError> = errors.toList()
}
