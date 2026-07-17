package id.minion.utils.validation

import id.minion.exception.FieldError
import id.minion.exception.ValidationException

/**
 * Executes the rules declared in [Validatable.rules] and throws
 * [ValidationException] if any fail.
 */
fun Validatable.validate() {
    val validator = Validator()
    with(this) { validator.rules() }
    validator.evaluate()
}

/**
 * Validates all items using their own [Validatable.rules], collecting every
 * error across every item before throwing a single [ValidationException].
 * Error paths are prefixed with the item index: `[0].field: message`.
 */
fun <T : Validatable> List<T>.validateBatch() {
    val allErrors = mutableListOf<FieldError>()
    forEachIndexed { index, item ->
        val validator = Validator()
        with(item) { validator.rules() }
        validator.collectErrors().forEach { allErrors.add(it.copy(field = "[$index].${it.field}")) }
    }
    if (allErrors.isNotEmpty()) throw ValidationException(allErrors)
}

/**
 * Executes an ad-hoc validation block without requiring [Validatable].
 * Useful for validating query parameters or groups of unrelated fields.
 * Call [Validator.evaluate] on the returned instance to throw if there are errors.
 */
fun validate(block: Validator.() -> Unit): Validator {
    val validator = Validator()
    validator.apply(block)
    return validator
}