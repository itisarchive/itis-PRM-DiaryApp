package pl.edu.pja.kdudek.diaryapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import pl.edu.pja.kdudek.diaryapp.data.DiaryRepository
import pl.edu.pja.kdudek.diaryapp.domain.model.DiaryEntry
import pl.edu.pja.kdudek.diaryapp.ui.state.DiaryAddState
import javax.inject.Inject

@HiltViewModel
class DiaryAddViewModel @Inject constructor(
    private val repository: DiaryRepository
) : ViewModel() {

    private val _state = MutableStateFlow<DiaryAddState>(DiaryAddState.Idle)
    val state: StateFlow<DiaryAddState> = _state.asStateFlow()

    fun resetState() {
        _state.value = DiaryAddState.Idle
    }

    fun addEntry(title: String, content: String) {
        _state.value = DiaryAddState.Loading
        viewModelScope.launch {
            val newEntry = DiaryEntry(
                title = title,
                content = content,
            )
            try {
                repository.addEntry(newEntry)
            } catch (_: Exception) {
                // TODO: Handle error (e.g., show a Toast or set an error state)
            }
        }
    }
}
