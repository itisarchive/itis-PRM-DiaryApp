package pl.edu.pja.kdudek.diaryapp

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import pl.edu.pja.kdudek.diaryapp.util.GeofenceManager
import javax.inject.Inject

@HiltAndroidApp
class DiaryApplication : Application() {
    @Inject
    lateinit var geofenceManager: GeofenceManager
    override fun onCreate() {
        super.onCreate()
        geofenceManager.refreshGeofences()
    }
}
