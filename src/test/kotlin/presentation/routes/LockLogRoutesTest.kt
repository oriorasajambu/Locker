package id.minion.presentation.routes

import id.minion.constant.AppConstants
import id.minion.data.dto.LockEventLogResponse
import id.minion.exception.AppException
import id.minion.i18n.Msg
import id.minion.support.*
import id.minion.utils.PageRequest
import id.minion.utils.PagedResponse
import io.ktor.client.request.*
import io.ktor.http.*
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.slot
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Route tests for [lockLogRoutes] under `/api/v1/logs`.
 * The endpoint needs only a valid JWT — there is no admin gate; the caller's device pairings are
 * the access boundary. Each case follows Given / When / Then.
 */
class LockLogRoutesTest {

    private fun onePage() = PagedResponse(listOf(lockEventLogFixture), page = 1, limit = 20, total = 1)

    // ---------- GET /logs ----------

    @Test
    fun `GET logs with valid token returns 200 with paged logs`() {
        val mocks = RouteMocks()
        // Given a user with one log entry across their devices
        coEvery { mocks.getLockEventLogsUseCase(any(), any(), any()) } returns onePage()
        routeTest(mocks) {
            // When the user lists their logs
            val response = client.get("/api/v1/logs?page=1&limit=20") { bearerAuth(userToken()) }
            // Then it responds 200 with the entry, timestamped as an ISO-8601 UTC instant
            assertEquals(HttpStatusCode.OK, response.status)
            val body = response.apiResponse<PagedResponse<LockEventLogResponse>>()
            assertTrue(body.success)
            assertEquals(1L, body.data?.total)
            assertEquals("lock-001", body.data?.data?.firstOrNull()?.deviceId)
            assertEquals("2026-07-28T04:12:33Z", body.data?.data?.firstOrNull()?.timestamp)
        }
    }

    @Test
    fun `GET logs without token returns 401`() {
        routeTest {
            // Given no token
            // When listing logs
            val response = client.get("/api/v1/logs")
            // Then it responds 401 Unauthorized
            assertEquals(HttpStatusCode.Unauthorized, response.status)
        }
    }

    @Test
    fun `GET logs as a non-admin user returns 200`() {
        val mocks = RouteMocks()
        // Given a non-admin user with logs of their own
        coEvery { mocks.getLockEventLogsUseCase(any(), any(), any()) } returns onePage()
        routeTest(mocks) {
            // When they list their logs
            val response = client.get("/api/v1/logs") { bearerAuth(userToken()) }
            // Then there is no admin gate — it responds 200
            assertEquals(HttpStatusCode.OK, response.status)
        }
    }

    @Test
    fun `GET logs with deviceId query narrows to that device`() {
        val mocks = RouteMocks()
        // Given a user asking for a single device
        coEvery { mocks.getLockEventLogsUseCase(any(), any(), any()) } returns onePage()
        routeTest(mocks) {
            // When they pass deviceId
            client.get("/api/v1/logs?deviceId=lock-001") { bearerAuth(userToken()) }
            // Then the device reaches the use case
            coVerify { mocks.getLockEventLogsUseCase(any(), "lock-001", any()) }
        }
    }

    @Test
    fun `GET logs ignores a blank deviceId query parameter`() {
        val mocks = RouteMocks()
        // Given a client that sends an empty deviceId
        coEvery { mocks.getLockEventLogsUseCase(any(), any(), any()) } returns onePage()
        routeTest(mocks) {
            // When the request is made
            client.get("/api/v1/logs?deviceId=") { bearerAuth(userToken()) }
            // Then it is treated as absent, spanning all of the caller's devices
            coVerify { mocks.getLockEventLogsUseCase(any(), null, any()) }
        }
    }

    @Test
    fun `GET logs for a device not paired to the caller returns 404`() {
        val mocks = RouteMocks()
        // Given the device is not paired to the caller
        coEvery { mocks.getLockEventLogsUseCase(any(), any(), any()) } throws
            AppException.NotFound(Msg.DeviceNotFound)
        routeTest(mocks) {
            // When they request its logs
            val response = client.get("/api/v1/logs?deviceId=ghost") { bearerAuth(userToken()) }
            // Then it responds 404 Not Found
            assertEquals(HttpStatusCode.NotFound, response.status)
        }
    }

    @Test
    fun `GET logs for a caller with no paired devices returns 200 with an empty page`() {
        val mocks = RouteMocks()
        // Given a caller who owns no devices
        coEvery { mocks.getLockEventLogsUseCase(any(), any(), any()) } returns
            PagedResponse(emptyList(), page = 1, limit = 20, total = 0L)
        routeTest(mocks) {
            // When they list their logs
            val response = client.get("/api/v1/logs") { bearerAuth(userToken()) }
            // Then it responds 200 with an empty page rather than an error
            assertEquals(HttpStatusCode.OK, response.status)
            val body = response.apiResponse<PagedResponse<LockEventLogResponse>>()
            assertEquals(0L, body.data?.total)
            assertTrue(body.data?.data?.isEmpty() == true)
        }
    }

    @Test
    fun `GET logs clamps limit above the maximum`() {
        val mocks = RouteMocks()
        val pageSlot = slot<PageRequest>()
        // Given a caller asking for an absurd page size
        coEvery { mocks.getLockEventLogsUseCase(any(), any(), capture(pageSlot)) } returns
            PagedResponse(emptyList(), page = 1, limit = AppConstants.Pagination.MAX_LIMIT, total = 0L)
        routeTest(mocks) {
            // When the request is made
            client.get("/api/v1/logs?limit=5000") { bearerAuth(userToken()) }
            // Then PageRequest.from clamps it before it reaches the data layer
            assertEquals(AppConstants.Pagination.MAX_LIMIT, pageSlot.captured.limit)
        }
    }

    @Test
    fun `GET logs with non-numeric page and limit falls back to defaults`() {
        val mocks = RouteMocks()
        val pageSlot = slot<PageRequest>()
        // Given garbage pagination parameters
        coEvery { mocks.getLockEventLogsUseCase(any(), any(), capture(pageSlot)) } returns onePage()
        routeTest(mocks) {
            // When the request is made
            client.get("/api/v1/logs?page=abc&limit=xyz") { bearerAuth(userToken()) }
            // Then the defaults are used
            assertEquals(AppConstants.Pagination.DEFAULT_PAGE, pageSlot.captured.page)
            assertEquals(AppConstants.Pagination.DEFAULT_LIMIT, pageSlot.captured.limit)
        }
    }

    @Test
    fun `GET logs with page below one is coerced to the first page`() {
        val mocks = RouteMocks()
        val pageSlot = slot<PageRequest>()
        // Given a page number below the first page
        coEvery { mocks.getLockEventLogsUseCase(any(), any(), capture(pageSlot)) } returns onePage()
        routeTest(mocks) {
            // When the request is made
            client.get("/api/v1/logs?page=0") { bearerAuth(userToken()) }
            // Then it is coerced to page 1, keeping the offset non-negative
            assertEquals(1, pageSlot.captured.page)
        }
    }
}
