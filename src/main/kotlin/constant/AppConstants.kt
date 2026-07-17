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
        const val ACCEPT_LANGUAGE = "Accept-Language"
    }

    object Pagination {
        const val PAGE_PARAMETER = "page"
        const val LIMIT_PARAMETER = "limit"
        const val DEFAULT_PAGE = 1
        const val DEFAULT_LIMIT = 20
        const val MAX_LIMIT = 100
    }

    /**
     * Log-only literals (never sent to clients). User-facing messages live in the type-safe
     * [id.minion.i18n.Msg] catalog, resolved to localized text at the response boundary.
     */
    object Log {
        const val UNHANDLED_EXCEPTION = "Unhandled exception [%s]"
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