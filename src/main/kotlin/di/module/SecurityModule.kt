package id.minion.di.module

import id.minion.security.JwtConfig
import id.minion.security.JwtService
import id.minion.security.PasswordHasher
import io.ktor.server.config.ApplicationConfig
import io.ktor.server.config.tryGetString
import org.koin.dsl.module

fun securityModule(config: ApplicationConfig) = module {
    single {
        JwtConfig(
            secret = config.property("jwt.secret").getString(),
            issuer = config.property("jwt.issuer").getString(),
            audience = config.property("jwt.audience").getString(),
            realm = config.tryGetString("jwt.realm") ?: "id.minion API",
            expiresInMs = config.tryGetString("jwt.expiresInMs")?.toLongOrNull() ?: 86_400_000L
        )
    }
    single { JwtService(get()) }
    single { PasswordHasher() }
}