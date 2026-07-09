package id.minion.data.dto

import id.minion.constant.AppConstants
import id.minion.data.table.UserColumn
import id.minion.utils.isValidEmail
import id.minion.utils.validation.Validatable
import id.minion.utils.validation.Validator
import kotlinx.serialization.Serializable

/**
 * Data Transfer Object (DTO) used to request user registration (sign up).
 *
 * This object encapsulates the necessary details for a new user account.
 * It implements [Validatable] to enforce business rules on the input data,
 * such as name length, email format, and password strength.
 *
 * @property name The full name of the user. Must not be blank and must adhere to length constraints.
 * @property email The unique email address of the user. Must be a valid email format.
 * @property referralCode An optional referral code provided by another user.
 * @property password The password for the new account. Must not be blank and must be at least 8 characters long.
 */
@Serializable
data class SignUpRequest(
    val name: String,
    val email: String,
    val referralCode: String? = null,
    val password: String
) : Validatable {
    override fun Validator.rules() {
        rule(UserColumn.NAME, name.isNotBlank()) {
            AppConstants.Message.BLANK_MESSAGE
        }
        rule(UserColumn.NAME, name.length <= UserColumn.MAX_NAME_LENGTH) {
            AppConstants.Message.EXCEED_CHAR_MESSAGE.format(UserColumn.MAX_NAME_LENGTH)
        }
        rule(UserColumn.EMAIL, email.isValidEmail()) {
            AppConstants.Message.NOT_VALID_EMAIL_MESSAGE
        }
        rule(UserColumn.EMAIL, email.length <= UserColumn.MAX_EMAIL_LENGTH) {
            AppConstants.Message.EXCEED_CHAR_MESSAGE.format(UserColumn.MAX_EMAIL_LENGTH)
        }
        rule(UserColumn.PASSWORD, password.isNotBlank()) {
            AppConstants.Message.BLANK_MESSAGE
        }
        rule(UserColumn.PASSWORD, password.length >= 8) {
            AppConstants.Message.MINIMUM_CHAR_MESSAGE.format(8)
        }
    }
}