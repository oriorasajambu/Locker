package id.minion.data.dto

import id.minion.constant.AppConstants
import id.minion.data.table.UserColumn
import id.minion.domain.model.UserRole
import id.minion.utils.isValidEmail
import id.minion.utils.validation.Validatable
import id.minion.utils.validation.Validator
import kotlinx.serialization.Serializable

@Serializable
data class SignUpRequest(
    val name: String,
    val email: String,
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
