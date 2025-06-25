package pl.edu.pja.kdudek.diaryapp.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.edu.pja.kdudek.diaryapp.R
import pl.edu.pja.kdudek.diaryapp.ui.state.PinMode
import pl.edu.pja.kdudek.diaryapp.ui.state.PinState
import pl.edu.pja.kdudek.diaryapp.ui.theme.DiaryAppTheme
import pl.edu.pja.kdudek.diaryapp.ui.viewmodel.PinViewModel

@Composable
fun PinLockScreen(
    viewModel: PinViewModel,
    onUnlock: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.mode) {
        if (viewModel.isUnlocked()) {
            onUnlock()
        }
    }

    PinPad(
        state = state,
        onDigitClick = { viewModel.onDigitEntered(it) },
        onDelete = { viewModel.onDelete() }
    )
}

@Composable
fun PinPad(
    state: PinState,
    onDigitClick: (String) -> Unit,
    onDelete: () -> Unit
) {
    val titleText = when (state.mode) {
        PinMode.ENTER -> stringResource(id = R.string.pin_enter)
        PinMode.CREATE -> stringResource(id = R.string.pin_create)
        PinMode.CONFIRM -> stringResource(id = R.string.pin_confirm)
        PinMode.UNLOCKED -> stringResource(id = R.string.pin_unlocked)
    }

    if (state.mode == PinMode.UNLOCKED) {
        LoadingView()
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 40.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = titleText,
                style = MaterialTheme.typography.headlineMedium
            )
            if (state.errorMessage != null) {
                Text(
                    text = stringResource(id = state.errorMessage),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(top = 24.dp, bottom = 32.dp)
            ) {
                val pinLength = state.enteredPin.length
                for (i in 1..PinViewModel.PIN_LENGTH) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(
                                if (i <= pinLength) {
                                    MaterialTheme.colorScheme.onBackground
                                } else {
                                    MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)
                                }
                            )
                    )
                }
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(40.dp)) {
                    (1..3).forEach {
                        PinKey(it.toString(), onClick = { onDigitClick(it.toString()) })
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(40.dp)) {
                    (4..6).forEach {
                        PinKey(it.toString(), onClick = { onDigitClick(it.toString()) })
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(40.dp)) {
                    (7..9).forEach {
                        PinKey(it.toString(), onClick = { onDigitClick(it.toString()) })
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(40.dp)) {
                    Box(modifier = Modifier.size(64.dp))
                    PinKey("0", onClick = { onDigitClick("0") })
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                            .clickable { onDelete() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                            contentDescription = stringResource(id = R.string.pin_delete_desc),
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun PinKey(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PinKeyPreview() {
    DiaryAppTheme {
        PinKey(label = "1", onClick = {})
    }
}

@Preview(showBackground = true)
@Composable
fun PinPadPreview() {
    DiaryAppTheme {
        PinPad(
            state = PinState(
                mode = PinMode.ENTER,
                enteredPin = "XX",
            ),
            onDigitClick = {},
            onDelete = {}
        )
    }
}
