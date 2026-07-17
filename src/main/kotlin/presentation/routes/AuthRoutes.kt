package id.minion.presentation.routes
import id.minion.i18n.Msg

import id.minion.data.dto.AuthResponse
import id.minion.data.dto.LoginRequest
import id.minion.data.dto.SignUpRequest
import id.minion.data.dto.toResponse
import id.minion.domain.usecase.LoginUseCase
import id.minion.domain.usecase.LogoutUseCase
import id.minion.domain.usecase.SignUpUseCase
import id.minion.exception.AppException
import id.minion.security.JwtService
import id.minion.utils.inject
import id.minion.utils.respondCatching
import id.minion.utils.validation.validate
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.routing.*

/**
 * Defines the routing logic for authentication endpoints.
 *
 * This function sets up routes for user sign-up, login, and logout,
 * handling token generation and validation.
 */
fun Route.authRoutes() {
    val signUp = inject<SignUpUseCase>()
    val login = inject<LoginUseCase>()
    val logout = inject<LogoutUseCase>()
    val jwtService = inject<JwtService>()

    route("/auth") {
        /**
         * Handles user sign-up.
         *
         * Endpoint: `POST /api/v1/auth/signup`
         *
         * @param request The sign-up data containing name, email, password, and optional referral code.
         * @return An {@link AuthResponse} containing the generated JWT token and user details.
         * @throws AppException.Conflict if the email is already registered.
         */
        post("/signup") {
            call.respondCatching(
                payloadName = "SignUp",
                successStatus = HttpStatusCode.Created
            ) {
                val request = call.receive<SignUpRequest>()
                request.validate()
                val user = signUp(request.name, request.email, request.referralCode, request.password)
                AuthResponse(token = jwtService.generateToken(user), user = user.toResponse())
            }
        }

        /**
         * Handles user login.
         *
         * Endpoint: `POST /api/v1/auth/login`
         *
         * @param request The login data containing email and password.
         * @return An {@link AuthResponse} containing the generated JWT token and user details.
         * @throws AppException.Unauthorized if the email or password is incorrect.
         */
        post("/login") {
            call.respondCatching(payloadName = "Login") {
                val request = call.receive<LoginRequest>()
                request.validate()
                val user = login(request.email, request.password)
                AuthResponse(token = jwtService.generateToken(user), user = user.toResponse())
            }
        }

        /**
         * Handles user logout and token revocation.
         *
         * Endpoint: `POST /api/v1/auth/logout`
         *
         * This route requires a valid JWT token. It extracts the JTI claim and
         * revokes the token using the {@link LogoutUseCase}.
         *
         * @return A successful response (HTTP 200 OK) with no content.
         * @throws AppException.BadRequest if the token is missing JTI or expiry information.
         */
        authenticate("auth-jwt") {
            post("/logout") {
                call.respondCatching(payloadName = "Logout") {
                    val principal = call.principal<JWTPrincipal>()!!
                    val jti = principal.payload.id ?: throw AppException.BadRequest(Msg.TokenNoJti)
                    val expiresAt = principal.expiresAt?.time ?: throw AppException.BadRequest(Msg.TokenNoExpiry)
                    logout(jti, expiresAt)
                    null // 200 OK, data: null
                }
            }
        }
    }
}