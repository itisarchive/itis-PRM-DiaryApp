package pl.edu.pja.kdudek.diaryapp.ui.state

import androidx.compose.runtime.Stable
import pl.edu.pja.kdudek.diaryapp.domain.model.DiaryEntry

sealed interface DiaryMapState {
    object Loading : DiaryMapState

    @Stable
    data class Data(
        val entries: List<DiaryEntry>
    ) : DiaryMapState

    // Optionally: object Error : DiaryMapState
}