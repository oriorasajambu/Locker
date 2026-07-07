package id.minion.domain.model

data class LockStatus(
    val deviceId: String,
    val status: String // e.g., "LOCKED", "UNLOCKED"
)
