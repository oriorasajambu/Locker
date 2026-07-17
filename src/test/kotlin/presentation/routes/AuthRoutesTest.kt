package id.minion.presentation.routes
import id.minion.i18n.Msg

import id.minion.data.dto.AuthResponse
import id.minion.data.dto.LoginRequest
import id.minion.data.dto.SignUpRequest
import id.minion.exception.AppException
import id.minion.support.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.mockk.coEvery
import kotlinx.serialization.json.JsonElement
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Route tests for [authRoutes] — `POST /api/v1/auth/{signup,login,logout}`.
 * Each case follows Given / When / Then.
 */
class AuthRoutesTest {

    // ---------- POST /auth/signup ----------

    @Test
    fun `POST signup with valid body returns 201 with token and user`() {
        val mocks = RouteMocks()
        // Given a sign-up use case that returns a created user
        coEvery { mocks.signUpUseCase(any(), any(), any(), any()) } returns normalUser
        routeTest(mocks) {
            // When a valid sign-up request is posted
            val response = client.post("/api/v1/auth/signup") {
                contentType(ContentType.Application.Json)
                setBody(jsonBody(SignUpRequest(name = "Jane", email = "jane@minion.id", password = "password1")))
            }
            // Then it responds 201 Created with a token and the user in the envelope
            assertEquals(HttpStatusCode.Created, response.status)
            val body = response.apiResponse<AuthResponse>()
            assertTrue(body.success)
            val data = assertNotNull(body.data)
            assertTrue(data.token.isNotBlank())
            assertEquals("jane@minion.id", data.user.email)
        }
    }

    @Test
    fun `POST signup with duplicate email returns 409`() {
        val mocks = RouteMocks()
        // Given the email is already registered
        coEvery { mocks.signUpUseCase(any(), any(), any(), any()) } throws
            AppException.Conflict(Msg.EmailAlreadyRegistered("jane@minion.id"))
        routeTest(mocks) {
            // When a sign-up request is posted
            val response = client.post("/api/v1/auth/signup") {
                contentType(ContentType.Application.Json)
                setBody(jsonBody(SignUpRequest(name = "Jane", email = "jane@minion.id", password = "password1")))
            }
            // Then it responds 409 Conflict
            assertEquals(HttpStatusCode.Conflict, response.status)
            assertFalse(response.apiResponse<JsonElement>().success)
        }
    }

    @Test
    fun `POST signup with short password returns 422`() {
        routeTest {
            // Given a request whose password is shorter than 8 characters
            // When it is posted
            val response = client.post("/api/v1/auth/signup") {
                contentType(ContentType.Application.Json)
                setBody(jsonBody(SignUpRequest(name = "Jane", email = "jane@minion.id", password = "short")))
            }
            // Then validation fails with 422 Unprocessable Entity
            assertEquals(HttpStatusCode.UnprocessableEntity, response.status)
            assertFalse(response.apiResponse<JsonElement>().success)
        }
    }

    // ---------- POST /auth/login ----------

    @Test
    fun `POST login with valid credentials returns 200 with token`() {
        val mocks = RouteMocks()
        // Given valid credentials for an existing user
        coEvery { mocks.loginUseCase(any(), any()) } returns normalUser
        routeTest(mocks) {
            // When the login request is posted
            val response = client.post("/api/v1/auth/login") {
                contentType(ContentType.Application.Json)
                setBody(jsonBody(LoginRequest(email = "jane@minion.id", password = "password1")))
            }
            // Then it responds 200 OK with a token
            assertEquals(HttpStatusCode.OK, response.status)
            val body = response.apiResponse<AuthResponse>()
            assertTrue(body.success)
            assertNotNull(body.data?.token)
        }
    }

    @Test
    fun `POST login with wrong credentials returns 401`() {
        val mocks = RouteMocks()
        // Given credentials that do not match any user
        coEvery { mocks.loginUseCase(any(), any()) } throws AppException.Unauthorized(Msg.InvalidCredentials)
        routeTest(mocks) {
            // When the login request is posted
            val response = client.post("/api/v1/auth/login") {
                contentType(ContentType.Application.Json)
                setBody(jsonBody(LoginRequest(email = "jane@minion.id", password = "password1")))
            }
            // Then it responds 401 Unauthorized
            assertEquals(HttpStatusCode.Unauthorized, response.status)
        }
    }

    @Test
    fun `POST login for deactivated account returns 403`() {
        val mocks = RouteMocks()
        // Given the account exists but is deactivated
        coEvery { mocks.loginUseCase(any(), any()) } throws AppException.Forbidden(Msg.AccountDeactivated)
        routeTest(mocks) {
            // When the login request is posted
            val response = client.post("/api/v1/auth/login") {
                contentType(ContentType.Application.Json)
                setBody(jsonBody(LoginRequest(email = "jane@minion.id", password = "password1")))
            }
            // Then it responds 403 Forbidden
            assertEquals(HttpStatusCode.Forbidden, response.status)
        }
    }

    @Test
    fun `POST login with blank email returns 422`() {
        routeTest {
            // Given a request with a blank email
            // When it is posted
            val response = client.post("/api/v1/auth/login") {
                contentType(ContentType.Application.Json)
                setBody(jsonBody(LoginRequest(email = "", password = "password1")))
            }
            // Then validation fails with 422
            assertEquals(HttpStatusCode.UnprocessableEntity, response.status)
        }
    }

    // ---------- POST /auth/logout ----------

    @Test
    fun `POST logout with valid token returns 200`() {
        routeTest {
            // Given an authenticated user with a valid bearer token
            // When logout is posted
            val response = client.post("/api/v1/auth/logout") {
                contentType(ContentType.Application.Json)
                bearerAuth(userToken())
            }
            // Then it responds 200 OK
            assertEquals(HttpStatusCode.OK, response.status)
            assertTrue(response.apiResponse<JsonElement>().success)
        }
    }

    @Test
    fun `POST logout without token returns 401`() {
        routeTest {
            // Given no bearer token is provided
            // When logout is posted
            val response = client.post("/api/v1/auth/logout") {
                contentType(ContentType.Application.Json)
            }
            // Then it responds 401 Unauthorized
            assertEquals(HttpStatusCode.Unauthorized, response.status)
        }
    }
}
