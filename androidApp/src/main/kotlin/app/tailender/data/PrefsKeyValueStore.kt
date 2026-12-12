package app.tailender.data

import android.content.Context
import app.tailender.settings.KeyValueStore

/** Small synchronous settings store; DataStore is async-only and these values are tiny. */
class PrefsKeyValueStore(context: Context) : KeyValueStore {
    private val prefs = context.getSharedPreferences("tailender", Context.MODE_PRIVATE)
    override fun get(key: String): String? = prefs.getString(key, null)
    override fun put(key: String, value: String) = prefs.edit().putString(key, value).apply()
    override fun remove(key: String) = prefs.edit().remove(key).apply()
}
