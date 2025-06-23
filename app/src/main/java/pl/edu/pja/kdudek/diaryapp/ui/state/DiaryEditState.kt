package pl.edu.pja.kdudek.diaryapp.ui.state

import androidx.compose.runtime.Stable
import pl.edu.pja.kdudek.diaryapp.domain.model.DiaryEntry

sealed interface DiaryEditState {
    object Loading : DiaryEditState

    @Stable
    data class Data(
        val entry: DiaryEntry
    ) : DiaryEditState

    // Could add: object Error : DiaryEditState (e.g., if load or save fails)
}