package id.minion.plugin

import id.minion.security.JwtService
import id.minion.utils.ApiResponse
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.*
import org.koin.ktor.ext.inject

fun Application.configureSecurity() {
    val jwtService: JwtService by inject()

    install(Authentication) {
        jwt("auth-jwt") {
            realm = jwtService.config.realm
            verifier(jwtService.verifier)

            validate { credential ->
                val userId = credential.payload.getClaim("userId").asInt()
                if (userId != null) JWTPrincipal(credential.payload) else null
            }

            challenge { _, _ ->
                call.respond(
                    HttpStatusCode.Unauthorized,
                    ApiResponse.error("Token is missing, invalid, or expired")
                )
            }
        }
    }
}