package id.minion.presentation.routes

import id.minion.data.dto.AuthResponse
import id.minion.data.dto.LoginRequest
import id.minion.data.dto.SignUpRequest
import id.minion.data.dto.toResponse
import id.minion.domain.usecase.LoginUseCase
import id.minion.domain.usecase.LogoutUseCase
import id.minion.domain.usecase.SignUpUseCase
import id.minion.exception.AppException
import id.minion.plugin.JsonHeaderValidator
import id.minion.security.JwtService
import id.minion.utils.inject
import id.minion.utils.respondCatching
import id.minion.utils.validation.validate
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.routing.*

fun Route.authRoutes() {
    val signUp = inject<SignUpUseCase>()
    val login = inject<LoginUseCase>()
    val logout = inject<LogoutUseCase>()
    val jwtService = inject<JwtService>()

    route("/auth") {
        install(JsonHeaderValidator)
        // POST /api/v1/auth/signup
        post("/signup") {
            call.respondCatching(
                payloadName = "SignUp",
                successStatus = HttpStatusCode.Created
            ) {
                val request = call.receive<SignUpRequest>()
                request.validate()
                val user = signUp(request.name, request.email, request.password)
                AuthResponse(token = jwtService.generateToken(user), user = user.toResponse())
            }
        }

        // POST /api/v1/auth/login
        post("/login") {
            call.respondCatching(payloadName = "Login") {
                val request = call.receive<LoginRequest>()
                request.validate()
                val user = login(request.email, request.password)
                AuthResponse(token = jwtService.generateToken(user), user = user.toResponse())
            }
        }

        authenticate("auth-jwt") {
            post("/logout") {
                call.respondCatching(payloadName = "Logout") {
                    val principal = call.principal<JWTPrincipal>()!!
                    val jti = principal.payload.id
                        ?: throw AppException.BadRequest("Token has no jti claim")
                    val expiresAt = principal.expiresAt?.time
                        ?: throw AppException.BadRequest("Token has no expiry")

                    logout(jti, expiresAt)
                    null   // 200 OK, data: null
                }
            }
        }
    }
}