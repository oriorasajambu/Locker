package id.minion.utils

/**
 * Extension function to validate if a string is a valid email address.
 *
 * @return True if the string matches a standard email format, false otherwise.
 */
fun String.isValidEmail(): Boolean {
    return this.matches(Regex("^[\\w-.]+@([\\w-]+\\.)+[\\w-]{2,4}$"))
}