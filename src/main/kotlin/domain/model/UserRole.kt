package id.minion.domain.model

/**
 * Defines the possible roles a user can have within the system.
 */
enum class UserRole {
    /**
     * Administrator role, typically having elevated permissions.
     */
    ADMIN,
    /**
     * Standard user role.
     */
    USER
}