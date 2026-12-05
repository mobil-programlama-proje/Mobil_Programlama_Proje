package com.example.mobil_programlama_proje.platform

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/** Kullanıcının konumu: yalnızca enlem ve boylam. */
data class UserLocation(val lat: Double, val lon: Double)

/**
 * Telefonun anlık konumunu Google'ın konum servisinden (FusedLocationProviderClient) alır.
 * İzin yoksa ya da konum alınamazsa null döner, uygulama çökmez.
 */
class LocationClient(private val context: Context) {

    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)

    fun hasPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) ==
                PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission") // izin hasPermission() ile kontrol ediliyor
    suspend fun getCurrentLocation(): UserLocation? {
        if (!hasPermission()) return null
        return suspendCancellableCoroutine { continuation ->
            val cancellation = CancellationTokenSource()
            fusedClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cancellation.token)
                .addOnSuccessListener { location ->
                    if (location != null) {
                        continuation.resume(UserLocation(location.latitude, location.longitude))
                    } else {
                        // Anlık konum alınamadı: telefonun bildiği son konumu dene
                        fusedClient.lastLocation
                            .addOnSuccessListener { last ->
                                continuation.resume(last?.let {
                                    UserLocation(
                                        it.latitude,
                                        it.longitude
                                    )
                                })
                            }
                            .addOnFailureListener { continuation.resume(null) }
                    }
                }
                .addOnFailureListener { continuation.resume(null) }
            continuation.invokeOnCancellation { cancellation.cancel() }
        }
    }
}