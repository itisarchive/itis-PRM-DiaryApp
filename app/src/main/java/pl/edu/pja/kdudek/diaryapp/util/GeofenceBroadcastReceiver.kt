package pl.edu.pja.kdudek.diaryapp.util

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent

class GeofenceBroadcastReceiver : BroadcastReceiver() {

    @SuppressLint("MissingPermission")
    override fun onReceive(context: Context, intent: Intent) {
        val event = GeofencingEvent.fromIntent(intent) ?: return
        if (event.hasError()) return

        event.triggeringGeofences?.forEach { geofence ->
            val id = geofence.requestId        // = entry.id
            when (event.geofenceTransition) {
                Geofence.GEOFENCE_TRANSITION_ENTER,
                Geofence.GEOFENCE_TRANSITION_DWELL -> {
                    val title = intent.getStringExtra("title") ?: "Diary"
                    NotificationHelper.showGeofence(context, id, title)
                }

                Geofence.GEOFENCE_TRANSITION_EXIT -> {
                    NotificationHelper.cancelGeofence(context, id)
                }
            }
        }
    }
}
