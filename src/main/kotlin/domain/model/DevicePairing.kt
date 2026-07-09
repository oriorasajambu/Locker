package id.minion.domain.model

data class DevicePairing(
    val id: Int = 0,
    val userId: Int,
    val deviceId: String,
    val deviceName: String? = null,
    val cmdKey: String,
    val isActive: Boolean = true,
    val pairedAt: Long = System.currentTimeMillis()
)
