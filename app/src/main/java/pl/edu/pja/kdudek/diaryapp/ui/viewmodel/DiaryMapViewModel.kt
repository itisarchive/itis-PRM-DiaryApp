package pl.edu.pja.kdudek.diaryapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pl.edu.pja.kdudek.diaryapp.data.DiaryRepository
import pl.edu.pja.kdudek.diaryapp.ui.state.DiaryMapState
import javax.inject.Inject

@HiltViewModel
class DiaryMapViewModel @Inject constructor(
    private val repository: DiaryRepository
) : ViewModel() {

    private val _state = MutableStateFlow<DiaryMapState>(DiaryMapState.Loading)
    val state: StateFlow<DiaryMapState> = _state

    fun loadEntries() {
        _state.value = DiaryMapState.Loading
        viewModelScope.launch {
            try {
                val allEntries = repository.getAllEntries()
                val locEntries = allEntries.filter { it.latitude != null && it.longitude != null }
                _state.update { DiaryMapState.Data(locEntries) }
            } catch (_: Exception) {
                _state.update {
                    DiaryMapState.Data(
                        entries = emptyList(),
                        errorMessage = "Failed to load entries. Please try again."
                    )
                }
            }
        }
    }
}
