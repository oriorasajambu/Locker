package id.minion.data.mapper

import id.minion.data.dto.LockEventLogResponse
import id.minion.data.table.LockEventLogTable
import id.minion.domain.model.LockEventLog
import id.minion.utils.PagedResponse
import org.jetbrains.exposed.sql.ResultRow
import java.time.ZoneOffset

/**
 * Provides utility functions for mapping lock event log data between database rows,
 * the domain model, and Data Transfer Objects (DTOs).
 */

/**
 * Converts an Exposed SQL [ResultRow] into a [LockEventLog] domain model.
 *
 * The stored timestamp is carried through unchanged; it already represents UTC.
 *
 * @receiver The SQL result row containing lock event log data.
 * @return A fully populated [LockEventLog] object.
 */
fun ResultRow.toLockEventLog(): LockEventLog = LockEventLog(
    id = this[LockEventLogTable.id],
    deviceId = this[LockEventLogTable.deviceId],
    event = this[LockEventLogTable.event],
    eventSource = this[LockEventLogTable.eventSource],
    success = this[LockEventLogTable.success],
    detail = this[LockEventLogTable.detail],
    timestamp = this[LockEventLogTable.timestamp]
)

/**
 * Converts a [LockEventLog] domain model into a [LockEventLogResponse] DTO.
 *
 * [LockEventLog.timestamp] is a UTC wall-clock value with no zone attached, so it is anchored to
 * [ZoneOffset.UTC] before formatting. `Instant.toString()` uses
 * [java.time.format.DateTimeFormatter.ISO_INSTANT], which always emits the seconds field and the
 * `Z` suffix (e.g. `2026-07-28T04:12:33Z`).
 *
 * @receiver The domain model to convert.
 * @return A [LockEventLogResponse] suitable for an API response.
 */
fun LockEventLog.toResponse(): LockEventLogResponse = LockEventLogResponse(
    id = id,
    deviceId = deviceId,
    event = event,
    eventSource = eventSource,
    success = success,
    detail = detail,
    timestamp = timestamp.toInstant(ZoneOffset.UTC).toString()
)

/**
 * Converts a page of [LockEventLog] domain models into a page of [LockEventLogResponse] DTOs,
 * preserving the pagination metadata.
 *
 * This is typically used when preparing data for an API response.
 *
 * @receiver The page of domain models to convert.
 * @return A [PagedResponse] of serializable DTOs.
 */
fun PagedResponse<LockEventLog>.toResponse(): PagedResponse<LockEventLogResponse> = PagedResponse(
    data = data.map { it.toResponse() },
    page = page,
    limit = limit,
    total = total
)
