package id.minion.i18n

import java.util.Locale
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Unit tests for [Localizer] — bundle resolution, locale fallback, and argument formatting.
 * Given / When / Then.
 */
class LocalizerTest {

    private val localizer = Localizer()
    private val indonesian: Locale = Locale.forLanguageTag("id")

    @Test
    fun `resolves an English message for the English locale`() {
        // Given the English locale / When resolving a key / Then the English text is returned
        assertEquals("User not found", localizer.resolve("error.user_not_found", Locale.ENGLISH))
    }

    @Test
    fun `resolves an Indonesian message for the Indonesian locale`() {
        // Given the Indonesian locale / When resolving / Then the Indonesian text is returned
        assertEquals("Pengguna tidak ditemukan", localizer.resolve("error.user_not_found", indonesian))
    }

    @Test
    fun `falls back to English for an unsupported locale`() {
        // Given an unsupported locale (French) / When resolving / Then English is used
        assertEquals("User not found", localizer.resolve("error.user_not_found", Locale.FRENCH))
    }

    @Test
    fun `returns the key itself when the key is unknown`() {
        // Given a key that exists in no bundle / When resolving / Then the key is echoed back
        assertEquals("error.does_not_exist", localizer.resolve("error.does_not_exist", indonesian))
    }

    @Test
    fun `formats numeric arguments per locale`() {
        // Given a template with a %d placeholder / When resolving with an arg / Then it is formatted
        assertEquals("must be minimum of 8 characters", localizer.resolve("validation.min_chars", Locale.ENGLISH, listOf(8)))
        assertEquals("minimal 8 karakter", localizer.resolve("validation.min_chars", indonesian, listOf(8)))
    }

    @Test
    fun `formats string arguments per locale`() {
        // Given a template with a %s placeholder / When resolving with an arg / Then it is formatted
        assertEquals(
            "Email 'a@b.com' is already registered",
            localizer.resolve("error.email_already_registered", Locale.ENGLISH, listOf("a@b.com"))
        )
        assertEquals(
            "Email 'a@b.com' sudah terdaftar",
            localizer.resolve("error.email_already_registered", indonesian, listOf("a@b.com"))
        )
    }

    @Test
    fun `isSupported reflects shipped bundles`() {
        assertEquals(true, localizer.isSupported("id"))
        assertEquals(true, localizer.isSupported("EN"))
        assertEquals(false, localizer.isSupported("fr"))
    }
}
