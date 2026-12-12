package app.tailender.spike

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.tailender.BuildConfig

@Composable
fun RealtimeSpikeScreen(session: RealtimeSession) {
    var rideId by rememberSaveable { mutableStateOf("test-ride") }
    val peers by session.probe.peers.collectAsState()
    val status by session.probe.status.collectAsState()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("S1 · Live updates · me: ${session.riderId}")
        if (BuildConfig.SUPABASE_URL.isEmpty()) Text("Add SUPABASE_URL and SUPABASE_ANON_KEY to local.properties")
        OutlinedTextField(rideId, { rideId = it }, label = { Text("Ride id") }, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = { session.join(rideId) }) { Text("Join") }
            Text("Send every 5 s")
            Switch(session.sending, { session.sendEvery5s(it) })
        }
        Text("Status: $status")
        session.error?.let { Text("Error: $it") }
        Text("Peers: ${peers.sorted().joinToString()}")
        Text("Median delay (all messages): ${session.median?.let { "$it ms" } ?: "–"}")
        LazyColumn {
            items(session.recent) { Text("${it.from}  ${it.delayMs} ms") }
        }
    }
}
