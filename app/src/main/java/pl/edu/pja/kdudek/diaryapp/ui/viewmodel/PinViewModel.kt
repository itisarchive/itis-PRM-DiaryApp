package pl.edu.pja.kdudek.diaryapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import pl.edu.pja.kdudek.diaryapp.data.PinRepository
import pl.edu.pja.kdudek.diaryapp.ui.state.PinMode
import pl.edu.pja.kdudek.diaryapp.ui.state.PinState
import pl.edu.pja.kdudek.diaryapp.R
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
            _uiState.value = PinState(
                mode = PinMode.UNLOCKED,
                enteredPin = "XXXX"
            )
        } else {
            _uiState.value = PinState(
                mode = PinMode.ENTER,
                errorMessage = R.string.error_invalid_pin
            )
        }
    }

    private fun confirmNewPin(entered: String) {
        if (newPinBuffer != null && newPinBuffer == entered) {
            pinRepository.savePin(entered)
            _uiState.value = PinState(
                mode = PinMode.UNLOCKED,
                enteredPin = "XXXX"
            )
        } else {
            newPinBuffer = null
            _uiState.value = PinState(
                mode = PinMode.CREATE,
                errorMessage = R.string.error_pin_mismatch
            )
        }
    }

    fun isUnlocked(): Boolean {
        return _uiState.value.mode == PinMode.UNLOCKED
    }

    fun lockSession() {
        if (pinRepository.isPinSet()) {
            _uiState.value = PinState(mode = PinMode.ENTER)
        }
    }
}
