package id.minion.domain.model

/**
 * Defines the possible actions that can be performed on a lock device.
 */
enum class LockAction {
    /**
     * Action to unlock the device.
     */
    UNLOCK,
    /**
     * Action to lock the device.
     */
    LOCK,
    /**
     * Action to deny access or prevent a state change.
     */
    DENY;

    /**
     * Converts the enum name to a lowercase string suitable for wire communication.
     *
     * @return The lowercase string representation of the action.
     */
    fun toWireValue(): String = name.lowercase()
}