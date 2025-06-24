package pl.edu.pja.kdudek.diaryapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import pl.edu.pja.kdudek.diaryapp.data.DiaryRepository
import pl.edu.pja.kdudek.diaryapp.domain.model.DiaryEntry
import pl.edu.pja.kdudek.diaryapp.ui.state.DiaryEditState
import javax.inject.Inject

@HiltViewModel
class DiaryEditViewModel @Inject constructor(
    private val repository: DiaryRepository
) : ViewModel() {

    private val _state = MutableStateFlow<DiaryEditState>(DiaryEditState.Loading)
    val state: StateFlow<DiaryEditState> = _state

    fun loadEntry(entryId: String) {
        _state.value = DiaryEditState.Loading
        viewModelScope.launch {
            try {
                val entry = repository.getEntry(entryId)
                if (entry != null) {
                    _state.update { DiaryEditState.Data(entry) }
                } else {
                    throw Exception("Entry not found")
                }
            } catch (_: Exception) {
                _state.update {
                    DiaryEditState.Data(
                        entry = DiaryEntry(
                            id = entryId,
                            title = "",
                            content = ""
                        ),
                        errorMessage = "Failed to load entry. Please try again."
                    )
                }
            }
        }
    }

    fun saveEntry(updatedTitle: String, updatedContent: String, updatedAudioUri: String?) {
        _state.value = DiaryEditState.Loading
        viewModelScope.launch {
            val current = (_state.value as? DiaryEditState.Data)?.entry ?: return@launch
            try {
                val updatedEntry = current.copy(
                    title = updatedTitle,
                    content = updatedContent,
                    date = System.currentTimeMillis(),
                    audioUri = updatedAudioUri
                )
                repository.updateEntry(updatedEntry)
            } catch (_: Exception) {
                _state.update {
                    DiaryEditState.Data(
                        entry = current,
                        errorMessage = "Failed to save entry. Please try again."
                    )
                }
            }
        }
    }

    fun deleteEntry() {
        viewModelScope.launch {
            val currentId = (_state.value as? DiaryEditState.Data)?.entry?.id ?: return@launch
            try {
                repository.deleteEntry(currentId)
            } catch (_: Exception) {
                _state.update {
                    DiaryEditState.Data(
                        entry = (_state.value as DiaryEditState.Data).entry,
                        errorMessage = "Failed to delete entry. Please try again."
                    )
                }
            }
        }
    }
}
