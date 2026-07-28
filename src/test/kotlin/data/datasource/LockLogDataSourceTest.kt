package id.minion.data.datasource

import id.minion.data.table.LockEventLogTable
import id.minion.domain.model.LogRequest
import id.minion.domain.model.LogScope
import id.minion.utils.PageRequest
import kotlinx.coroutines.runBlocking
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.deleteAll
import org.jetbrains.exposed.sql.transactions.transaction
import java.io.File
import java.time.LocalDateTime
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Tests for [LockLogDataSource.findByScopes] against a real SQLite database.
 *
 * Route tests mock the use case, so this is the only place the generated SQL — the per-device
 * cutoff, the ordering, and the count/data predicate agreement — actually executes.
 * Each case follows Given / When / Then.
 */
class LockLogDataSourceTest {

    /**
     * Exposed registers the first connected database as the JVM-wide default, and the data source
     * opens its transactions without naming one — so the connection is made once for the class and
     * each test starts from a truncated table rather than a fresh database.
     */
    private companion object {
        init {
            val dbFile = File.createTempFile("lock-log-test", ".db").apply { deleteOnExit() }
            Database.connect(url = "jdbc:sqlite:${dbFile.absolutePath}", driver = "org.sqlite.JDBC")
            transaction { SchemaUtils.createMissingTablesAndColumns(LockEventLogTable) }
        }
    }

    private val dataSource = LockLogDataSource()

    private fun at(day: Int, hour: Int, minute: Int) = LocalDateTime.of(2026, 7, day, hour, minute, 0)

    private suspend fun insert(deviceId: String, timestamp: LocalDateTime, detail: String = "d") {
        dataSource.insert(
            LogRequest(
                timeStamp = timestamp.toString(),
                deviceId = deviceId,
                event = "unlock",
                eventSource = "app",
                success = "true",
                detail = detail,
            )
        )
    }

    @BeforeTest
    fun setUp() {
        transaction { LockEventLogTable.deleteAll() }
    }

    @Test
    fun `findByScopes returns the scoped device's entries newest first`() = runBlocking {
        // Given three entries for one device
        insert("lock-001", at(28, 1, 0), detail = "oldest")
        insert("lock-001", at(28, 3, 0), detail = "newest")
        insert("lock-001", at(28, 2, 0), detail = "middle")

        // When the device is read with a cutoff that includes them all
        val page = dataSource.findByScopes(listOf(LogScope("lock-001", at(28, 0, 0))), PageRequest(1, 20))

        // Then they come back most recent first
        assertEquals(3L, page.total)
        assertEquals(listOf("newest", "middle", "oldest"), page.data.map { it.detail })
    }

    @Test
    fun `findByScopes excludes entries older than the scope cutoff`() = runBlocking {
        // Given entries from before and after the caller's pairing date
        insert("lock-001", at(28, 1, 0), detail = "previous owner")
        insert("lock-001", at(28, 5, 0), detail = "current owner")

        // When the device is read with a cutoff between them
        val page = dataSource.findByScopes(listOf(LogScope("lock-001", at(28, 3, 0))), PageRequest(1, 20))

        // Then only entries at or after the cutoff are visible
        assertEquals(1L, page.total)
        assertEquals("current owner", page.data.single().detail)
    }

    @Test
    fun `findByScopes applies each device's own cutoff independently`() = runBlocking {
        // Given two devices paired at different times, each with an early and a late entry
        insert("lock-001", at(28, 1, 0), detail = "a-early")
        insert("lock-001", at(28, 9, 0), detail = "a-late")
        insert("lock-002", at(28, 2, 0), detail = "b-early")
        insert("lock-002", at(28, 8, 0), detail = "b-late")

        // When both are read with different cutoffs
        val page = dataSource.findByScopes(
            listOf(
                LogScope("lock-001", at(28, 5, 0)),
                LogScope("lock-002", at(28, 0, 0)),
            ),
            PageRequest(1, 20)
        )

        // Then lock-001 is clamped but lock-002 is not
        assertEquals(3L, page.total)
        assertEquals(listOf("a-late", "b-late", "b-early"), page.data.map { it.detail })
    }

    @Test
    fun `findByScopes excludes devices outside the given scopes`() = runBlocking {
        // Given an entry for a device the caller does not own
        insert("lock-001", at(28, 1, 0), detail = "mine")
        insert("someone-else", at(28, 2, 0), detail = "theirs")

        // When only the owned device is scoped
        val page = dataSource.findByScopes(listOf(LogScope("lock-001", at(28, 0, 0))), PageRequest(1, 20))

        // Then the other device's entry never appears
        assertEquals(1L, page.total)
        assertEquals("mine", page.data.single().detail)
    }

    @Test
    fun `findByScopes reports the filtered total not the table size`() = runBlocking {
        // Given five entries for the caller and one for another device
        repeat(5) { insert("lock-001", at(28, it + 1, 0), detail = "mine-$it") }
        insert("someone-else", at(28, 7, 0), detail = "theirs")

        // When the first page of two is read
        val page = dataSource.findByScopes(listOf(LogScope("lock-001", at(28, 0, 0))), PageRequest(1, 2))

        // Then total counts only the scoped rows, so the page count stays correct
        assertEquals(5L, page.total)
        assertEquals(2, page.data.size)
    }

    @Test
    fun `findByScopes paginates without repeating or dropping entries`() = runBlocking {
        // Given four entries for one device
        repeat(4) { insert("lock-001", at(28, it + 1, 0), detail = "e$it") }

        // When two pages of two are read
        val scopes = listOf(LogScope("lock-001", at(28, 0, 0)))
        val first = dataSource.findByScopes(scopes, PageRequest(1, 2))
        val second = dataSource.findByScopes(scopes, PageRequest(2, 2))

        // Then the pages are disjoint and cover everything, newest first
        assertEquals(listOf("e3", "e2"), first.data.map { it.detail })
        assertEquals(listOf("e1", "e0"), second.data.map { it.detail })
    }

    @Test
    fun `findByScopes returns an empty page when no devices are scoped`() = runBlocking {
        // Given entries exist for some device
        insert("lock-001", at(28, 1, 0))

        // When the caller owns nothing
        val page = dataSource.findByScopes(emptyList(), PageRequest(1, 20))

        // Then an empty page is returned rather than every row
        assertEquals(0L, page.total)
        assertTrue(page.data.isEmpty())
        assertEquals(1, page.page)
        assertEquals(20, page.limit)
    }
}
