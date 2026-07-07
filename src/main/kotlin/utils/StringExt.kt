package id.minion.utils

import io.ktor.server.application.ApplicationCall
import io.ktor.server.auth.jwt.JWTPrincipal
import io.ktor.server.auth.principal
import java.util.UUID

/**
 * Extension function to validate if a string is a valid email address.
 *
 * @return True if the string matches a standard email format, false otherwise.
 */
fun String.isValidEmail(): Boolean {
    return this.matches(Regex("^[\\w-.]+@([\\w-]+\\.)+[\\w-]{2,4}$"))
}

val ApplicationCall.userId: Int?
    get() = principal<JWTPrincipal>()?.payload?.getClaim("userId")?.asInt()

fun generateUUIDReferral(): String {
    return UUID.randomUUID().toString().replace("-", "").take(12).uppercase()
}