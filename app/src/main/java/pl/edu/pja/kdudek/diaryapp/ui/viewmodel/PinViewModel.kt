package pl.edu.pja.kdudek.diaryapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import pl.edu.pja.kdudek.diaryapp.data.PinRepository
import pl.edu.pja.kdudek.diaryapp.ui.state.PinMode
import pl.edu.pja.kdudek.diaryapp.ui.state.PinState
import javax.inject.Inject

@HiltViewModel
class PinViewModel @Inject constructor(
    private val pinRepository: PinRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        if (pinRepository.isPinSet()) {
            PinState(mode = PinMode.ENTER)
        } else {
            PinState(mode = PinMode.CREATE)
        }
    )
    val uiState: StateFlow<PinState> = _uiState.asStateFlow()

    private var newPinBuffer: String? = null
    private var isAuthenticated: Boolean = false

    companion object {
        internal const val PIN_LENGTH = 4
    }

    fun onDigitEntered(digit: String) {
        val currentState = _uiState.value
        if (currentState.enteredPin.length < PIN_LENGTH) {
            val newPin = currentState.enteredPin + digit
            _uiState.value = currentState.copy(enteredPin = newPin)
            if (newPin.length == PIN_LENGTH) {
                when (currentState.mode) {
                    PinMode.ENTER -> checkPin(newPin)
                    PinMode.CREATE -> {
                        newPinBuffer = newPin
                        _uiState.value = PinState(mode = PinMode.CONFIRM)
                    }

                    PinMode.CONFIRM -> confirmNewPin(newPin)
                    PinMode.UNLOCKED -> {}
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
            _uiState.value = PinState(
                mode = PinMode.UNLOCKED, enteredPin = "XXXX"
            )
        } else {
            _uiState.value = PinState(
                mode = PinMode.ENTER,
                errorMessage = "Niepoprawny PIN. Spróbuj ponownie."
            )
        }
    }

    private fun confirmNewPin(entered: String) {
        if (newPinBuffer != null && newPinBuffer == entered) {
            pinRepository.savePin(entered)
            isAuthenticated = true
            _uiState.value = PinState(mode = PinMode.ENTER)
        } else {
            newPinBuffer = null
            _uiState.value = PinState(
                mode = PinMode.CREATE,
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
            _uiState.value = PinState(
                mode = PinMode.ENTER
            )
        }
    }
}
