package pl.edu.pja.kdudek.diaryapp.ui.state

import androidx.compose.runtime.Stable
import pl.edu.pja.kdudek.diaryapp.domain.model.DiaryEntry

sealed interface DiaryListState {
    object Loading : DiaryListState

    @Stable
    data class Data(
        val entries: List<DiaryEntry>
    ) : DiaryListState

    // Optionally, we could add: object Error : DiaryListState
}
