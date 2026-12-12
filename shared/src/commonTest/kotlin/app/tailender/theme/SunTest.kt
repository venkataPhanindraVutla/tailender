package app.tailender.theme

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertTrue

class SunTest {
    @Test
    fun hyderabadMidsummer() {
        val s = sunTimes(17.385, 78.4867, 2026, 6, 21, 330)
        assertTrue(abs(s.sunriseMinutes - (5 * 60 + 42)) <= 3, "sunrise ${s.sunriseMinutes}")
        assertTrue(abs(s.sunsetMinutes - (18 * 60 + 52)) <= 3, "sunset ${s.sunsetMinutes}")
    }
}
