package id.minion.utils

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null
) {
    companion object {
        fun <T> success(data: T? = null, message: String = "Success") =
            ApiResponse(success = true, message = message, data = data)

        fun error(message: String) =
            ApiResponse(success = false, message = message, data = null)
    }
}