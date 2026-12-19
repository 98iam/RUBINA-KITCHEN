package com.rubinakitchen.kitchen

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.rubinakitchen.network.RubinaApiClient
import com.rubinakitchen.network.SessionStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Foreground location service so live delivery GPS keeps streaming to customers
 * even while the driver navigates inside Google Maps or locks the screen.
 */
class DriverLocationService : Service() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var api: RubinaApiClient
    private lateinit var fused: FusedLocationProviderClient
    private var locationCallback: LocationCallback? = null
    private var currentOrderId: String? = null

    override fun onCreate() {
        super.onCreate()
        api = RubinaApiClient(SessionStore(applicationContext))
        fused = LocationServices.getFusedLocationProviderClient(applicationContext)
        ensureNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }

        val orderId = intent?.getStringExtra(EXTRA_ORDER_ID)?.takeIf { it.isNotBlank() }
        if (orderId == null || !hasLocationPermission()) {
            stopSelf()
            return START_NOT_STICKY
        }

        val notif = buildNotification()
        val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
        } else {
            0
        }
        runCatching {
            ServiceCompat.startForeground(this, NOTIF_ID, notif, fgsType)
        }.onFailure {
            stopSelf()
            return START_NOT_STICKY
        }

        currentOrderId = orderId
        _activeOrderId.value = orderId
        startLocationUpdates(orderId)
        return START_NOT_STICKY
    }

    @SuppressLint("MissingPermission")
    private fun startLocationUpdates(orderId: String) {
        locationCallback?.let { fused.removeLocationUpdates(it) }

        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 4_000L)
            .setMinUpdateIntervalMillis(3_000L)
            .setMinUpdateDistanceMeters(0f)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                val activeId = currentOrderId ?: return
                serviceScope.launch {
                    runCatching {
                        api.pushDriverLocation(activeId, loc.latitude, loc.longitude, 12)
                    }
                }
            }
        }
        locationCallback = callback
        runCatching {
            fused.requestLocationUpdates(request, callback, Looper.getMainLooper())
        }.onFailure {
            stopSelf()
        }
    }

    private fun hasLocationPermission(): Boolean {
        val fine = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        return fine || coarse
    }

    private fun ensureNotificationChannel() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Live delivery location",
            NotificationManager.IMPORTANCE_LOW,
        ).apply {
            description = "Shown while sharing your live GPS with a customer during delivery."
            setShowBadge(false)
        }
        nm.createNotificationChannel(channel)
    }

    private fun buildNotification() = NotificationCompat.Builder(this, CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_menu_mylocation)
        .setContentTitle("Sharing live delivery location")
        .setContentText("Customers can track your arrival while you navigate.")
        .setOngoing(true)
        .setOnlyAlertOnce(true)
        .setCategory(NotificationCompat.CATEGORY_SERVICE)
        .setContentIntent(
            PendingIntent.getActivity(
                this,
                0,
                Intent(this, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            ),
        )
        .addAction(
            android.R.drawable.ic_menu_close_clear_cancel,
            "Stop",
            PendingIntent.getService(
                this,
                1,
                Intent(this, DriverLocationService::class.java).setAction(ACTION_STOP),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            ),
        )
        .build()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        locationCallback?.let { fused.removeLocationUpdates(it) }
        locationCallback = null
        currentOrderId = null
        _activeOrderId.value = null
        serviceScope.cancel()
        runCatching { api.client.close() }
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL_ID = "driver_gps"
        private const val NOTIF_ID = 4201
        private const val EXTRA_ORDER_ID = "order_id"
        private const val ACTION_STOP = "com.rubinakitchen.kitchen.STOP_DRIVER_GPS"

        private val _activeOrderId = MutableStateFlow<String?>(null)
        val activeOrderId: StateFlow<String?> = _activeOrderId.asStateFlow()

        fun start(context: Context, orderId: String) {
            val intent = Intent(context, DriverLocationService::class.java).apply {
                putExtra(EXTRA_ORDER_ID, orderId)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, DriverLocationService::class.java).setAction(ACTION_STOP)
            runCatching { context.startService(intent) }
        }
    }
}
