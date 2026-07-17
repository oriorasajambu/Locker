package id.minion.exception

import id.minion.i18n.Msg

/**
 * A single field validation failure carried as a localizable [Msg] rather than a pre-formatted
 * string, so the message can be resolved in the caller's language at the boundary.
 *
 * @property field The field path (e.g. `email`, `poses[0].expression`).
 * @property msg The localizable failure message (key + args).
 */
data class FieldError(
    val field: String,
    val msg: Msg
)
