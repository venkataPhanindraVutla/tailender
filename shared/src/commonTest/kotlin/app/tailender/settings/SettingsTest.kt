package app.tailender.settings

import app.tailender.fakes.MapStore
import app.tailender.theme.ThemeSetting
import kotlin.test.Test
import kotlin.test.assertEquals

class SettingsTest {
    @Test
    fun defaults() {
        val store = MapStore()
        val s = Settings(store)
        assertEquals(ThemeSetting.AUTOMATIC, s.themeSetting.value)
        assertEquals(false, s.glanceMode.value)
        assertEquals(true, s.voiceInEarphones.value)
        assertEquals("en", s.voiceLanguage.value)

        s.setThemeSetting(ThemeSetting.NIGHT); s.setGlanceMode(true); s.setVoiceLanguage("hi")
        val again = Settings(store)
        assertEquals(ThemeSetting.NIGHT, again.themeSetting.value)
        assertEquals(true, again.glanceMode.value)
        assertEquals("hi", again.voiceLanguage.value)
    }
}
