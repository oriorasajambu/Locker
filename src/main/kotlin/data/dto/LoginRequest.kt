package id.minion.data.dto

import id.minion.constant.AppConstants
import id.minion.data.table.UserColumn
import id.minion.utils.validation.Validatable
import id.minion.utils.validation.Validator
import kotlinx.serialization.Serializable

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