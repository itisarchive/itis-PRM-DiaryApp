package pl.edu.pja.kdudek.diaryapp.ui.state

import androidx.annotation.StringRes

sealed interface DiaryAddMode {
    object Loading : DiaryAddMode
    object Idle : DiaryAddMode
}

data class DiaryAddState(
    val mode: DiaryAddMode = DiaryAddMode.Idle,
    @StringRes val errorMessage: Int? = null
)
