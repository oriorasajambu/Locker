package id.minion.utils

/**
 * Extension function to validate if an integer is a valid number.
 *
 * @return True if the string can be parsed as an integer, false otherwise.
 */
fun String.isValidInt(): Boolean {
    return this.toIntOrNull() != null
}