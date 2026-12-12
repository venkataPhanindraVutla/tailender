package app.tailender.spike

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import app.tailender.BuildConfig
import app.tailender.backend.createSupabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

data class Received(val from: String, val delayMs: Long)

/** Lives as long as the activity, so switching tabs doesn't drop the channel or stop sending. */
class RealtimeSession(private val scope: CoroutineScope) {
    val probe = RealtimeProbe(createSupabase(BuildConfig.SUPABASE_URL, BuildConfig.SUPABASE_ANON_KEY))
    val riderId = "android-" + Random.nextInt(1000, 9999)
    val recent = mutableStateListOf<Received>()
    private val allDelays = mutableListOf<Long>()
    var median by mutableStateOf<Long?>(null)
        private set
    var sending by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
    private var sendJob: Job? = null

    init {
        scope.launch {
            probe.incoming.collect { p ->
                val d = nowMillis() - p.sentAtMillis
                allDelays += d // the pass rule is the median over the whole 20 min, not the visible list
                median = medianDelayMs(allDelays)
                recent.add(0, Received(p.riderId, d))
                if (recent.size > 20) recent.removeAt(recent.lastIndex)
            }
        }
    }

    fun join(rideId: String) {
        error = null
        scope.launch { runCatching { probe.join(rideId, riderId) }.onFailure { error = it.message } }
    }

    fun sendEvery5s(on: Boolean) {
        sending = on
        sendJob?.cancel()
        if (on) sendJob = scope.launch {
            while (true) {
                // Offline, broadcast falls back to REST and throws; keep the loop alive.
                runCatching { probe.send(ProbePosition(riderId, 17.385, 78.4867, nowMillis())) }
                delay(5_000)
            }
        }
    }
}
