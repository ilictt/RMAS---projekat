package com.example.rmas.model.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.location.Location
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import com.example.rmas.MainActivity
import com.example.rmas.R
import com.example.rmas.model.data.KozmetickiSalon
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.firebase.firestore.FirebaseFirestore

class LocationService : Service() {

    private lateinit var locationCallback: LocationCallback
    private lateinit var locationRepository: LocationRepository
    private lateinit var handler: Handler
    private lateinit var runnable: Runnable
    private val firestore = FirebaseFirestore.getInstance()

    companion object {
        private const val NOTIFICATION_ID = 12345
        private const val CHANNEL_ID = "location_service_channel"
        private const val CHECK_INTERVAL_MS = 60 * 1000L
        private const val RADIUS_METERS = 500.0 // 500 metara
    }

    override fun onCreate() {
        super.onCreate()
        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        locationRepository = LocationRepository(fusedLocationClient)
        handler = Handler(mainLooper)

        createLocationCallback()
        createNotificationChannel()
        startForegroundService()
        startLocationUpdates()
        startCheckingNearbySalons()
    }

    private fun startCheckingNearbySalons() {
        runnable = object : Runnable {
            @RequiresApi(Build.VERSION_CODES.O)
            override fun run() {
                checkNearbySalons()
                handler.postDelayed(this, CHECK_INTERVAL_MS)
            }
        }
        handler.post(runnable)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("LocationService", "Service Started")
        startForegroundService()
        startLocationUpdates()
        return START_STICKY //stavila sam za slucaj da se unisti zbog nedostatka memorije
        //Ako sistem ubije servis nakon izvršenja onStartCommand(),
        //servis se ponovo kreira i ponovo se poziva onStartCommand()
    }

    @SuppressLint("ForegroundServiceType")
    private fun startForegroundService() {
        startForeground(NOTIFICATION_ID, createNotification("Pratimo vašu lokaciju"))
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Praćenje lokacije",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Kanal za praćenje lokacije i obaveštenja o kozmetičkim salonima u blizini"
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(content: String): Notification {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

        val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)  //da bi mi se otvorila nova instanca mainact
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Praćenje lokacije")
            .setContentText(content)
            .setSmallIcon(R.drawable.baseline_map_24)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .build()
    }

    private fun createLocationCallback() {
        locationCallback = object : LocationCallback() {
            //locationCallBack je android klasa za primanje azuriranja lok
            //zove se svaki put kad sistem dobije novu lokaciju
            override fun onLocationResult(locationResult: LocationResult) {
                locationResult.lastLocation?.let { location ->
                    locationRepository.updateLocation(location)
                    Log.d("LocationService", "Nova lokacija: ${location.latitude}, ${location.longitude}")
                }
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun checkNearbySalons() {
        locationRepository.location.value?.let { location ->
            val radius = RADIUS_METERS
            val currentLat = location.latitude
            val currentLng = location.longitude

            firestore.collection("salons")
                .get().addOnSuccessListener { documents ->
                    for (document in documents) {
                        val salon = document.toObject(KozmetickiSalon::class.java)
                        val salonLat = salon.location.latitude
                        val salonLng = salon.location.longitude
                        val distance = calculateDistance(currentLat, currentLng, salonLat, salonLng)
                        if (distance <= radius) {
                            sendNearbySalonNotification(salon)
                            break
                        }
                    }
                }.addOnFailureListener { e ->
                    Log.e("LocationService", "Greška pri preuzimanju kozmetičkih salona iz Firebase-a", e)
                }
        }
    }

    private fun calculateDistance(lat1: Double, lng1: Double, lat2: Double, lng2: Double): Double {
        val results = FloatArray(1)
        Location.distanceBetween(lat1, lng1, lat2, lng2, results)
        return results[0].toDouble()
    }

    private fun sendNearbySalonNotification(salon: KozmetickiSalon) {
        val content = "U vašoj blizini se nalazi kozmetički salon: ${salon.name}\n" +
                "Adresa: ${salon.address}"
        Log.d("Nestoo ", "nesto")
        val notification = createNotification(content)
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notification)
    }

    private fun startLocationUpdates() {
        locationRepository.startLocationUpdates(locationCallback)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        locationRepository.stopLocationUpdates(locationCallback)
        handler.removeCallbacks(runnable)
    }
}