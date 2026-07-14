package id.minion.data.dto

import id.minion.domain.model.PairingRequestStatus

/**
 * Data Transfer Object (DTO) representing a request to pair a device.
 *
 * This object holds all necessary information to initiate and track a device pairing session.
 *
 * @property id The unique identifier of the pairing request (defaults to 0 if not set).
 * @property userId The ID of the user initiating the pairing request.
 * @property deviceId The unique identifier of the device to be paired.
 * @property deviceName An optional human-readable name for the device.
 * @property status The current status of the pairing request (defaults to PENDING).
 * @property requestedAt The timestamp (in milliseconds) when the request was made.
 * @property expiresAt The timestamp (in milliseconds) when the pairing request expires.
 */
data class DevicePairingRequest(
    val id: Int = 0,
    val userId: Int,
    val deviceId: String,
    val deviceName: String? = null,
    val pin: String,
    val cmdKey: String,
    val status: PairingRequestStatus = PairingRequestStatus.PENDING,
    val requestedAt: Long = System.currentTimeMillis(),
    val expiresAt: Long
)