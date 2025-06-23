package pl.edu.pja.kdudek.diaryapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import pl.edu.pja.kdudek.diaryapp.ui.state.PinState
import javax.inject.Inject

@HiltViewModel
class PinViewModel @Inject constructor() : ViewModel() {

    private val correctPin = "1234"  // TODO: Securely fetch/store the actual PIN (e.g., from EncryptedSharedPrefs)
    
    private val _state = MutableStateFlow<PinState>(PinState.EnterPin)
    val state: StateFlow<PinState> = _state

    fun resetState() {
        _state.value = PinState.EnterPin
    }

    fun submitPin(enteredPin: String): Boolean {
        return if (enteredPin == correctPin) {
            // Correct PIN -> remain in EnterPin state (or navigate away)
            true
        } else {
            // Incorrect PIN -> update state to show error
            _state.update { PinState.IncorrectPin }
            false
        }
    }
}