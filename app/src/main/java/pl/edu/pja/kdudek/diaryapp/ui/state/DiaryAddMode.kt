package pl.edu.pja.kdudek.diaryapp.ui.state

sealed interface DiaryAddMode {
    object Loading : DiaryAddMode
    object Idle : DiaryAddMode
}

data class DiaryAddState(
    val mode: DiaryAddMode = DiaryAddMode.Idle,
    val errorMessage: String? = null
)
