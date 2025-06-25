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
import pl.edu.pja.kdudek.diaryapp.domain.model.DiaryEntry
import pl.edu.pja.kdudek.diaryapp.ui.state.DiaryEditState
import javax.inject.Inject

@HiltViewModel
class DiaryEditViewModel @Inject constructor(
    private val repository: DiaryRepository
) : ViewModel() {

    private companion object {
        const val TAG = "DiaryEditViewModel"
    }

    private val _state = MutableStateFlow<DiaryEditState>(DiaryEditState.Loading)
    val state: StateFlow<DiaryEditState> = _state.asStateFlow()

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
            } catch (e: Exception) {
                LogHelper.e(TAG, "Failed to load diary entry", e)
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

    suspend fun saveEntry(updatedTitle: String, updatedContent: String, updatedAudioUri: String?) {
        val current = (_state.value as? DiaryEditState.Data)?.entry ?: return
        _state.value = DiaryEditState.Loading
        try {
            val updatedEntry = current.copy(
                title = updatedTitle,
                content = updatedContent,
                date = System.currentTimeMillis(),
                audioUri = updatedAudioUri
            )
            repository.updateEntry(updatedEntry)
        } catch (e: Exception) {
            LogHelper.e(TAG, "Failed to save diary entry", e)
            _state.update {
                DiaryEditState.Data(
                    entry = current,
                    errorMessage = "Failed to save entry. Please try again."
                )
            }
        }
    }

    suspend fun deleteEntry() {
        val currentId = (_state.value as? DiaryEditState.Data)?.entry?.id ?: return
        try {
            repository.deleteEntry(currentId)
        } catch (e: Exception) {
            LogHelper.e(TAG, "Failed to delete diary entry", e)
            _state.update {
                DiaryEditState.Data(
                    entry = (_state.value as DiaryEditState.Data).entry,
                    errorMessage = "Failed to delete entry. Please try again."
                )
            }
        }
    }
}
