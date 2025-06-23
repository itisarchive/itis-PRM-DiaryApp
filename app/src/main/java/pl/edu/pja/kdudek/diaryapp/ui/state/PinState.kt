package pl.edu.pja.kdudek.diaryapp.ui.state

sealed interface PinState {
    object EnterPin : PinState
    object IncorrectPin : PinState
}