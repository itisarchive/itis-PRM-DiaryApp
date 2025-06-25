package pl.edu.pja.kdudek.diaryapp.ui.state

sealed interface DiaryAddMode {
    object Loading : DiaryAddMode
    object Idle : DiaryAddMode
}

import androidx.annotation.StringRes

data class DiaryAddState(
    val mode: DiaryAddMode = DiaryAddMode.Idle,
    @StringRes val errorMessage: Int? = null
)
