package pl.edu.pja.kdudek.diaryapp.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.tasks.await
import pl.edu.pja.kdudek.diaryapp.R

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

    if (fineGranted || coarseGranted) {
        try {
            val client = LocationServices.getFusedLocationProviderClient(context)
            val location =
                client.lastLocation.await()
            location?.let {
                return LatLng(it.latitude, it.longitude)
            }
        } catch (_: Exception) {
            Toast.makeText(context, context.getString(R.string.error_location), Toast.LENGTH_SHORT).show()
        }
    }
    return null
}
