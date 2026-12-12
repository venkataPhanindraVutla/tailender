package app.tailender.maps

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PolylineCodecTest {
    @Test
    fun decodesGoogleReferenceExample() {
        val expected = listOf(LatLng(38.5, -120.2), LatLng(40.7, -120.95), LatLng(43.252, -126.453))
        val actual = decodePolyline("_p~iF~ps|U_ulLnnqC_mqNvxq`@")
        assertEquals(expected.size, actual.size)
        expected.zip(actual).forEach { (e, a) ->
            assertTrue(abs(e.lat - a.lat) < 1e-5 && abs(e.lng - a.lng) < 1e-5, "$e vs $a")
        }
    }

    @Test
    fun emptyString() {
        assertEquals(emptyList(), decodePolyline(""))
    }
}
