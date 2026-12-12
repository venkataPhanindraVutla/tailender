package app.tailender.track

import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

data class TrackSummary(
    val fixCount: Int,
    val durationMs: Long,
    val longestGapMs: Long,
    val gapsOver30s: Int,
    val coarseFixes: Int,
    val batteryPctPerHourScreenOff: Double?,
    val batteryPctPerHourScreenOn: Double?,
    /** Longest gap where the rider covered ground at ≥ 1 m/s: the S2 pass number. Stops don't count. */
    val longestGapWhileMovingMs: Long,
)

private const val COARSE_ACCURACY_M = 100.0
private const val LONG_GAP_MS = 30_000L
private const val HOUR_MS = 3_600_000.0
private const val MOVING_MPS = 1.0

private fun metersBetween(a: Fix, b: Fix): Double {
    val r = 6_371_000.0
    val dLat = (b.lat - a.lat) * PI / 180
    val dLng = (b.lng - a.lng) * PI / 180
    val h = sin(dLat / 2).pow(2) + cos(a.lat * PI / 180) * cos(b.lat * PI / 180) * sin(dLng / 2).pow(2)
    return 2 * r * asin(sqrt(h))
}

fun summarize(fixes: List<Fix>): TrackSummary {
    val track = fixes.distinct().sortedBy { it.tMillis }
    val pairs = track.zipWithNext()
    val gaps = pairs.map { (a, b) -> b.tMillis - a.tMillis }

    // Drain per hour for one screen state, from consecutive pairs that are both in that state.
    fun drain(screenOn: Boolean): Double? {
        val same = pairs.filter { (a, b) -> a.screenOn == screenOn && b.screenOn == screenOn }
        val ms = same.sumOf { (a, b) -> b.tMillis - a.tMillis }
        if (ms == 0L) return null
        return same.sumOf { (a, b) -> a.batteryPct - b.batteryPct } / (ms / HOUR_MS)
    }

    return TrackSummary(
        fixCount = track.size,
        durationMs = if (track.isEmpty()) 0 else track.last().tMillis - track.first().tMillis,
        longestGapMs = gaps.maxOrNull() ?: 0,
        gapsOver30s = gaps.count { it > LONG_GAP_MS },
        coarseFixes = track.count { it.accuracyM > COARSE_ACCURACY_M },
        batteryPctPerHourScreenOff = drain(false),
        batteryPctPerHourScreenOn = drain(true),
        longestGapWhileMovingMs = pairs
            .filter { (a, b) -> b.tMillis > a.tMillis && metersBetween(a, b) / ((b.tMillis - a.tMillis) / 1000.0) >= MOVING_MPS }
            .maxOfOrNull { (a, b) -> b.tMillis - a.tMillis } ?: 0,
    )
}
