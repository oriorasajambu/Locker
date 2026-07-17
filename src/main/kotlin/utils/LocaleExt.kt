package id.minion.utils

import id.minion.i18n.Localizer
import id.minion.i18n.Msg
import io.ktor.server.application.*
import io.ktor.server.request.*
import org.koin.ktor.plugin.koin
import java.util.Locale

/**
 * Resolves the request locale from the `Accept-Language` header (quality-sorted), returning the
 * best supported language or the [Localizer]'s default when none match / the header is absent.
 */
fun ApplicationCall.resolveLocale(localizer: Localizer): Locale {
    val lang = request.acceptLanguageItems()
        .map { it.value.substringBefore("-").lowercase(Locale.ROOT) }
        .firstOrNull(localizer::isSupported)
    return if (lang != null) Locale(lang) else localizer.defaultLocale
}

/**
 * Translates a [Msg] into the caller's language, applying its args via `String.format`.
 * The single localization helper for routes, plugins, and response-boundary code.
 */
fun ApplicationCall.t(msg: Msg): String {
    val localizer = application.koin().get<Localizer>()
    return localizer.resolve(msg.key, resolveLocale(localizer), msg.args)
}
