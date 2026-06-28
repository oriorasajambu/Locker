package id.minion.utils.validation

/**
 * Marks a class as self-validating.
 * Implement [rules] to declare field constraints using [Validator.rule] and [Validator.nest].
 */
interface Validatable {
    /** Declares all validation rules for this object. */
    fun Validator.rules()
}