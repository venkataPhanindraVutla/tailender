package app.tailender

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.tailender.spike.LocationSpikeScreen
import app.tailender.spike.MapSpikeScreen
import app.tailender.spike.RealtimeSession
import app.tailender.spike.RealtimeSpikeScreen
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Column(
                    Modifier.fillMaxSize().safeDrawingPadding().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("Tailender", style = MaterialTheme.typography.headlineMedium)
                    Text("Risk tests · ${platformName()}")
                    var tab by remember { mutableStateOf(0) }
                    val scope = rememberCoroutineScope()
                    val realtime = remember { RealtimeSession(scope) }
                    TabRow(selectedTabIndex = tab) {
                        listOf("Live", "Location", "Map").forEachIndexed { i, t ->
                            Tab(selected = tab == i, onClick = { tab = i }, text = { Text(t) })
                        }
                    }
                    when (tab) {
                        0 -> RealtimeSpikeScreen(realtime)
                        1 -> LocationSpikeScreen()
                        else -> MapSpikeScreen()
                    }
                }
            }
        }
    }
}
