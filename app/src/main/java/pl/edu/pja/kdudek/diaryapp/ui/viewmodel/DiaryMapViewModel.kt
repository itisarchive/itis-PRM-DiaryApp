package pl.edu.pja.kdudek.diaryapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import pl.edu.pja.kdudek.diaryapp.util.LogHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pl.edu.pja.kdudek.diaryapp.data.DiaryRepository
import pl.edu.pja.kdudek.diaryapp.ui.state.DiaryMapState
import pl.edu.pja.kdudek.diaryapp.R
import javax.inject.Inject

@HiltViewModel
class DiaryMapViewModel @Inject constructor(
    private val repository: DiaryRepository
) : ViewModel() {

    private companion object {
        const val TAG = "DiaryMapViewModel"
    }

    private val _state = MutableStateFlow<DiaryMapState>(DiaryMapState.Loading)
    val state: StateFlow<DiaryMapState> = _state.asStateFlow()

    fun loadEntries() {
        _state.value = DiaryMapState.Loading
        viewModelScope.launch {
            try {
                val allEntries = repository.getAllEntries()
                val locEntries = allEntries.filter { it.latitude != null && it.longitude != null }
                _state.update { DiaryMapState.Data(locEntries) }
            } catch (e: Exception) {
                LogHelper.e(TAG, "Failed to load map entries", e)
                _state.update {
                    DiaryMapState.Data(
                        entries = emptyList(),
                        errorMessage = R.string.error_load_entries
                    )
                }
            }
        }
    }
}
