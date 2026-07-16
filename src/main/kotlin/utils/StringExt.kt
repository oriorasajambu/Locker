package id.minion.utils

import id.minion.domain.model.UserRole
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import java.util.*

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

/**
 * The caller's role from the JWT `role` claim, or null when the claim is missing or is not a
 * valid [UserRole]. Returning null (instead of throwing) lets route guards treat a malformed or
 * legacy token as "not authorized" (401) rather than surfacing a 500.
 */
val ApplicationCall.role: UserRole?
    get() = principal<JWTPrincipal>()?.payload?.getClaim("role")?.asString()
        ?.let { runCatching { UserRole.valueOf(it) }.getOrNull() }

val ApplicationCall.referredById: Int?
    get() = principal<JWTPrincipal>()?.payload?.getClaim("referral_id")?.asInt()

fun generateUUIDReferral(): String {
    return UUID.randomUUID().toString().replace("-", "").take(12).uppercase()
}