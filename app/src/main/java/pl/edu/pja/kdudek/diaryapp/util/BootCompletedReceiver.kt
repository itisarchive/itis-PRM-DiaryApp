package pl.edu.pja.kdudek.diaryapp.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import pl.edu.pja.kdudek.diaryapp.DiaryApplication

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            (context.applicationContext as? DiaryApplication)?.let {
                it.geofenceManager.refreshGeofences()
            }
        }
    }
}
