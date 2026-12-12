package app.tailender.maps

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.client.request.HttpRequestData
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class RoutesClientTest {
    private val hyd = LatLng(17.385, 78.4867)
    private val srisailam = LatLng(16.0726, 78.8687)
    private val stop = LatLng(16.5, 78.6)

    @Test
    fun sendsEssentialsFieldMaskAndParses() = runTest {
        var seen: HttpRequestData? = null
        var body = ""
        val engine = MockEngine { req ->
            seen = req
            body = req.body.toByteArray().decodeToString()
            respond(
                """{"routes":[{"distanceMeters":212000,"duration":"14400s","polyline":{"encodedPolyline":"_p~iF~ps|U_ulLnnqC_mqNvxq`@"}}]}""",
                HttpStatusCode.OK,
                headersOf(HttpHeaders.ContentType, "application/json"),
            )
        }
        val client = RoutesClient(HttpClient(engine), "KEY", "X-Ios-Bundle-Identifier" to "app.tailender")

        val r = client.computeRoute(hyd, srisailam, listOf(stop))

        val req = seen!!
        assertEquals("https://routes.googleapis.com/directions/v2:computeRoutes", req.url.toString())
        assertEquals("routes.polyline.encodedPolyline,routes.distanceMeters,routes.duration", req.headers["X-Goog-FieldMask"])
        assertEquals("KEY", req.headers["X-Goog-Api-Key"])
        assertEquals("app.tailender", req.headers["X-Ios-Bundle-Identifier"])
        assertTrue("17.385" in body && "78.4867" in body, body)
        assertTrue("16.0726" in body && "78.8687" in body, body)
        assertTrue("\"intermediates\"" in body && "16.5" in body, body)
        assertEquals(3, r.points.size)
        assertEquals(212000, r.distanceMeters)
        assertEquals(14400, r.durationSeconds)
    }

    @Test
    fun httpErrorThrows() = runTest {
        val engine = MockEngine { respond("""{"error":{"message":"denied"}}""", HttpStatusCode.Forbidden) }
        val client = RoutesClient(HttpClient(engine), "KEY", "X-Ios-Bundle-Identifier" to "app.tailender")
        val e = assertFailsWith<RoutesException> { client.computeRoute(hyd, srisailam, emptyList()) }
        assertEquals(403, e.status)
    }
}
