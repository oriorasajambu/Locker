package id.minion.domain.model

enum class LockAction {
    UNLOCK,
    LOCK,
    DENY;

    fun toWireValue(): String = name.lowercase()
}