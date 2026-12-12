package app.tailender.spike

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.realtime.RealtimeChannel
import io.github.jan.supabase.realtime.broadcast
import io.github.jan.supabase.realtime.broadcastFlow
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.realtime
import io.github.jan.supabase.realtime.track
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
data class ProbePosition(val riderId: String, val lat: Double, val lng: Double, val sentAtMillis: Long)

@Serializable
private data class PresenceState(val riderId: String)

/** S1 risk test: one broadcast channel per ride, event "pos", presence keyed by rider id. */
class RealtimeProbe(private val client: SupabaseClient) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var channel: RealtimeChannel? = null
    private var jobs = emptyList<Job>()

    private val _incoming = MutableSharedFlow<ProbePosition>(extraBufferCapacity = 64)
    val incoming: Flow<ProbePosition> = _incoming.asSharedFlow()

    private val _peers = MutableStateFlow(emptySet<String>())
    val peers: StateFlow<Set<String>> = _peers.asStateFlow()

    private val _status = MutableStateFlow("not joined")
    val status: StateFlow<String> = _status.asStateFlow()

    suspend fun join(rideId: String, riderId: String) {
        leave()
        if (client.auth.currentSessionOrNull() == null) client.auth.signInAnonymously()
        val ch = client.channel("ride:$rideId") {
            presence { key = riderId }
        }
        // Flows must be set up before subscribe, or early messages are missed.
        jobs = listOf(
            ch.broadcastFlow<ProbePosition>("pos").onEach { _incoming.emit(it) }.launchIn(scope),
            ch.presenceChangeFlow().onEach { change ->
                _peers.value = _peers.value - change.leaves.keys + change.joins.keys
            }.launchIn(scope),
            ch.status.onEach { st ->
                _status.value = st.name.lowercase()
                // supabase-kt rejoins after a reconnect but doesn't re-send presence, so track on every SUBSCRIBED.
                if (st == RealtimeChannel.Status.SUBSCRIBED) runCatching { ch.track(PresenceState(riderId)) }
                else _peers.value = emptySet()
            }.launchIn(scope),
        )
        channel = ch
        ch.subscribe(blockUntilSubscribed = true)
    }

    suspend fun send(p: ProbePosition) {
        channel?.broadcast("pos", p)
    }

    suspend fun leave() {
        jobs.forEach { it.cancel() }
        jobs = emptyList()
        channel?.let { client.realtime.removeChannel(it) }
        channel = null
        _peers.value = emptySet()
        _status.value = "not joined"
    }

    // Callback wrappers so SwiftUI can observe without a Flow bridge.
    fun watchIncoming(onEach: (ProbePosition) -> Unit): Closeable = watch(incoming, onEach)
    fun watchPeers(onEach: (Set<String>) -> Unit): Closeable = watch(peers, onEach)
    fun watchStatus(onEach: (String) -> Unit): Closeable = watch(status, onEach)

    private fun <T> watch(flow: Flow<T>, onEach: (T) -> Unit): Closeable {
        val job = scope.launch { flow.collect { onEach(it) } }
        return Closeable { job.cancel() }
    }

    /** Fire-and-forget versions for Swift, which can't easily await Kotlin suspend calls with errors. */
    fun joinAsync(rideId: String, riderId: String, onError: (String) -> Unit) {
        scope.launch { runCatching { join(rideId, riderId) }.onFailure { onError(it.message ?: it.toString()) } }
    }

    fun sendAsync(p: ProbePosition) {
        scope.launch { runCatching { send(p) } }
    }

    fun leaveAsync() {
        scope.launch { leave() }
    }
}

fun interface Closeable {
    fun close()
}

fun nowMillis(): Long = kotlin.time.Clock.System.now().toEpochMilliseconds()
