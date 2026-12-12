package app.tailender.maps

data class LatLng(val lat: Double, val lng: Double)

/** Google encoded polyline format, precision 1e5. */
fun decodePolyline(encoded: String): List<LatLng> {
    val out = mutableListOf<LatLng>()
    var i = 0
    var lat = 0
    var lng = 0
    fun next(): Int {
        var result = 0
        var shift = 0
        var b: Int
        do {
            b = encoded[i++].code - 63
            result = result or ((b and 0x1f) shl shift)
            shift += 5
        } while (b >= 0x20)
        return if (result and 1 != 0) (result shr 1).inv() else result shr 1
    }
    while (i < encoded.length) {
        lat += next()
        lng += next()
        out += LatLng(lat / 1e5, lng / 1e5)
    }
    return out
}
