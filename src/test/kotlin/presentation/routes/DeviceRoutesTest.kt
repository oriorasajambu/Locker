package id.minion.presentation.routes
import id.minion.i18n.Msg

import id.minion.data.dto.DevicePairingRequest
import id.minion.data.dto.DevicePairingRequestResponse
import id.minion.data.dto.DevicePairingResponse
import id.minion.data.dto.InitiateDevicePairingRequest
import id.minion.data.dto.UpdatePinRequest
import id.minion.exception.AppException
import id.minion.support.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.mockk.coEvery
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Route tests for [deviceRoutes] under `/api/v1/devices`.
 * `GET /devices` needs only a valid JWT; `POST /devices/pair/initiate` requires ADMIN.
 * Each case follows Given / When / Then.
 */
class DeviceRoutesTest {

    // ---------- GET /devices ----------

    @Test
    fun `GET devices with valid token returns 200 with paired list`() {
        val mocks = RouteMocks()
        // Given a user with one paired device
        coEvery { mocks.getAllPairedDeviceUseCase(any()) } returns listOf(deviceFixture)
        routeTest(mocks) {
            // When the user lists their devices
            val response = client.get("/api/v1/devices") { bearerAuth(userToken()) }
            // Then it responds 200 with the paired devices
            assertEquals(HttpStatusCode.OK, response.status)
            val body = response.apiResponse<List<DevicePairingResponse>>()
            assertTrue(body.success)
            assertEquals("lock-001", body.data?.firstOrNull()?.deviceId)
        }
    }

    @Test
    fun `GET devices without token returns 401`() {
        routeTest {
            // Given no token
            // When listing devices
            val response = client.get("/api/v1/devices")
            // Then it responds 401 Unauthorized
            assertEquals(HttpStatusCode.Unauthorized, response.status)
        }
    }

    // ---------- POST /devices/pair/initiate ----------

    @Test
    fun `POST pair initiate as admin returns 202 Accepted`() {
        val mocks = RouteMocks()
        // Given an admin and a pairing request that is accepted
        coEvery { mocks.initiateDevicePairingUseCase(any(), any(), any(), any()) } returns
            DevicePairingRequest(
                id = 5,
                userId = adminUser.id,
                deviceId = "lock-001",
                deviceName = "Front Door",
                pin = "123456",
                cmdKey = "b".repeat(64),
                expiresAt = System.currentTimeMillis() + 600_000,
            )
        routeTest(mocks) {
            // When the admin initiates pairing
            val response = client.post("/api/v1/devices/pair/initiate") {
                bearerAuth(adminToken())
                contentType(ContentType.Application.Json)
                setBody(jsonBody(InitiateDevicePairingRequest(deviceId = "lock-001", deviceName = "Front Door", pin = "123456")))
            }
            // Then it responds 202 Accepted with the pairing request
            assertEquals(HttpStatusCode.Accepted, response.status)
            val body = response.apiResponse<DevicePairingRequestResponse>()
            assertTrue(body.success)
            assertEquals("lock-001", body.data?.deviceId)
        }
    }

    @Test
    fun `POST pair initiate as non-admin returns 401`() {
        routeTest {
            // Given a non-admin user
            // When they attempt to initiate pairing
            val response = client.post("/api/v1/devices/pair/initiate") {
                bearerAuth(userToken())
                contentType(ContentType.Application.Json)
                setBody(jsonBody(InitiateDevicePairingRequest(deviceId = "lock-001", deviceName = "Front Door", pin = "123456")))
            }
            // Then the admin gate rejects with 401
            assertEquals(HttpStatusCode.Unauthorized, response.status)
        }
    }

    @Test
    fun `POST pair initiate for already-paired device returns 409`() {
        val mocks = RouteMocks()
        // Given the device is already paired to the user
        coEvery { mocks.initiateDevicePairingUseCase(any(), any(), any(), any()) } throws
            AppException.Conflict(Msg.DeviceAlreadyPaired("lock-001"))
        routeTest(mocks) {
            // When the admin initiates pairing
            val response = client.post("/api/v1/devices/pair/initiate") {
                bearerAuth(adminToken())
                contentType(ContentType.Application.Json)
                setBody(jsonBody(InitiateDevicePairingRequest(deviceId = "lock-001", deviceName = "Front Door", pin = "123456")))
            }
            // Then it responds 409 Conflict
            assertEquals(HttpStatusCode.Conflict, response.status)
        }
    }

    @Test
    fun `POST pair initiate with invalid pin returns 422`() {
        routeTest {
            // Given an admin and a pin shorter than 6 characters
            // When they initiate pairing
            val response = client.post("/api/v1/devices/pair/initiate") {
                bearerAuth(adminToken())
                contentType(ContentType.Application.Json)
                setBody(jsonBody(InitiateDevicePairingRequest(deviceId = "lock-001", deviceName = "Front Door", pin = "123")))
            }
            // Then validation fails with 422
            assertEquals(HttpStatusCode.UnprocessableEntity, response.status)
        }
    }

    // ---------- POST /devices/pin ----------

    @Test
    fun `POST pin as admin returns 200`() {
        val mocks = RouteMocks()
        // Given an admin and a device paired to them (use case succeeds)
        coEvery { mocks.updatePinUseCase(any(), any(), any()) } returns Unit
        routeTest(mocks) {
            // When the admin changes the PIN
            val response = client.post("/api/v1/devices/pin") {
                bearerAuth(adminToken())
                contentType(ContentType.Application.Json)
                setBody(jsonBody(UpdatePinRequest(deviceId = "lock-001", pin = "739155")))
            }
            // Then it responds 200 OK
            assertEquals(HttpStatusCode.OK, response.status)
            assertTrue(response.apiResponse<Map<String, String>>().success)
        }
    }

    @Test
    fun `POST pin as non-admin returns 401`() {
        routeTest {
            // Given a non-admin user
            // When they attempt to change a PIN
            val response = client.post("/api/v1/devices/pin") {
                bearerAuth(userToken())
                contentType(ContentType.Application.Json)
                setBody(jsonBody(UpdatePinRequest(deviceId = "lock-001", pin = "739155")))
            }
            // Then the admin gate rejects with 401
            assertEquals(HttpStatusCode.Unauthorized, response.status)
        }
    }

    @Test
    fun `POST pin with non-digit pin returns 422`() {
        routeTest {
            // Given an admin and a pin containing non-digit characters
            // When they submit it
            val response = client.post("/api/v1/devices/pin") {
                bearerAuth(adminToken())
                contentType(ContentType.Application.Json)
                setBody(jsonBody(UpdatePinRequest(deviceId = "lock-001", pin = "abc123")))
            }
            // Then validation fails with 422
            assertEquals(HttpStatusCode.UnprocessableEntity, response.status)
        }
    }

    @Test
    fun `POST pin for a device not paired to the caller returns 404`() {
        val mocks = RouteMocks()
        // Given the device is not paired to the requesting admin
        coEvery { mocks.updatePinUseCase(any(), any(), any()) } throws AppException.NotFound(Msg.DeviceNotFound)
        routeTest(mocks) {
            // When the admin changes the PIN
            val response = client.post("/api/v1/devices/pin") {
                bearerAuth(adminToken())
                contentType(ContentType.Application.Json)
                setBody(jsonBody(UpdatePinRequest(deviceId = "ghost", pin = "739155")))
            }
            // Then it responds 404 Not Found
            assertEquals(HttpStatusCode.NotFound, response.status)
        }
    }
}
