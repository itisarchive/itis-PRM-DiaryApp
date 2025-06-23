package pl.edu.pja.kdudek.diaryapp.ui.view

import android.annotation.SuppressLint
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pl.edu.pja.kdudek.diaryapp.ui.state.PinState
import pl.edu.pja.kdudek.diaryapp.ui.theme.DiaryAppTheme
import pl.edu.pja.kdudek.diaryapp.ui.viewmodel.PinViewModel

@Composable
fun PinLockScreen(
    pinViewModel: PinViewModel,
    onUnlock: () -> Unit
) {
    val state by pinViewModel.state.collectAsState()
    var pinInput by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(
            text = "Enter PIN code",
            style = MaterialTheme.typography.titleMedium
        )
        OutlinedTextField(
            value = pinInput,
            onValueChange = { newValue ->
                if (newValue.length <= 4) {
                    pinInput = newValue
                }
                if (state is PinState.IncorrectPin) {
                    pinViewModel.resetState()
                }
            },
            label = { Text("PIN") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 8.dp)
        )
        if (state is PinState.IncorrectPin) {
            Text(
                text = "Incorrect PIN, try again.",
                color = MaterialTheme.colorScheme.error
            )
        }
        Button(
            onClick = {
                val success = pinViewModel.submitPin(pinInput)
                if (success) {
                    onUnlock()
                } else {
                    pinInput = ""
                }
            },
            enabled = pinInput.length == 4,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text("Unlock")
        }
    }
}

@SuppressLint("ViewModelConstructorInComposable")
@Preview(showBackground = true)
@Composable
fun PinLockScreenPreview() {
    DiaryAppTheme {
        PinLockScreen(pinViewModel = PinViewModel()) { }
    }
}
