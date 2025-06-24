package pl.edu.pja.kdudek.diaryapp.ui.view

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.coroutines.launch
import pl.edu.pja.kdudek.diaryapp.ui.state.DiaryAddMode
import pl.edu.pja.kdudek.diaryapp.ui.theme.DiaryAppTheme
import pl.edu.pja.kdudek.diaryapp.ui.viewmodel.DiaryAddViewModel
import pl.edu.pja.kdudek.diaryapp.util.getGeoLocation

@Composable
fun DiaryAddScreen(
    addViewModel: DiaryAddViewModel,
    onEntryAdded: () -> Unit
) {
    val state by addViewModel.state.collectAsState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        addViewModel.resetState()
    }

    LaunchedEffect(state.errorMessage) {
        if (state.errorMessage != null) {
            Toast.makeText(context, state.errorMessage, Toast.LENGTH_LONG).show()
        }
    }

    when (state.mode) {
        DiaryAddMode.Idle -> {
            DiaryAddForm(
                onSubmit = { title, content, audioUri ->
                    scope.launch {
                        val latLng = getGeoLocation(context)
                        val lat = latLng?.latitude ?: 0.0
                        val lon = latLng?.longitude ?: 0.0
                        addViewModel.addEntry(title, content, audioUri, lat, lon)
                        onEntryAdded()
                    }
                }
            )
        }

        DiaryAddMode.Loading -> {
            LoadingView()
        }
    }
}

@Composable
private fun DiaryAddForm(
    onSubmit: (String, String, String?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var audioUri by remember { mutableStateOf<String?>(null) }

    DiaryEntryForm(
        initialTitle = title,
        initialContent = content,
        submitButtonText = "Add",
        onSubmit = { newTitle, newContent, newAudioUri ->
            title = newTitle
            content = newContent
            audioUri = newAudioUri
            onSubmit(title, content, audioUri)
        }
    )
}

@Preview(showBackground = true)
@Composable
fun DiaryAddScreenPreview() {
    DiaryAppTheme {
        DiaryAddForm(
            onSubmit = { _, _, _ -> }
        )
    }
}
