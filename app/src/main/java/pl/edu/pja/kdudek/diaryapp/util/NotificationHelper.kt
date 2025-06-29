package pl.edu.pja.kdudek.diaryapp.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import pl.edu.pja.kdudek.diaryapp.R

object NotificationHelper {

    private const val CHANNEL_ID = "diary_geofence"

    fun ensureChannel(ctx: Context) {
        val ch = NotificationChannel(
            CHANNEL_ID,
            ctx.getString(R.string.geofence_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        )
        NotificationManagerCompat.from(ctx).createNotificationChannel(ch)
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    fun showGeofence(ctx: Context, entryId: String, title: String) {
        ensureChannel(ctx)
        val notif = NotificationCompat.Builder(ctx, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(ctx.getString(R.string.geofence_notification))
            .setAutoCancel(true)
            .setOngoing(true)
            .build()
        NotificationManagerCompat.from(ctx).notify(entryId.hashCode(), notif)
    }

    fun cancelGeofence(ctx: Context, entryId: String) {
        NotificationManagerCompat.from(ctx).cancel(entryId.hashCode())
    }
}
