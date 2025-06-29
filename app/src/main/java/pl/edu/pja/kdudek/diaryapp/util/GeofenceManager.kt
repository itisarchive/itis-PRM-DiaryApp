package pl.edu.pja.kdudek.diaryapp.util

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingRequest
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import pl.edu.pja.kdudek.diaryapp.R
import pl.edu.pja.kdudek.diaryapp.data.DiaryRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.min

@Singleton
class GeofenceManager @Inject constructor(
    private val context: Context,
    private val repository: DiaryRepository
) {
    private val geofencingClient: GeofencingClient =
        LocationServices.getGeofencingClient(context)

    private val pi: PendingIntent by lazy {
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
        else PendingIntent.FLAG_UPDATE_CURRENT
        PendingIntent.getBroadcast(
            context,
            42,
            Intent(context, GeofenceBroadcastReceiver::class.java),
            flags
        )
    }

    @SuppressLint("MissingPermission")
    fun refreshGeofences() {
        CoroutineScope(Dispatchers.IO).launch {
            val entries = repository.getAllEntries()
                .filter { it.latitude != null && it.longitude != null }

            geofencingClient.removeGeofences(pi).await()

            val max = min(100, entries.size)
            val geofences = entries.take(max).map { e ->
                Geofence.Builder()
                    .setRequestId(e.id)
                    .setCircularRegion(
                        e.latitude!!,
                        e.longitude!!,
                        1000f
                    )
                    .setExpirationDuration(Geofence.NEVER_EXPIRE)
                    .setLoiteringDelay(10_000)
                    .setTransitionTypes(
                        Geofence.GEOFENCE_TRANSITION_ENTER or
                                Geofence.GEOFENCE_TRANSITION_DWELL or
                                Geofence.GEOFENCE_TRANSITION_EXIT
                    )
                    .build()
            }

            if (geofences.isEmpty()) return@launch

            val req = GeofencingRequest.Builder()
                .apply { setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_ENTER) }
                .addGeofences(geofences)
                .build()

            val intent = Intent(context, GeofenceBroadcastReceiver::class.java).apply {
                putExtra("title", context.getString(R.string.app_name))
            }
            val dynamicPi = PendingIntent.getBroadcast(
                context, 42, intent,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
                else PendingIntent.FLAG_UPDATE_CURRENT
            )

            geofencingClient.addGeofences(req, dynamicPi).await()
        }
    }
}
