package pl.edu.pja.kdudek.diaryapp.ui.state

import androidx.compose.runtime.Stable
import pl.edu.pja.kdudek.diaryapp.domain.model.DiaryEntry
import androidx.annotation.StringRes

sealed interface DiaryListState {
    object Loading : DiaryListState

    @Stable
    data class Data(
        val entries: List<DiaryEntry>,
        @StringRes val errorMessage: Int? = null
    ) : DiaryListState
}
