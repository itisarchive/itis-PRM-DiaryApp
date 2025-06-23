package pl.edu.pja.kdudek.diaryapp.ui.view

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
import pl.edu.pja.kdudek.diaryapp.ui.state.DiaryAddState
import pl.edu.pja.kdudek.diaryapp.ui.theme.DiaryAppTheme
import pl.edu.pja.kdudek.diaryapp.ui.viewmodel.DiaryAddViewModel

@Composable
fun DiaryAddScreen(
    addViewModel: DiaryAddViewModel,
    onEntryAdded: () -> Unit
) {
    val state by addViewModel.state.collectAsState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        addViewModel.resetState()
    }

    when (state) {
        DiaryAddState.Idle -> {
            DiaryAddForm(
                onSubmit = { title, content ->
                    scope.launch {
                        addViewModel.addEntry(title, content)
                        onEntryAdded()
                    }
                }
            )
        }

        DiaryAddState.Loading -> {
            LoadingView()
        }
    }
}

@Composable
private fun DiaryAddForm(
    onSubmit: (String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }

    DiaryEntryForm(
        initialTitle = title,
        initialContent = content,
        submitButtonText = "Add",
        onSubmit = { newTitle, newContent ->
            title = newTitle
            content = newContent
            onSubmit(title, content)
        }
    )
}

@Preview(showBackground = true)
@Composable
fun DiaryAddScreenPreview() {
    DiaryAppTheme {
        DiaryAddForm(
            onSubmit = { _, _ -> }
        )
    }
}
