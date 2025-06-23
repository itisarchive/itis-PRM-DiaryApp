package pl.edu.pja.kdudek.diaryapp.ui.state

sealed interface DiaryAddState {
    object Loading : DiaryAddState
    object Idle : DiaryAddState
}
