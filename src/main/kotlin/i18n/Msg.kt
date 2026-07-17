package id.minion.i18n

/**
 * Type-safe catalog of localizable messages — the app's analog of Android `R.string`.
 *
 * Each entry owns its bundle [key] and its `String.format` [args], so call sites are
 * compile-time-checked: you can't reference a nonexistent key or mismatch an argument. Resolve one
 * to localized text with `ApplicationCall.t(msg)` at the response boundary.
 *
 * @property key The `messages_*.properties` key for this message.
 * @property args Arguments applied to the resolved template.
 */
sealed class Msg(val key: String, vararg arguments: Any) {
    val args: List<Any> = arguments.toList()

    // ----- errors (no args) -----
    data object Unauthorized : Msg("error.unauthorized")
    data object Forbidden : Msg("error.forbidden")
    data object Internal : Msg("error.internal")
    data object ErrorOccurred : Msg("error.error_occurred")
    data object EndpointNotFound : Msg("error.endpoint_not_found")
    data object MethodNotAllowed : Msg("error.method_not_allowed")
    data object UserNotFound : Msg("error.user_not_found")
    data object DeviceNotFound : Msg("error.device_not_found")
    data object InvalidCredentials : Msg("error.invalid_credentials")
    data object AccountDeactivated : Msg("error.account_deactivated")
    data object TokenNoJti : Msg("error.token_no_jti")
    data object TokenNoExpiry : Msg("error.token_no_expiry")
    data object JwtChallenge : Msg("error.jwt_challenge")
    data object ValidationFailed : Msg("error.validation_failed")

    // ----- errors (parameterized) -----
    class MustBeInteger(field: String) : Msg("error.must_be_integer", field)
    class EmailAlreadyRegistered(email: String) : Msg("error.email_already_registered", email)
    class DeviceAlreadyPaired(deviceId: String) : Msg("error.device_already_paired", deviceId)
    class DeviceBeingPaired(deviceId: String) : Msg("error.device_being_paired", deviceId)

    // ----- validation (no args) -----
    data object Blank : Msg("validation.blank")
    data object InvalidEmail : Msg("validation.invalid_email")
    data object PinDigitsOnly : Msg("validation.pin_digits_only")
    data object ActionLockOrUnlock : Msg("validation.action_lock_or_unlock")

    // ----- validation (parameterized) -----
    class ExceedChars(max: Int) : Msg("validation.exceed_chars", max)
    class MinChars(min: Int) : Msg("validation.min_chars", min)

    // ----- success / misc -----
    data object Success : Msg("success.generic")
    data object CommandPublished : Msg("success.command_published")
    data object PinUpdatePublished : Msg("success.pin_update_published")
    data object Welcome : Msg("misc.welcome")
}
