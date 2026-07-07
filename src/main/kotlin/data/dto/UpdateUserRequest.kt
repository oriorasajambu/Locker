package id.minion.data.dto

import id.minion.constant.AppConstants
import id.minion.data.table.UserColumn
import id.minion.domain.model.User
import id.minion.domain.model.UserRole
import id.minion.exception.AppException
import id.minion.utils.isValidEmail
import id.minion.utils.validation.Validatable
import id.minion.utils.validation.Validator
import kotlinx.serialization.Serializable

/**
 * Data Transfer Object (DTO) used for updating an existing user.
 *
 * This class encapsulates the request body for user updates and includes
 * validation rules to ensure data integrity before conversion to the domain model.
 *
 * @property name The full name of the user.
 * @property email The email address of the user.
 * @property role The role of the user (defaults to "USER").
 */
@Serializable
data class UpdateUserRequest(
    val name: String,
    val email: String,
    val password: String,
    val referralCode: String? = null
) : Validatable {

    /**
     * Defines the validation rules for the request fields.
     *
     * Rules include checks for non-blank values, maximum length constraints,
     * and ensuring the role is a valid-predefined role.
     */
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