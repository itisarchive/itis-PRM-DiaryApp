package pl.edu.pja.kdudek.diaryapp.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.tasks.await

suspend fun getGeoLocation(
    context: Context
): LatLng? {
    val finePerm = Manifest.permission.ACCESS_FINE_LOCATION
    val coarsePerm = Manifest.permission.ACCESS_COARSE_LOCATION
    if (ContextCompat.checkSelfPermission(context, finePerm) != PackageManager.PERMISSION_GRANTED) {
        ActivityCompat.requestPermissions(
            context.findActivity(),
            arrayOf(finePerm, coarsePerm),
            1
        )
    }
    if (
        ContextCompat.checkSelfPermission(context, finePerm) == PackageManager.PERMISSION_GRANTED ||
        ContextCompat.checkSelfPermission(context, coarsePerm) == PackageManager.PERMISSION_GRANTED
    ) {
        try {
            val client = LocationServices.getFusedLocationProviderClient(context)
            val location =
                client.lastLocation.await()
            location?.let {
                return LatLng(it.latitude, it.longitude)
            }
        } catch (_: Exception) {
            Toast.makeText(context, "Nie udało się pobrać lokalizacji.", Toast.LENGTH_SHORT).show()
        }
    }
    return null
}
