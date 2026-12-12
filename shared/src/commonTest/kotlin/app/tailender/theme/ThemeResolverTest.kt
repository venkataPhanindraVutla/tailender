package app.tailender.theme

import kotlin.test.Test
import kotlin.test.assertEquals

class ThemeResolverTest {
    @Test
    fun automaticWithoutLocationUsesFixedHours() {
        assertEquals(Theme.NIGHT, resolveTheme(ThemeSetting.AUTOMATIC, 5 * 60 + 59, null))
        assertEquals(Theme.DAY, resolveTheme(ThemeSetting.AUTOMATIC, 6 * 60, null))
        assertEquals(Theme.NIGHT, resolveTheme(ThemeSetting.AUTOMATIC, 18 * 60 + 30, null))
    }

    @Test
    fun flipsAtSunset() {
        val sun = SunTimes(342, 1132)
        assertEquals(Theme.DAY, resolveTheme(ThemeSetting.AUTOMATIC, 1131, sun))
        assertEquals(Theme.NIGHT, resolveTheme(ThemeSetting.AUTOMATIC, 1132, sun))
        assertEquals(Theme.DAY, resolveTheme(ThemeSetting.DAY, 0, null))
    }
}
