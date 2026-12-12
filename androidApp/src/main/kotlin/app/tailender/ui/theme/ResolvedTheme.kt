package app.tailender.ui.theme

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import app.tailender.theme.Theme
import app.tailender.theme.ThemeSetting
import app.tailender.theme.resolveTheme
import app.tailender.theme.sunTimes
import kotlinx.coroutines.delay
import java.time.ZonedDateTime

/** Re-resolves every minute and on resume, so Automatic flips at sunset while the app is open. Never asks for location. */
@Composable
fun rememberResolvedTheme(setting: ThemeSetting): Theme {
    val context = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(Unit) { tick++; onPauseOrDispose {} }
    LaunchedEffect(Unit) {
        while (true) { delay(60_000 - System.currentTimeMillis() % 60_000); tick++ }
    }
    return remember(setting, tick) {
        val now = ZonedDateTime.now()
        val sun = lastKnownLocation(context)?.let {
            sunTimes(it.latitude, it.longitude, now.year, now.monthValue, now.dayOfMonth, now.offset.totalSeconds / 60)
        }
        resolveTheme(setting, now.hour * 60 + now.minute, sun)
    }
}

private fun lastKnownLocation(context: Context): Location? {
    val granted = listOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION)
        .any { context.checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }
    if (!granted) return null
    val lm = context.getSystemService(LocationManager::class.java) ?: return null
    return try {
        lm.getProviders(true).mapNotNull { lm.getLastKnownLocation(it) }.maxByOrNull { it.time }
    } catch (_: SecurityException) {
        null
    }
}
