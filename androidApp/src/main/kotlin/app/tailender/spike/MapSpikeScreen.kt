package app.tailender.spike

import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import app.tailender.BuildConfig
import app.tailender.maps.MapStyles
import app.tailender.maps.RouteResult
import app.tailender.maps.RoutesClient
import app.tailender.maps.defaultHttpClient
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import kotlinx.coroutines.delay
import java.security.MessageDigest
import app.tailender.maps.LatLng as Point
import com.google.android.gms.maps.model.LatLng as GLatLng

private val riderColors = listOf(0xFF5AA9FF, 0xFFFF8A66, 0xFF3DD9A0, 0xFFB98CFF, 0xFFFF7AB8, 0xFF4FD6E8, 0xFFB8E05A, 0xFFE8C39E).map { Color(it) }
private val HYDERABAD = Point(17.385, 78.4867)
private val SRISAILAM = Point(16.0726, 78.8687)

/** SHA-1 of the signing cert, uppercase hex, as Google's X-Android-Cert header wants it. */
private fun signingSha1(context: Context): String {
    val info = context.packageManager.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
    val cert = info.signingInfo!!.apkContentsSigners.first().toByteArray()
    return MessageDigest.getInstance("SHA-1").digest(cert).joinToString("") { "%02X".format(it) }
}

@Composable
fun MapSpikeScreen() {
    val context = LocalContext.current
    var night by remember { mutableStateOf(true) }
    var route by remember { mutableStateOf<RouteResult?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var tick by remember { mutableIntStateOf(0) }
    val camera = rememberCameraPositionState { position = CameraPosition.fromLatLngZoom(GLatLng(16.75, 78.65), 8f) }

    LaunchedEffect(Unit) {
        if (BuildConfig.MAPS_API_KEY.isEmpty()) { error = "Add MAPS_API_KEY to local.properties"; return@LaunchedEffect }
        val client = RoutesClient(
            defaultHttpClient(), BuildConfig.MAPS_API_KEY,
            "X-Android-Package" to context.packageName,
            mapOf("X-Android-Cert" to signingSha1(context)),
        )
        runCatching { client.computeRoute(HYDERABAD, SRISAILAM, emptyList()) }
            .onSuccess { route = it }
            .onFailure { error = it.message }
    }
    LaunchedEffect(Unit) { while (true) { delay(1_000); tick++ } }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("S4 · Google map · Night")
            Switch(night, { night = it })
        }
        route?.let { Text("${it.distanceMeters / 1000} km · ${it.durationSeconds / 60} min · ${it.points.size} points") }
        error?.let { Text("Error: $it") }
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = camera,
            properties = MapProperties(mapStyleOptions = MapStyleOptions(if (night) MapStyles.NIGHT else MapStyles.DAY)),
        ) {
            val pts = route?.points.orEmpty().map { GLatLng(it.lat, it.lng) }
            if (pts.isNotEmpty()) {
                Polyline(points = pts, color = if (night) Color(0xFFF2F2EE) else Color(0xFF111214), width = 8f)
                riderColors.forEachIndexed { i, color ->
                    // Spread the 8 riders along the route and move each one step per second.
                    val p = pts[(tick + i * pts.size / 10) % pts.size]
                    MarkerComposable(i, color, state = rememberUpdatedMarkerState(p)) {
                        Box(Modifier.size(18.dp).background(color, CircleShape).border(2.dp, Color(0xFF0B0C0E), CircleShape))
                    }
                }
            }
        }
    }
}
