package app.tailender.spike

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import app.tailender.track.describe
import app.tailender.track.readTrack
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle

@Composable
fun LocationSpikeScreen() {
    val context = LocalContext.current
    var summary by remember { mutableStateOf("No track yet") }
    var note by remember { mutableStateOf<String?>(null) }
    val permissions = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { granted ->
        if (granted[Manifest.permission.ACCESS_FINE_LOCATION] == true || granted[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            RideLocationService.start(context)
            note = if (granted[Manifest.permission.ACCESS_FINE_LOCATION] == true) null else "Precise location is off: fixes will be coarse"
        } else {
            note = "Location permission denied"
        }
    }

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(lifecycle) {
        // Only while on screen, and off the main thread: this test measures battery.
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            while (true) {
                summary = withContext(Dispatchers.IO) {
                    RideLocationService.latestTrack(context)?.let { f ->
                        f.name + "\n" + readTrack(f.readText()).describe(System.currentTimeMillis())
                    }
                } ?: "No track yet"
                delay(5_000)
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("S2/S3 · Background location and battery")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                permissions.launch(arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.POST_NOTIFICATIONS,
                ))
            }) { Text("Start") }
            OutlinedButton(onClick = { RideLocationService.stop(context) }) { Text("Stop") }
        }
        note?.let { Text(it) }
        Text(summary)
    }
}
