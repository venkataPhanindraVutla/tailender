package app.tailender.spike

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.BatteryManager
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import app.tailender.track.Fix
import app.tailender.track.STOPPED_MARKER
import app.tailender.track.toCsvLine
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import java.io.File

/** S2/S3 risk test: foreground service, high-accuracy fix every 5 s, one CSV line per fix. */
class RideLocationService : Service() {
    private val client by lazy { LocationServices.getFusedLocationProviderClient(this) }
    private lateinit var file: File

    private val callback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            val battery = getSystemService(BatteryManager::class.java).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
            val screenOn = getSystemService(PowerManager::class.java).isInteractive
            for (l in result.locations) {
                val fix = Fix(l.time, l.latitude, l.longitude, l.accuracy.toDouble(), if (l.hasSpeed()) l.speed.toDouble() else null, battery, screenOn)
                file.appendText(fix.toCsvLine() + "\n") // appendText opens, writes and closes, so each fix is on disk
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CHANNEL, "Ride", NotificationManager.IMPORTANCE_LOW))
        val notification = Notification.Builder(this, CHANNEL)
            .setContentTitle("Test ride · sharing location")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setOngoing(true)
            .build()
        startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION)

        file = File(filesDir, "track-${System.currentTimeMillis()}.csv")
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5_000).build()
        try {
            client.requestLocationUpdates(request, callback, Looper.getMainLooper())
        } catch (e: SecurityException) {
            stopSelf()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        client.removeLocationUpdates(callback)
        // An OEM kill skips onDestroy, so a track without this line was killed.
        if (::file.isInitialized) file.appendText("$STOPPED_MARKER,${System.currentTimeMillis()}\n")
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL = "ride"
        fun start(context: Context) = context.startForegroundService(Intent(context, RideLocationService::class.java))
        fun stop(context: Context) = context.stopService(Intent(context, RideLocationService::class.java))
        fun latestTrack(context: Context): File? =
            context.filesDir.listFiles { f -> f.name.startsWith("track-") }?.maxByOrNull { it.name }
    }
}
