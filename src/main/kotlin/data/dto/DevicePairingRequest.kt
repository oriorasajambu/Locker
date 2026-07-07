package id.minion.data.dto

import id.minion.domain.model.PairingRequestStatus

data class DevicePairingRequest(
    val id: Int = 0,
    val userId: Int,
    val deviceId: String,
    val deviceName: String? = null,
    val status: PairingRequestStatus = PairingRequestStatus.PENDING,
    val requestedAt: Long = System.currentTimeMillis(),
    val expiresAt: Long
)