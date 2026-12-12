package app.tailender

import android.app.Application
import android.content.Context
import app.tailender.account.SessionGate
import app.tailender.account.SupabaseAccountRepository
import app.tailender.backend.createSupabase
import app.tailender.club.SupabaseClubRepository
import app.tailender.data.PrefsKeyValueStore
import app.tailender.settings.Settings
import kotlinx.coroutines.MainScope

class TailenderApplication : Application() {
    val graph by lazy { AppGraph(this) }
}

/** The app's long-lived objects, made once per process. */
class AppGraph(context: Context) {
    val scope = MainScope()
    val store = PrefsKeyValueStore(context)
    val settings = Settings(store)
    private val supabase = createSupabase(
        BuildConfig.SUPABASE_URL.ifBlank { "https://example.invalid" }, // keys live in local.properties
        BuildConfig.SUPABASE_ANON_KEY.ifBlank { "none" },
    )
    val accounts = SupabaseAccountRepository(supabase, scope)
    val clubs = SupabaseClubRepository(supabase)
    val gate = SessionGate(accounts, store, scope)
}

val Context.graph: AppGraph get() = (applicationContext as TailenderApplication).graph
