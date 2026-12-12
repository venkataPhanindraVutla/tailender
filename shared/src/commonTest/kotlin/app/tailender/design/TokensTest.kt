package app.tailender.design

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TokensTest {
    @Test
    fun nightValuesMatchSpec() {
        assertEquals(0xFF0B0C0E, Tokens.night.bg)
        assertEquals(0x14FFFFFFL, Tokens.night.border)
        assertEquals(0xFF8A5600, Tokens.day.signalText)
        assertEquals(0xFF5AA9FF, Tokens.riderColours.first())
        assertEquals(8, Tokens.riderColours.size)
    }

    @Test
    fun textMeetsAaInBothThemes() {
        for ((name, p) in listOf("night" to Tokens.night, "day" to Tokens.day)) {
            fun check(label: String, fg: Long, bg: Long) {
                val r = contrastRatio(fg, bg)
                assertTrue(r >= 4.5, "$name $label contrast $r")
            }
            check("text/bg", p.text, p.bg)
            check("textSecondary/surface", p.textSecondary, p.surface)
            check("textMuted/bg", p.textMuted, p.bg)
            check("onInk/ink", p.onInk, p.ink)
        }
        assertTrue(contrastRatio(Tokens.day.signalText, Tokens.day.bg) >= 4.5)
    }
}
