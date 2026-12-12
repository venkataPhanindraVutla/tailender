package app.tailender.spike

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.tailender.platformName
import app.tailender.ui.theme.T

/** The M0 risk tests, reachable from Profile in debug builds only. */
@Composable
fun RiskTestsScreen() {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Risk tests · ${platformName()}", style = T.type.section)
        var tab by remember { mutableIntStateOf(0) }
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
