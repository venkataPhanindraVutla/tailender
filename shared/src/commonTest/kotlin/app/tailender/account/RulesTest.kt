package app.tailender.account

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RulesTest {
    @Test
    fun emailIsNormalisedAndValidated() {
        assertEquals("rahul.m@gmail.com", normaliseEmail("  Rahul.M@Gmail.com "))
        assertFalse(isValidEmail("rahul@"))
        assertTrue(isValidEmail("rahul.m@gmail.com"))
    }

    @Test
    fun codeIsExactlySixDigits() {
        assertFalse(isValidCode("12345"))
        assertFalse(isValidCode("12a456"))
        assertTrue(isValidCode("482915"))
    }

    @Test
    fun phoneIsMasked() {
        assertEquals("+91 ••••• 43210", maskPhone("+919876543210"))
        assertNull(maskPhone(null))
    }

    @Test
    fun clubCodeIsNormalised() {
        assertEquals("HK7Q2M", normaliseClubCode(" hk7-q2m "))
    }
}
