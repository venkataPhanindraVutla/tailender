package app.tailender.maps

import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject

data class RouteResult(val points: List<LatLng>, val distanceMeters: Int, val durationSeconds: Int)

class RoutesException(val status: Int, message: String) : Exception(message)

/** Ktor picks the platform engine (OkHttp on Android, Darwin on iOS). */
fun defaultHttpClient(): HttpClient = HttpClient()

/**
 * Google Routes API, Essentials fields only (keeps us on the cheapest SKU).
 * Keys are app-restricted, so every call carries the app-id header:
 * X-Ios-Bundle-Identifier on iOS, X-Android-Package (+ X-Android-Cert) on Android.
 */
class RoutesClient(
    private val http: HttpClient,
    private val apiKey: String,
    private val appIdHeader: Pair<String, String>,
    private val extraHeaders: Map<String, String> = emptyMap(),
) {
    @Throws(RoutesException::class, kotlin.coroutines.cancellation.CancellationException::class, Exception::class)
    suspend fun computeRoute(origin: LatLng, destination: LatLng, stops: List<LatLng>): RouteResult {
        val body = buildJsonObject {
            putJsonObject("origin") { waypoint(origin) }
            putJsonObject("destination") { waypoint(destination) }
            if (stops.isNotEmpty()) putJsonArray("intermediates") { stops.forEach { add(buildJsonObject { waypoint(it) }) } }
        }
        val response = http.post(URL) {
            header("X-Goog-Api-Key", apiKey)
            header("X-Goog-FieldMask", FIELD_MASK)
            header(appIdHeader.first, appIdHeader.second)
            extraHeaders.forEach { (k, v) -> header(k, v) }
            contentType(ContentType.Application.Json)
            setBody(body.toString())
        }
        val text = response.bodyAsText()
        if (!response.status.isSuccess()) throw RoutesException(response.status.value, text)
        val route = Json.parseToJsonElement(text).jsonObject["routes"]?.jsonArray?.firstOrNull()?.jsonObject
            ?: throw RoutesException(response.status.value, "no route")
        return RouteResult(
            points = decodePolyline(route["polyline"]!!.jsonObject["encodedPolyline"]!!.jsonPrimitive.content),
            distanceMeters = route["distanceMeters"]?.jsonPrimitive?.int ?: 0,
            durationSeconds = route["duration"]?.jsonPrimitive?.content?.removeSuffix("s")?.toIntOrNull() ?: 0,
        )
    }

    private fun kotlinx.serialization.json.JsonObjectBuilder.waypoint(p: LatLng) {
        putJsonObject("location") {
            putJsonObject("latLng") {
                put("latitude", p.lat)
                put("longitude", p.lng)
            }
        }
    }

    companion object {
        const val URL = "https://routes.googleapis.com/directions/v2:computeRoutes"
        const val FIELD_MASK = "routes.polyline.encodedPolyline,routes.distanceMeters,routes.duration"
    }
}
