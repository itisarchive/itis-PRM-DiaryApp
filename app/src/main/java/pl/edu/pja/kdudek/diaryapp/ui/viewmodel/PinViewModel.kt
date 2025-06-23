package pl.edu.pja.kdudek.diaryapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import pl.edu.pja.kdudek.diaryapp.data.PinRepository
import javax.inject.Inject

@HiltViewModel
class PinViewModel @Inject constructor(
    private val pinRepository: PinRepository
) : ViewModel() {

    enum class PinMode { ENTER, CREATE, CONFIRM }

    data class PinUiState(
        val mode: PinMode, val enteredPin: String = "", val errorMessage: String? = null
    )

    private val _uiState = MutableStateFlow(
        if (pinRepository.isPinSet()) {
            PinUiState(mode = PinMode.ENTER)
        } else {
            PinUiState(mode = PinMode.CREATE)
        }
    )
    val uiState: StateFlow<PinUiState> = _uiState

    private var newPinBuffer: String? = null
    private var isAuthenticated: Boolean = false

    companion object {
        internal const val PIN_LENGTH = 4
    }

    fun onDigitEntered(digit: Char) {
        val currentState = _uiState.value
        if (currentState.enteredPin.length < PIN_LENGTH) {
            val newPin = currentState.enteredPin + digit
            _uiState.value = currentState.copy(enteredPin = newPin)
            if (newPin.length == PIN_LENGTH) {
                when (currentState.mode) {
                    PinMode.ENTER -> checkPin(newPin)
                    PinMode.CREATE -> {
                        newPinBuffer = newPin
                        _uiState.value = PinUiState(mode = PinMode.CONFIRM, enteredPin = "")
                    }

                    PinMode.CONFIRM -> confirmNewPin(newPin)
                }
            }
        }
    }

    fun onDelete() {
        val currentState = _uiState.value
        if (currentState.enteredPin.isNotEmpty()) {
            _uiState.value = currentState.copy(enteredPin = currentState.enteredPin.dropLast(1))
        }
    }

    private fun checkPin(entered: String) {
        if (pinRepository.verifyPin(entered)) {
            isAuthenticated = true
            _uiState.value = PinUiState(
                mode = PinMode.ENTER, enteredPin = ""
            )
        } else {
            _uiState.value = PinUiState(
                mode = PinMode.ENTER,
                enteredPin = "",
                errorMessage = "Niepoprawny PIN. Spróbuj ponownie."
            )
        }
    }

    private fun confirmNewPin(entered: String) {
        if (newPinBuffer != null && newPinBuffer == entered) {
            pinRepository.savePin(entered)
            isAuthenticated = true
            _uiState.value = PinUiState(mode = PinMode.ENTER, enteredPin = "")
        } else {
            newPinBuffer = null
            _uiState.value = PinUiState(
                mode = PinMode.CREATE,
                enteredPin = "",
                errorMessage = "PIN-y nie pasują. Ustaw PIN ponownie."
            )
        }
    }

    fun isUnlocked(): Boolean {
        return isAuthenticated
    }

    fun lockSession() {
        if (pinRepository.isPinSet()) {
            isAuthenticated = false
            _uiState.value = PinUiState(
                mode = PinMode.ENTER,
                enteredPin = ""
            )
        }
    }
}
