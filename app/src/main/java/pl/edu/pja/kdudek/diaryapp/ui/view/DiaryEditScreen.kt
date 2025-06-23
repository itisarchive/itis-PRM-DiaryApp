package pl.edu.pja.kdudek.diaryapp.ui.view

import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.coroutines.launch
import pl.edu.pja.kdudek.diaryapp.domain.model.DiaryEntry
import pl.edu.pja.kdudek.diaryapp.ui.state.DiaryEditState
import pl.edu.pja.kdudek.diaryapp.ui.theme.DiaryAppTheme
import pl.edu.pja.kdudek.diaryapp.ui.viewmodel.DiaryEditViewModel

@Composable
fun DiaryEditScreen(
    editViewModel: DiaryEditViewModel,
    entryId: String,
    onEntrySavedOrDeleted: () -> Unit
) {
    val state by editViewModel.state.collectAsState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(entryId) {
        editViewModel.loadEntry(entryId)
    }

    when (state) {
        is DiaryEditState.Data -> {
            val entry = (state as DiaryEditState.Data).entry
            var title by remember { mutableStateOf(entry.title) }
            var content by remember { mutableStateOf(entry.content) }
            DiaryEntryEditForm(
                initialTitle = title,
                initialContent = content,
                submitButtonText = "Save",
                onSubmit = { newTitle, newContent ->
                    scope.launch {
                        editViewModel.saveEntry(newTitle, newContent)
                        onEntrySavedOrDeleted()
                    }
                },
                onDelete = {
                    scope.launch {
                        editViewModel.deleteEntry()
                        onEntrySavedOrDeleted()
                    }
                }
            )
        }

        DiaryEditState.Loading -> {
            LoadingView()
        }
    }
}

@Composable
fun DiaryEntryEditForm(
    initialTitle: String,
    initialContent: String,
    submitButtonText: String,
    onSubmit: (String, String) -> Unit,
    onDelete: () -> Unit
) {
    DiaryEntryForm(
        initialTitle = initialTitle,
        initialContent = initialContent,
        submitButtonText = submitButtonText,
        onSubmit = onSubmit
    ) {
        Button(
            onClick = { onDelete() },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error
            )
        ) {
            Text("Delete")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DiaryEditScreenPreview() {
    val sampleEntry = DiaryEntry(
        id = "42",
        title = "Sample Entry",
        content = "This is an example diary entry.",
        photoUri = null
    )
    DiaryAppTheme {
        DiaryEntryEditForm(
            initialTitle = sampleEntry.title,
            initialContent = sampleEntry.content,
            submitButtonText = "Save",
            onSubmit = { _, _ -> },
            onDelete = {}
        )
    }
}
