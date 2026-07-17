package id.minion.i18n

import java.util.Locale
import java.util.Properties

/**
 * Resolves localized message templates from `resources/i18n/messages_<lang>.properties`.
 *
 * Bundles are loaded once at construction. Resolution falls back from the requested language to the
 * default language, and finally to the key itself if no template exists. Placeholders use
 * `String.format` (`%s`, `%d`), matching the app's existing message convention.
 *
 * @property supportedLanguages Language subtags this app ships bundles for (e.g. "en", "id").
 * @property defaultLocale Fallback locale when the request locale is unsupported.
 */
class Localizer(
    private val supportedLanguages: Set<String> = SUPPORTED,
    val defaultLocale: Locale = DEFAULT
) {
    private val bundles: Map<String, Properties> = supportedLanguages.associateWith { loadBundle(it) }

    /**
     * Resolves [key] for [locale], applying [args] via `String.format`.
     *
     * Falls back to the default language, then to [key] itself if the template is missing.
     */
    fun resolve(key: String, locale: Locale, args: List<Any> = emptyList()): String {
        val template = bundles[locale.language.lowercase(Locale.ROOT)]?.getProperty(key)
            ?: bundles[defaultLocale.language.lowercase(Locale.ROOT)]?.getProperty(key)
            ?: key
        return if (args.isEmpty()) template else String.format(template, *args.toTypedArray())
    }

    /** True if [lang] (a language subtag like "id") has a bundle. */
    fun isSupported(lang: String): Boolean = lang.lowercase(Locale.ROOT) in supportedLanguages

    private fun loadBundle(lang: String): Properties {
        val props = Properties()
        javaClass.classLoader.getResourceAsStream("i18n/messages_$lang.properties")?.use { stream ->
            stream.reader(Charsets.UTF_8).use(props::load)
        }
        return props
    }

    companion object {
        val DEFAULT: Locale = Locale.ENGLISH
        val SUPPORTED: Set<String> = setOf("en", "id")
    }
}
