package id.minion.constant

object AppConstants {
    object Route {
        const val API_PREFIX = "/api/v1"
        const val USERS = "/users"
        const val PRODUCTS = "/products"
    }

    object Header {
        const val AUTHORIZATION = "Authorization"
        const val CONTENT_TYPE = "Content-Type"
    }

    object Pagination {
        const val PAGE_PARAMETER = "page"
        const val LIMIT_PARAMETER = "limit"
        const val DEFAULT_PAGE = 1
        const val DEFAULT_LIMIT = 20
        const val MAX_LIMIT = 100
    }

    object Message {
        const val UNAUTHORIZED = "Unauthorized"
        const val FORBIDDEN = "Forbidden"
        const val INTERNAL_SERVER_ERROR = "Internal server error"
        const val BLANK_MESSAGE = "cannot be blank"
        const val EXCEED_CHAR_MESSAGE = "cannot exceed %d characters"
        const val MINIMUM_CHAR_MESSAGE = "must be minimum of %d characters"
        const val NOT_VALID_EMAIL_MESSAGE = "must be a valid email address"
        const val MUST_BE_ONE_OF_MESSAGE = "must be one of: %s"
        const val INVALID_ROLE_MESSAGE = "Invalid role: %s"
        const val MUST_BE_INTEGER = "'%s' must be an integer"
        const val EMAIL_IN_USED = "Email '%s' already in use"
        const val INVALID_USER_ID_MESSAGE = "Invalid user ID"
        const val ERROR_OCCURRED = "An error occurred"
        const val UNHANDLED_EXCEPTION = "Unhandled exception [%s]"
        const val ENDPOINT_NOT_FOUND = "Endpoint not found"
        const val METHOD_NOT_ALLOWED = "Method not allowed"
        const val USER_NOT_FOUND = "User not found"
        const val PIN_DIGITS_ONLY = "must contain digits only"
    }

    /**
     * Keypad PIN constraints, shared by pairing and PIN-update validation. Must mirror the
     * ESP32 firmware's MIN_PIN_LENGTH/MAX_PIN_LENGTH (digits only).
     */
    object Pin {
        const val MIN_LENGTH = 6
        const val MAX_LENGTH = 8
    }

    /**
     * Wire-level command action names published on the device `cmd` topic.
     */
    object Command {
        const val UPDATE_PIN = "update_pin"
    }

    object Topic {
        const val TOPIC_INDEX = 2

        // Wildcard
        const val BASE_TOPIC = "home/lock"
        const val TOPIC_LOG_WILDCARD = "$BASE_TOPIC/+/log"
        const val TOPIC_STATE_WILDCARD = "$BASE_TOPIC/+/state"
        const val TOPIC_STATUS_WILDCARD = "$BASE_TOPIC/+/status"
        const val TOPIC_VERIFY_WILDCARD = "$BASE_TOPIC/+/guest_pin"
        const val TOPIC_PAIRING_WILDCARD = "$BASE_TOPIC/+/pairing-complete"

        // Listener
        const val TOPIC_LOG_SUFFIX = "/log"
        const val TOPIC_STATE_SUFFIX = "/state"
        const val TOPIC_STATUS_SUFFIX = "/status"
        const val TOPIC_VERIFY_SUFFIX = "/guest_pin"
        const val TOPIC_PAIRING_COMPLETE = "/pairing-complete"

        // Publisher
        const val PUBLISH_TOPIC_PAIRING = "$BASE_TOPIC/%s/paired"
        const val PUBLISH_TOPIC_COMMAND = "$BASE_TOPIC/%s/cmd"
    }
}