package pl.edu.pja.kdudek.diaryapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pl.edu.pja.kdudek.diaryapp.data.DiaryRepository
import pl.edu.pja.kdudek.diaryapp.ui.state.DiaryListState
import javax.inject.Inject

@HiltViewModel
class DiaryListViewModel @Inject constructor(
    private val repository: DiaryRepository
) : ViewModel() {

    private val _state = MutableStateFlow<DiaryListState>(DiaryListState.Loading)
    val state: StateFlow<DiaryListState> = _state

    init {
        loadEntries()
    }

    fun loadEntries() {
        _state.value = DiaryListState.Loading
        viewModelScope.launch {
            try {
                val entries = repository.getAllEntries()
                _state.update { DiaryListState.Data(entries) }
            } catch (e: Exception) {
                // TODO: Handle errors (e.g., set an Error state or retry)
                _state.update { DiaryListState.Data(emptyList()) } 
            }
        }
    }
}