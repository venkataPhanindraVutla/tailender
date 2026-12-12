package app.tailender.theme

import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

/** Local minutes after midnight. */
data class SunTimes(val sunriseMinutes: Int, val sunsetMinutes: Int)

private fun Double.rad() = this * PI / 180
private fun Double.deg() = this * 180 / PI
private fun Double.mod(m: Double) = ((this % m) + m) % m

/** NOAA sunrise equation (zenith 90.833°), accurate to a minute or two. */
fun sunTimes(lat: Double, lng: Double, year: Int, month: Int, day: Int, utcOffsetMinutes: Int): SunTimes {
    val n1 = floor(275.0 * month / 9)
    val n2 = floor((month + 9) / 12.0)
    val n3 = 1 + floor((year - 4 * floor(year / 4.0) + 2) / 3)
    val dayOfYear = n1 - n2 * n3 + day - 30
    val lngHour = lng / 15

    fun at(rising: Boolean): Int {
        val t = dayOfYear + ((if (rising) 6 else 18) - lngHour) / 24
        val m = 0.9856 * t - 3.289
        val l = (m + 1.916 * sin(m.rad()) + 0.020 * sin((2 * m).rad()) + 282.634).mod(360.0)
        var ra = atan(0.91764 * tan(l.rad())).deg().mod(360.0)
        ra += floor(l / 90) * 90 - floor(ra / 90) * 90
        ra /= 15
        val sinDec = 0.39782 * sin(l.rad())
        val cosDec = cos(kotlin.math.asin(sinDec))
        val cosH = ((cos(90.833.rad()) - sinDec * sin(lat.rad())) / (cosDec * cos(lat.rad()))).coerceIn(-1.0, 1.0)
        val h = (if (rising) 360 - acos(cosH).deg() else acos(cosH).deg()) / 15
        val localT = h + ra - 0.06571 * t - 6.622
        val ut = (localT - lngHour).mod(24.0)
        return ((ut * 60 + utcOffsetMinutes).mod(1440.0)).toInt()
    }
    return SunTimes(at(true), at(false))
}
