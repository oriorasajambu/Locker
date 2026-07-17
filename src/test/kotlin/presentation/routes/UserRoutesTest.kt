package id.minion.presentation.routes
import id.minion.i18n.Msg

import id.minion.data.dto.OtpRequest
import id.minion.data.dto.OtpResponse
import id.minion.data.dto.UpdateUserRequest
import id.minion.data.dto.UserResponse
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
 * Route tests for [userRoutes] under `/api/v1/users`, all requiring JWT + ADMIN.
 *
 * Note: the admin gate throws [AppException.Unauthorized] → 401 (not 403) for non-admin callers.
 * Each case follows Given / When / Then.
 */
class UserRoutesTest {

    // ---------- GET /users ----------

    @Test
    fun `GET users as admin returns 200 with list`() {
        val mocks = RouteMocks()
        // Given an admin and a repository with one user
        coEvery { mocks.getAllUsersUseCase(any()) } returns listOf(normalUser)
        routeTest(mocks) {
            // When an admin requests all users
            val response = client.get("/api/v1/users") { bearerAuth(adminToken()) }
            // Then it responds 200 with the user list
            assertEquals(HttpStatusCode.OK, response.status)
            val body = response.apiResponse<List<UserResponse>>()
            assertTrue(body.success)
            assertEquals(1, body.data?.size)
        }
    }

    @Test
    fun `GET users as non-admin returns 401`() {
        routeTest {
            // Given a standard (non-admin) user token
            // When they request all users
            val response = client.get("/api/v1/users") { bearerAuth(userToken()) }
            // Then the admin gate rejects with 401 Unauthorized
            assertEquals(HttpStatusCode.Unauthorized, response.status)
        }
    }

    @Test
    fun `GET users with a token missing the role claim returns 401 not 500`() {
        routeTest {
            // Given an otherwise-valid token that has no role claim
            // When it hits an admin-gated route
            val response = client.get("/api/v1/users") { bearerAuth(tokenWithoutRole()) }
            // Then the guard treats the unknown role as unauthorized (401), not a server error
            assertEquals(HttpStatusCode.Unauthorized, response.status)
        }
    }

    @Test
    fun `GET users without token returns 401`() {
        routeTest {
            // Given no token
            // When requesting all users
            val response = client.get("/api/v1/users")
            // Then it responds 401 Unauthorized
            assertEquals(HttpStatusCode.Unauthorized, response.status)
        }
    }

    // ---------- GET /users/paged ----------

    @Test
    fun `GET users paged as admin returns 200 with mapped page`() {
        val mocks = RouteMocks()
        // Given an admin and a one-item page of users
        coEvery { mocks.getAllUsersUseCase(any(), any(), any()) } returns
            id.minion.utils.PagedResponse(data = listOf(normalUser), page = 1, limit = 20, total = 1)
        routeTest(mocks) {
            // When an admin requests the paged list
            val response = client.get("/api/v1/users/paged?page=1&limit=20") { bearerAuth(adminToken()) }
            // Then it responds 200 OK with the user mapped to a serializable response
            assertEquals(HttpStatusCode.OK, response.status)
            val body = response.apiResponse<id.minion.utils.PagedResponse<UserResponse>>()
            assertTrue(body.success)
            assertEquals(1L, body.data?.total)
            assertEquals("jane@minion.id", body.data?.data?.firstOrNull()?.email)
        }
    }

    // ---------- GET /users/{id} ----------

    @Test
    fun `GET user by id as admin returns 200`() {
        val mocks = RouteMocks()
        // Given an admin and an existing user id
        coEvery { mocks.getUserByIdUseCase(2) } returns normalUser
        routeTest(mocks) {
            // When the admin fetches that user
            val response = client.get("/api/v1/users/2") { bearerAuth(adminToken()) }
            // Then it responds 200 with the user
            assertEquals(HttpStatusCode.OK, response.status)
            assertEquals(2, response.apiResponse<UserResponse>().data?.id)
        }
    }

    @Test
    fun `GET user by non-integer id returns 400`() {
        routeTest {
            // Given an admin and a non-integer id path segment
            // When the admin fetches it
            val response = client.get("/api/v1/users/abc") { bearerAuth(adminToken()) }
            // Then it responds 400 Bad Request
            assertEquals(HttpStatusCode.BadRequest, response.status)
        }
    }

    @Test
    fun `GET user by id when not found returns 404`() {
        val mocks = RouteMocks()
        // Given the requested user does not exist
        coEvery { mocks.getUserByIdUseCase(999) } throws AppException.NotFound(Msg.UserNotFound)
        routeTest(mocks) {
            // When the admin fetches it
            val response = client.get("/api/v1/users/999") { bearerAuth(adminToken()) }
            // Then it responds 404 Not Found
            assertEquals(HttpStatusCode.NotFound, response.status)
        }
    }

    // ---------- PUT /users/{id} ----------

    @Test
    fun `PUT user as admin with valid body returns 200`() {
        val mocks = RouteMocks()
        // Given an admin and a successful update of one of their children
        coEvery { mocks.updateUserUseCase(any(), any(), any(), any(), any(), any()) } returns normalUser
        routeTest(mocks) {
            // When the admin updates the user
            val response = client.put("/api/v1/users/2") {
                bearerAuth(adminToken())
                contentType(ContentType.Application.Json)
                setBody(jsonBody(UpdateUserRequest(name = "Jane R", email = "jane@minion.id", password = "password1")))
            }
            // Then it responds 200 OK
            assertEquals(HttpStatusCode.OK, response.status)
            assertTrue(response.apiResponse<UserResponse>().success)
        }
    }

    @Test
    fun `PUT user with invalid body returns 422`() {
        routeTest {
            // Given an admin and an invalid body (bad email, short password)
            // When the admin submits the update
            val response = client.put("/api/v1/users/2") {
                bearerAuth(adminToken())
                contentType(ContentType.Application.Json)
                setBody(jsonBody(UpdateUserRequest(name = "Jane", email = "not-an-email", password = "short")))
            }
            // Then validation fails with 422
            assertEquals(HttpStatusCode.UnprocessableEntity, response.status)
        }
    }

    @Test
    fun `PUT user as non-admin returns 401`() {
        routeTest {
            // Given a non-admin user
            // When they attempt an update
            val response = client.put("/api/v1/users/2") {
                bearerAuth(userToken())
                contentType(ContentType.Application.Json)
                setBody(jsonBody(UpdateUserRequest(name = "Jane", email = "jane@minion.id", password = "password1")))
            }
            // Then the admin gate rejects with 401
            assertEquals(HttpStatusCode.Unauthorized, response.status)
        }
    }

    // ---------- DELETE /users/{id} ----------

    @Test
    fun `DELETE user as admin returns 200`() {
        val mocks = RouteMocks()
        // Given an admin and a deletable child
        coEvery { mocks.deleteUserUseCase(any(), any()) } returns true
        routeTest(mocks) {
            // When the admin deletes the user
            val response = client.delete("/api/v1/users/2") { bearerAuth(adminToken()) }
            // Then it responds 200 OK
            assertEquals(HttpStatusCode.OK, response.status)
        }
    }

    @Test
    fun `DELETE user that is not the admin's child returns 404`() {
        val mocks = RouteMocks()
        // Given the target is not a child of the requesting admin (scoped delete found nothing)
        coEvery { mocks.deleteUserUseCase(any(), any()) } throws AppException.NotFound(Msg.UserNotFound)
        routeTest(mocks) {
            // When the admin attempts to delete it
            val response = client.delete("/api/v1/users/999") { bearerAuth(adminToken()) }
            // Then it responds 404 Not Found
            assertEquals(HttpStatusCode.NotFound, response.status)
        }
    }

    @Test
    fun `DELETE user as non-admin returns 401`() {
        routeTest {
            // Given a non-admin user
            // When they attempt a delete
            val response = client.delete("/api/v1/users/2") { bearerAuth(userToken()) }
            // Then the admin gate rejects with 401
            assertEquals(HttpStatusCode.Unauthorized, response.status)
        }
    }

    // ---------- POST /users/otp ----------

    @Test
    fun `POST otp as admin for paired device returns 200`() {
        val mocks = RouteMocks()
        // Given an admin and a paired device
        coEvery { mocks.createOtpUseCase(any(), any()) } returns otpFixture
        routeTest(mocks) {
            // When the admin requests an OTP
            val response = client.post("/api/v1/users/otp") {
                bearerAuth(adminToken())
                contentType(ContentType.Application.Json)
                setBody(jsonBody(OtpRequest(deviceId = "lock-001")))
            }
            // Then it responds 200 with the OTP
            assertEquals(HttpStatusCode.OK, response.status)
            assertEquals("654321", response.apiResponse<OtpResponse>().data?.code)
        }
    }

    @Test
    fun `POST otp for unpaired device returns 404`() {
        val mocks = RouteMocks()
        // Given the device is not paired to any user
        coEvery { mocks.createOtpUseCase(any(), any()) } throws AppException.NotFound(Msg.DeviceNotFound)
        routeTest(mocks) {
            // When the admin requests an OTP
            val response = client.post("/api/v1/users/otp") {
                bearerAuth(adminToken())
                contentType(ContentType.Application.Json)
                setBody(jsonBody(OtpRequest(deviceId = "ghost")))
            }
            // Then it responds 404 Not Found
            assertEquals(HttpStatusCode.NotFound, response.status)
        }
    }

    @Test
    fun `POST otp as non-admin returns 401`() {
        routeTest {
            // Given a non-admin user
            // When they request an OTP
            val response = client.post("/api/v1/users/otp") {
                bearerAuth(userToken())
                contentType(ContentType.Application.Json)
                setBody(jsonBody(OtpRequest(deviceId = "lock-001")))
            }
            // Then the admin gate rejects with 401
            assertEquals(HttpStatusCode.Unauthorized, response.status)
        }
    }
}
