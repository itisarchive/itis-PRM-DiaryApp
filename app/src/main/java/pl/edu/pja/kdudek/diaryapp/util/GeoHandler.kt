package pl.edu.pja.kdudek.diaryapp.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Looper
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.suspendCancellableCoroutine
import pl.edu.pja.kdudek.diaryapp.R
import kotlin.coroutines.resume

@SuppressLint("MissingPermission")
suspend fun getGeoLocation(
    context: Context,
    permissionLauncher: ActivityResultLauncher<Array<String>>? = null
): LatLng? {
    val finePerm = Manifest.permission.ACCESS_FINE_LOCATION
    val coarsePerm = Manifest.permission.ACCESS_COARSE_LOCATION
    val fineGranted =
        ContextCompat.checkSelfPermission(context, finePerm) == PackageManager.PERMISSION_GRANTED
    val coarseGranted =
        ContextCompat.checkSelfPermission(context, coarsePerm) == PackageManager.PERMISSION_GRANTED

    if (!fineGranted && !coarseGranted) {
        permissionLauncher?.launch(arrayOf(finePerm, coarsePerm))
        return null
    }

    try {
        val client = LocationServices.getFusedLocationProviderClient(context)
        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3000)
            .setMaxUpdates(1)
            .build()

        val location = suspendCancellableCoroutine { continuation ->
            val callback = object : LocationCallback() {
                override fun onLocationResult(result: LocationResult) {
                    client.removeLocationUpdates(this)
                    if (continuation.isActive) continuation.resume(result.lastLocation)
                }
            }

            client.requestLocationUpdates(
                locationRequest,
                callback,
                Looper.getMainLooper()
            )

            continuation.invokeOnCancellation {
                client.removeLocationUpdates(callback)
            }
        }

        location?.let {
            return LatLng(it.latitude, it.longitude)
        }
    } catch (_: Exception) {
        Toast.makeText(context, context.getString(R.string.error_location), Toast.LENGTH_SHORT)
            .show()
    }

    return null
}
