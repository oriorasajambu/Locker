package id.minion.domain.model

data class PairingCompletionEvent(
    val deviceId: String,
    val success: Boolean,
    val detail: String? = null
)