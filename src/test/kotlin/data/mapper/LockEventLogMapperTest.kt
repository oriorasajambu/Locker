package id.minion.data.mapper

import id.minion.domain.model.LockEventLog
import java.time.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Tests for [LockEventLog.toResponse], the only place the UTC `timestamp` column is turned into a
 * wire format. Each case follows Given / When / Then.
 */
class LockEventLogMapperTest {

    private fun logAt(timestamp: LocalDateTime) = LockEventLog(
        id = 42,
        deviceId = "lock-001",
        event = "unlock",
        eventSource = "app",
        success = "true",
        detail = "unlocked via app",
        timestamp = timestamp,
    )

    @Test
    fun `toResponse formats the UTC timestamp as an ISO-8601 instant ending in Z`() {
        // Given a log entry at a known UTC wall-clock time
        val log = logAt(LocalDateTime.of(2026, 7, 28, 4, 12, 33))
        // When it is mapped to a response
        val response = log.toResponse()
        // Then the timestamp is an ISO-8601 instant, not a local date-time
        assertEquals("2026-07-28T04:12:33Z", response.timestamp)
        assertTrue(response.timestamp.endsWith("Z"))
    }

    @Test
    fun `toResponse keeps the seconds field at midnight`() {
        // Given a log entry at exactly midnight, where ISO_LOCAL_TIME would drop the seconds
        val log = logAt(LocalDateTime.of(2026, 7, 28, 0, 0, 0))
        // When it is mapped to a response
        val response = log.toResponse()
        // Then the seconds field survives — guards against swapping in a local-time formatter
        assertEquals("2026-07-28T00:00:00Z", response.timestamp)
    }

    @Test
    fun `toResponse preserves sub-second precision`() {
        // Given a log entry with milliseconds, as SQLite round-trips them
        val log = logAt(LocalDateTime.of(2026, 7, 28, 4, 12, 33, 123_000_000))
        // When it is mapped to a response
        val response = log.toResponse()
        // Then the fraction is carried through, still as a UTC instant
        assertEquals("2026-07-28T04:12:33.123Z", response.timestamp)
    }

    @Test
    fun `toResponse copies every non-timestamp field verbatim`() {
        // Given a fully populated log entry
        val log = logAt(LocalDateTime.of(2026, 7, 28, 4, 12, 33))
        // When it is mapped to a response
        val response = log.toResponse()
        // Then the remaining fields are unchanged
        assertEquals(log.id, response.id)
        assertEquals(log.deviceId, response.deviceId)
        assertEquals(log.event, response.event)
        assertEquals(log.eventSource, response.eventSource)
        assertEquals(log.success, response.success)
        assertEquals(log.detail, response.detail)
    }
}
