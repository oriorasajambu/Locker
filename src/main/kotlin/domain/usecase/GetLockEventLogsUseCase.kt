package id.minion.domain.usecase

import id.minion.domain.model.LockEventLog
import id.minion.domain.model.LogScope
import id.minion.domain.repository.DevicePairingRepository
import id.minion.domain.repository.LockLogRepository
import id.minion.exception.AppException
import id.minion.i18n.Msg
import id.minion.utils.PageRequest
import id.minion.utils.PagedResponse
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneOffset

/**
 * Use case responsible for reading the lock event audit trail, scoped to the caller's devices.
 *
 * `lock_event_logs` rows are keyed by device, not by user, so the log table carries no ownership
 * information of its own. This use case is where that gap is closed: it resolves the caller's
 * paired devices first and only then queries the log table, so a caller can never read events for
 * a device they do not own — regardless of which route reached it.
 *
 * @property logRepository The LockLogRepository used to read the audit trail.
 * @property devicePairRepository The DevicePairingRepository used to resolve device ownership.
 */
class GetLockEventLogsUseCase(
    private val logRepository: LockLogRepository,
    private val devicePairRepository: DevicePairingRepository
) {
    /**
     * Retrieves a page of lock event logs owned by [ownerId], newest first.
     *
     * When [deviceId] is supplied the result is narrowed to that single device, which must be
     * paired to [ownerId]. When it is null the result spans every device paired to [ownerId]; if
     * the caller has no paired devices an empty page is returned without querying the log table.
     *
     * Each device is clamped to its own pairing date, so a device that was unpaired and re-paired
     * to another account does not expose the previous owner's history.
     *
     * Any ADMIN/USER distinction is deliberately absent — the caller's own pairings are the only
     * access boundary. Routes resolve [ownerId] as `referredById ?: userId`, so a referred (child)
     * account reads its parent's device history.
     *
     * @param ownerId The ID of the account whose devices scope the query.
     * @param deviceId Optional device to narrow to; null means all of the owner's devices.
     * @param pageRequest Contains pagination details (limit, offset, page).
     * @return A [PagedResponse] containing the log entries and pagination metadata.
     * @throws AppException.NotFound if [deviceId] is supplied but is not paired to [ownerId].
     */
    suspend operator fun invoke(
        ownerId: Int,
        deviceId: String? = null,
        pageRequest: PageRequest
    ): PagedResponse<LockEventLog> {
        val pairings = if (deviceId != null) {
            listOf(
                devicePairRepository.findByUserAndDevice(ownerId, deviceId)
                    ?: throw AppException.NotFound(Msg.DeviceNotFound)
            )
        } else {
            devicePairRepository.findByUserId(ownerId)
        }

        val scopes = pairings.map { LogScope(it.deviceId, it.pairedAt.toUtcLocalDateTime()) }
        if (scopes.isEmpty()) return PagedResponse(emptyList(), pageRequest.page, pageRequest.limit, 0L)

        return logRepository.findByScopes(scopes, pageRequest)
    }

    /**
     * Converts an epoch-millis timestamp into the UTC wall-clock value stored in the log table.
     *
     * @receiver The timestamp in milliseconds since the epoch.
     * @return The equivalent [LocalDateTime] in UTC.
     */
    private fun Long.toUtcLocalDateTime(): LocalDateTime =
        LocalDateTime.ofInstant(Instant.ofEpochMilli(this), ZoneOffset.UTC)
}
