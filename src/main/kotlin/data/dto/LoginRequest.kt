package id.minion.data.dto

import id.minion.constant.AppConstants
import id.minion.data.table.UserColumn
import id.minion.utils.validation.Validatable
import id.minion.utils.validation.Validator
import kotlinx.serialization.Serializable

/**
 * Data Transfer Object (DTO) used to request user login.
 *
 * This object encapsulates the credentials required for authentication.
 * It implements [Validatable] to ensure the input meets minimum security and format requirements.
 *
 * @property email The user's email address. Must not be blank.
 * @property password The user's password. Must not be blank and must be at least 8 characters long.
 */
@Serializable
data class LoginRequest(
    val email: String,
    val password: String
) : Validatable {
    override fun Validator.rules() {
        rule(UserColumn.EMAIL, email.isNotBlank()) { AppConstants.Message.BLANK_MESSAGE }
        rule(UserColumn.PASSWORD, password.isNotBlank()) {
            AppConstants.Message.BLANK_MESSAGE
        }
        rule(UserColumn.PASSWORD, password.length >= 8) {
            AppConstants.Message.MINIMUM_CHAR_MESSAGE.format(8)
        }
    }
}