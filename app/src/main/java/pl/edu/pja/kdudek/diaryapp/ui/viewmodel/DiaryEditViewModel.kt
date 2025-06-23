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
                    // Entry not found, handle gracefully (could set an Error state and navigate up)
                    _state.update { DiaryEditState.Data(DiaryEntry(id = entryId, title = "", content = "")) }
                }
            } catch (e: Exception) {
                // TODO: Handle errors (e.g., set Error state)
                _state.update { DiaryEditState.Data(DiaryEntry(id = entryId, title = "", content = "")) }
            }
        }
    }

    fun saveEntry(updatedTitle: String, updatedContent: String) {
        // Optionally show a loading state while saving
        _state.value = DiaryEditState.Loading
        viewModelScope.launch {
            val current = (_state.value as? DiaryEditState.Data)?.entry
            if (current != null) {
                try {
                    val updatedEntry = current.copy(title = updatedTitle, content = updatedContent, date = System.currentTimeMillis())
                    repository.updateEntry(updatedEntry)
                    // On success, navigate back (UI will handle the navigation)
                } catch (e: Exception) {
                    // TODO: handle save error (perhaps revert to Data state with old entry)
                    _state.update { DiaryEditState.Data(current) }
                }
            }
        }
    }

    fun deleteEntry() {
        viewModelScope.launch {
            val currentId = (_state.value as? DiaryEditState.Data)?.entry?.id ?: return@launch
            try {
                repository.deleteEntry(currentId)
                // On success, UI will navigate away (e.g., back to list)
            } catch (e: Exception) {
                // TODO: handle delete error (e.g., show message)
            }
        }
    }
}