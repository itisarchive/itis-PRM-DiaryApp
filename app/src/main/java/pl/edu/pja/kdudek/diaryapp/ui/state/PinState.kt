package pl.edu.pja.kdudek.diaryapp.ui.state

import androidx.annotation.StringRes

data class PinState(
    val mode: PinMode = PinMode.ENTER,
    val enteredPin: String = "",
    @StringRes val errorMessage: Int? = null
)

sealed interface PinMode {
    object ENTER : PinMode
    object CREATE : PinMode
    object CONFIRM : PinMode
    object UNLOCKED : PinMode
}
