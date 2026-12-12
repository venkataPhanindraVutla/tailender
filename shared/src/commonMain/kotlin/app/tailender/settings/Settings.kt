package app.tailender.settings

import app.tailender.theme.ThemeSetting
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface KeyValueStore {
    fun get(key: String): String?
    fun put(key: String, value: String)
    fun remove(key: String)
}

class Settings(private val store: KeyValueStore) {
    private val _theme = MutableStateFlow(store.get(THEME)?.let { runCatching { ThemeSetting.valueOf(it) }.getOrNull() } ?: ThemeSetting.AUTOMATIC)
    private val _glance = MutableStateFlow(store.get(GLANCE)?.toBooleanStrictOrNull() ?: false)
    private val _voice = MutableStateFlow(store.get(VOICE)?.toBooleanStrictOrNull() ?: true)
    private val _language = MutableStateFlow(store.get(LANGUAGE) ?: "en")

    val themeSetting: StateFlow<ThemeSetting> = _theme.asStateFlow()
    val glanceMode: StateFlow<Boolean> = _glance.asStateFlow()
    val voiceInEarphones: StateFlow<Boolean> = _voice.asStateFlow()
    val voiceLanguage: StateFlow<String> = _language.asStateFlow()

    fun setThemeSetting(v: ThemeSetting) { store.put(THEME, v.name); _theme.value = v }
    fun setGlanceMode(v: Boolean) { store.put(GLANCE, v.toString()); _glance.value = v }
    fun setVoiceInEarphones(v: Boolean) { store.put(VOICE, v.toString()); _voice.value = v }
    fun setVoiceLanguage(v: String) { store.put(LANGUAGE, v); _language.value = v }

    private companion object {
        const val THEME = "settings.theme"
        const val GLANCE = "settings.glance"
        const val VOICE = "settings.voice"
        const val LANGUAGE = "settings.voiceLanguage"
    }
}
