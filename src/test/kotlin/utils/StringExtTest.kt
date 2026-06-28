package id.minion.utils

import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import org.junit.Test

class StringExtTest {

    @Test
    fun `isValidEmail should return true for valid email`() {
        assertTrue("test@example.com".isValidEmail())
        assertTrue("user.name@sub.domain.co".isValidEmail())
        assertTrue("a@b.co".isValidEmail())
    }

    @Test
    fun `isValidEmail should return false for invalid email`() {
        assertFalse("invalid-email".isValidEmail())
        assertFalse("missing@domain".isValidEmail())
        assertFalse("@missing.com".isValidEmail())
        assertFalse("user@.com".isValidEmail())
        assertFalse("user@domain.".isValidEmail())
    }
}