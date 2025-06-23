package pl.edu.pja.kdudek.diaryapp.ui.state

data class PinState(
    val mode: PinMode = PinMode.ENTER,
    val enteredPin: String = "",
    val errorMessage: String? = null
)

sealed interface PinMode {
    object ENTER : PinMode
    object CREATE : PinMode
    object CONFIRM : PinMode
    object UNLOCKED : PinMode
}
