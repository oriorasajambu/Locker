package id.minion.presentation.routes
import id.minion.i18n.Msg

import id.minion.data.dto.DeviceCommandRequest
import id.minion.domain.model.LockAction
import id.minion.exception.AppException
import id.minion.support.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.mockk.coEvery
import kotlinx.serialization.json.JsonElement
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Route tests for [lockCommandRoutes] — `POST /api/v1/locks/command` (JWT required).
 * Each case follows Given / When / Then.
 */
class LockCommandRouteTest {

    @Test
    fun `POST command with valid token and action returns 200`() {
        val mocks = RouteMocks()
        // Given a device paired to the user and a valid UNLOCK command
        coEvery { mocks.sendLockCommandUseCase(any(), any(), any()) } returns Unit
        routeTest(mocks) {
            // When the user sends the command
            val response = client.post("/api/v1/locks/command") {
                bearerAuth(userToken())
                contentType(ContentType.Application.Json)
                setBody(jsonBody(DeviceCommandRequest(deviceId = "lock-001", action = LockAction.UNLOCK)))
            }
            // Then it responds 200 with a success envelope
            assertEquals(HttpStatusCode.OK, response.status)
            assertTrue(response.apiResponse<Map<String, String>>().success)
        }
    }

    @Test
    fun `POST command for unpaired device returns 400`() {
        val mocks = RouteMocks()
        // Given the device is not paired to the user
        coEvery { mocks.sendLockCommandUseCase(any(), any(), any()) } throws AppException.BadRequest(Msg.DeviceNotFound)
        routeTest(mocks) {
            // When the user sends the command
            val response = client.post("/api/v1/locks/command") {
                bearerAuth(userToken())
                contentType(ContentType.Application.Json)
                setBody(jsonBody(DeviceCommandRequest(deviceId = "ghost", action = LockAction.UNLOCK)))
            }
            // Then it responds 400 Bad Request
            assertEquals(HttpStatusCode.BadRequest, response.status)
        }
    }

    @Test
    fun `POST command with DENY action returns 422`() {
        routeTest {
            // Given a command whose action is neither LOCK nor UNLOCK
            // When the user sends it
            val response = client.post("/api/v1/locks/command") {
                bearerAuth(userToken())
                contentType(ContentType.Application.Json)
                setBody(jsonBody(DeviceCommandRequest(deviceId = "lock-001", action = LockAction.DENY)))
            }
            // Then validation fails with 422
            assertEquals(HttpStatusCode.UnprocessableEntity, response.status)
            assertTrue(!response.apiResponse<JsonElement>().success)
        }
    }

    @Test
    fun `POST command without token returns 401`() {
        routeTest {
            // Given no bearer token
            // When a command is sent
            val response = client.post("/api/v1/locks/command") {
                contentType(ContentType.Application.Json)
                setBody(jsonBody(DeviceCommandRequest(deviceId = "lock-001", action = LockAction.UNLOCK)))
            }
            // Then it responds 401 Unauthorized
            assertEquals(HttpStatusCode.Unauthorized, response.status)
        }
    }
}
