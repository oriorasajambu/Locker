package id.minion.domain.model

/**
 * Defines the possible states of a device pairing request.
 */
enum class PairingRequestStatus {
    /**
     * The request has been made but not yet confirmed by the device.
     */
    PENDING,
    /**
     * The device has confirmed the pairing request.
     */
    CONFIRMED,
    /**
     * The pairing window has passed, and the request is considered stale.
     */
    EXPIRED
}