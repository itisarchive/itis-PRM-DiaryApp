package pl.edu.pja.kdudek.diaryapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import pl.edu.pja.kdudek.diaryapp.R
import pl.edu.pja.kdudek.diaryapp.data.DiaryRepository
import pl.edu.pja.kdudek.diaryapp.domain.model.DiaryEntry
import pl.edu.pja.kdudek.diaryapp.ui.state.DiaryAddMode
import pl.edu.pja.kdudek.diaryapp.ui.state.DiaryAddMode.Idle
import pl.edu.pja.kdudek.diaryapp.ui.state.DiaryAddState
import pl.edu.pja.kdudek.diaryapp.util.GeofenceManager
import pl.edu.pja.kdudek.diaryapp.util.LogHelper
import javax.inject.Inject

@HiltViewModel
class DiaryAddViewModel @Inject constructor(
    private val repository: DiaryRepository,
    private val geofenceManager: GeofenceManager
) : ViewModel() {


    private val _state = MutableStateFlow(DiaryAddState(mode = Idle))
    val state: StateFlow<DiaryAddState> = _state.asStateFlow()

    fun resetState() {
        _state.value = DiaryAddState(mode = Idle)
    }

    suspend fun addEntry(
        title: String,
        content: String,
        audioUri: String? = null,
        photoUri: String? = null,
        latitude: Double? = null,
        longitude: Double? = null
    ) {
        _state.value = DiaryAddState(mode = DiaryAddMode.Loading)
        val newEntry = DiaryEntry(
            title = title,
            content = content,
            longitude = longitude,
            audioUri = audioUri,
            latitude = latitude,
            photoUri = photoUri
        )
        try {
            repository.addEntry(newEntry)
            _state.value = DiaryAddState(mode = Idle)
        } catch (e: Exception) {
            LogHelper.e(javaClass.simpleName, "Failed to add diary entry", e)
            _state.update {
                DiaryAddState(
                    mode = Idle,
                    errorMessage = R.string.error_add_entry
                )
            }
        }
        geofenceManager.refreshGeofences()
    }
}
