package app.tailender.track

const val RELAUNCHED_MARKER = "RELAUNCHED"

/** Written when tracking ends normally. A track with no STOPPED line at its end was killed. */
const val STOPPED_MARKER = "STOPPED"

data class TrackRead(val summary: TrackSummary, val relaunches: Int, val stops: Int, val lastFixMillis: Long?)

/** Reads a track CSV: fix lines are summarized, "RELAUNCHED,<millis>" lines are counted, anything else is skipped. */
fun readTrack(csv: String): TrackRead {
    val lines = csv.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
    val fixes = lines.mapNotNull(::parseCsvLine)
    return TrackRead(
        summary = summarize(fixes),
        relaunches = lines.count { it.startsWith(RELAUNCHED_MARKER) },
        stops = lines.count { it.startsWith(STOPPED_MARKER) },
        lastFixMillis = fixes.maxOfOrNull { it.tMillis },
    )
}

/** [nowMillis] shows how stale the last fix is, so a killed app is visible. */
fun TrackRead.describe(nowMillis: Long): String {
    val s = summary
    fun rate(v: Double?) = v?.let { ((it * 10).toLong() / 10.0).toString() + " %/h" } ?: "–"
    return listOf(
        "fixes ${s.fixCount} over ${s.durationMs / 60_000} min",
        "last fix ${lastFixMillis?.let { "${(nowMillis - it) / 60_000} min ago" } ?: "–"} · stops: $stops",
        "longest gap ${s.longestGapMs / 1000} s · while moving ${s.longestGapWhileMovingMs / 1000} s",
        "gaps > 30 s: ${s.gapsOver30s} · coarse (> 100 m): ${s.coarseFixes} · relaunches: $relaunches",
        "battery screen off ${rate(s.batteryPctPerHourScreenOff)} · on ${rate(s.batteryPctPerHourScreenOn)}",
    ).joinToString("\n")
}
