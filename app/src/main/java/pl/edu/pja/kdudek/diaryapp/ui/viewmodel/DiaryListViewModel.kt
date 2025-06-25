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
import pl.edu.pja.kdudek.diaryapp.ui.state.DiaryListState
import pl.edu.pja.kdudek.diaryapp.R
import javax.inject.Inject

@HiltViewModel
class DiaryListViewModel @Inject constructor(
    private val repository: DiaryRepository
) : ViewModel() {

    private companion object {
        const val TAG = "DiaryListViewModel"
    }

    private val _state = MutableStateFlow<DiaryListState>(DiaryListState.Loading)
    val state: StateFlow<DiaryListState> = _state.asStateFlow()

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
                LogHelper.e(TAG, "Failed to load diary entries", e)
                _state.update {
                    DiaryListState.Data(
                        entries = emptyList(),
                        errorMessage = R.string.error_load_entries
                    )
                }
            }
        }
    }
}
