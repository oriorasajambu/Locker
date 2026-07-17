package id.minion.plugin

import id.minion.domain.repository.TokenBlacklistRepository
import id.minion.i18n.Msg
import id.minion.security.JwtService
import id.minion.utils.ApiResponse
import id.minion.utils.t
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.*
import org.koin.ktor.ext.inject

/**
 * Configures the security features of the application, primarily JWT authentication.
 *
 * This function installs the Ktor Authentication feature and configures a JWT
 * authentication provider. It uses the {@link JwtService} for token verification
 * and the {@link TokenBlacklistRepository} to ensure revoked tokens (e.g., after logout)
 * are rejected.
 */
fun Application.configureSecurity() {
    val jwtService: JwtService by inject()
    val tokenBlacklistRepository: TokenBlacklistRepository by inject()

    install(Authentication) {
        jwt("auth-jwt") {
            realm = jwtService.config.realm
            verifier(jwtService.verifier)

            validate { credential ->
                val jti = credential.payload.id ?: return@validate null
                if (tokenBlacklistRepository.isRevoked(jti)) return@validate null
                JWTPrincipal(credential.payload)
            }

            challenge { _, _ ->
                call.respond(
                    HttpStatusCode.Unauthorized,
                    ApiResponse.error(call.t(Msg.JwtChallenge))
                )
            }
        }
    }
}