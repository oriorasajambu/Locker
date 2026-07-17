package id.minion.presentation.routes
import id.minion.i18n.Msg

import id.minion.constant.AppConstants
import id.minion.data.dto.AuthResponse
import id.minion.data.dto.LoginRequest
import id.minion.exception.AppException
import id.minion.support.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.mockk.coEvery
import kotlinx.serialization.json.JsonElement
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * End-to-end localization tests: the same endpoint returns Indonesian or English response messages
 * based on the `Accept-Language` header. Given / When / Then.
 */
class LocalizationRoutesTest {

    private fun HttpRequestBuilder.acceptLanguage(lang: String) =
        header(AppConstants.Header.ACCEPT_LANGUAGE, lang)

    // ---------- error messages ----------

    @Test
    fun `error message is Indonesian when Accept-Language is id`() {
        val mocks = RouteMocks()
        coEvery { mocks.loginUseCase(any(), any()) } throws
            AppException.Unauthorized(Msg.InvalidCredentials)
        routeTest(mocks) {
            // Given a client requesting Indonesian
            // When login fails
            val response = client.post("/api/v1/auth/login") {
                acceptLanguage("id")
                contentType(ContentType.Application.Json)
                setBody(jsonBody(LoginRequest("jane@minion.id", "password1")))
            }
            // Then the error message is Indonesian
            assertEquals(HttpStatusCode.Unauthorized, response.status)
            assertEquals("Email atau kata sandi salah", response.apiResponse<JsonElement>().message)
        }
    }

    @Test
    fun `error message is English when no Accept-Language is sent`() {
        val mocks = RouteMocks()
        coEvery { mocks.loginUseCase(any(), any()) } throws
            AppException.Unauthorized(Msg.InvalidCredentials)
        routeTest(mocks) {
            // Given no Accept-Language header (default)
            val response = client.post("/api/v1/auth/login") {
                contentType(ContentType.Application.Json)
                setBody(jsonBody(LoginRequest("jane@minion.id", "password1")))
            }
            // Then the error message is English
            assertEquals("Invalid email or password", response.apiResponse<JsonElement>().message)
        }
    }

    @Test
    fun `unsupported Accept-Language falls back to English`() {
        val mocks = RouteMocks()
        coEvery { mocks.loginUseCase(any(), any()) } throws
            AppException.Unauthorized(Msg.InvalidCredentials)
        routeTest(mocks) {
            // Given an unsupported language with a supported fallback (fr, then en)
            val response = client.post("/api/v1/auth/login") {
                acceptLanguage("fr-FR,fr;q=0.9,en;q=0.5")
                contentType(ContentType.Application.Json)
                setBody(jsonBody(LoginRequest("jane@minion.id", "password1")))
            }
            // Then it resolves to the supported English message
            assertEquals("Invalid email or password", response.apiResponse<JsonElement>().message)
        }
    }

    // ---------- validation messages ----------

    @Test
    fun `validation message is Indonesian when Accept-Language is id`() {
        routeTest {
            // Given a request that fails validation (blank email) and asks for Indonesian
            val response = client.post("/api/v1/auth/login") {
                acceptLanguage("id")
                contentType(ContentType.Application.Json)
                setBody(jsonBody(LoginRequest("", "password1")))
            }
            // Then the 422 body carries the Indonesian validation text (prefixed by the field id)
            assertEquals(HttpStatusCode.UnprocessableEntity, response.status)
            assertEquals("email: tidak boleh kosong", response.apiResponse<JsonElement>().message)
        }
    }

    // ---------- success messages ----------

    @Test
    fun `success envelope message is localized`() {
        val mocks = RouteMocks()
        coEvery { mocks.loginUseCase(any(), any()) } returns normalUser
        routeTest(mocks) {
            // Given a successful login requested in Indonesian
            val response = client.post("/api/v1/auth/login") {
                acceptLanguage("id")
                contentType(ContentType.Application.Json)
                setBody(jsonBody(LoginRequest("jane@minion.id", "password1")))
            }
            // Then the envelope message is the Indonesian "Success"
            assertEquals(HttpStatusCode.OK, response.status)
            assertEquals("Berhasil", response.apiResponse<AuthResponse>().message)
        }
    }
}
