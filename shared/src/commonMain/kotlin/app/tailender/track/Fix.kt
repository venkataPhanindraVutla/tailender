package app.tailender.track

import kotlinx.serialization.Serializable

/** One location fix as logged by the risk-test apps. */
@Serializable
data class Fix(
    val tMillis: Long,
    val lat: Double,
    val lng: Double,
    val accuracyM: Double,
    val speedMps: Double?,
    val batteryPct: Int,
    val screenOn: Boolean,
)

fun Fix.toCsvLine(): String = listOf(tMillis, lat, lng, accuracyM, speedMps ?: "", batteryPct, screenOn).joinToString(",")

/** Returns null for anything that isn't a fix line, e.g. the "RELAUNCHED" marker. */
fun parseCsvLine(line: String): Fix? {
    val p = line.trim().split(",")
    if (p.size != 7) return null
    return Fix(
        tMillis = p[0].toLongOrNull() ?: return null,
        lat = p[1].toDoubleOrNull() ?: return null,
        lng = p[2].toDoubleOrNull() ?: return null,
        accuracyM = p[3].toDoubleOrNull() ?: return null,
        speedMps = if (p[4].isEmpty()) null else p[4].toDoubleOrNull() ?: return null,
        batteryPct = p[5].toIntOrNull() ?: return null,
        screenOn = p[6].toBooleanStrictOrNull() ?: return null,
    )
}
