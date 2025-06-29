package pl.edu.pja.kdudek.diaryapp.ui.view

import android.widget.Toast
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.net.toUri
import androidx.navigation.NavHostController
import kotlinx.coroutines.launch
import pl.edu.pja.kdudek.diaryapp.R
import pl.edu.pja.kdudek.diaryapp.domain.model.DiaryEntry
import pl.edu.pja.kdudek.diaryapp.ui.state.DiaryEditState
import pl.edu.pja.kdudek.diaryapp.ui.theme.DiaryAppTheme
import pl.edu.pja.kdudek.diaryapp.ui.viewmodel.DiaryEditViewModel
import pl.edu.pja.kdudek.diaryapp.util.encodeForRoute

@Composable
fun DiaryEditScreen(
    navController: NavHostController,
    editViewModel: DiaryEditViewModel,
    entryId: String,
    onEntrySavedOrDeleted: () -> Unit
) {
    val state by editViewModel.state.collectAsState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    LaunchedEffect(entryId) {
        editViewModel.loadEntry(entryId)
    }

    LaunchedEffect(state) {
        if (state is DiaryEditState.Data && (state as DiaryEditState.Data).errorMessage != null) {
            val msgRes = (state as DiaryEditState.Data).errorMessage!!
            Toast.makeText(context, context.getString(msgRes), Toast.LENGTH_LONG)
                .show()
        }
    }

    when (state) {
        is DiaryEditState.Data -> {
            val entry = (state as DiaryEditState.Data).entry
            var title by remember { mutableStateOf(entry.title) }
            var content by remember { mutableStateOf(entry.content) }
            var photoUri by rememberSaveable(entry.id) { mutableStateOf(entry.photoUri) }

            LaunchedEffect(navController) {
                navController.currentBackStackEntryFlow.collect { entry ->
                    entry.savedStateHandle.get<String>("photoUri")?.let { uri ->
                        photoUri = uri
                        entry.savedStateHandle.remove<String>("photoUri")
                    }
                }
            }
            DiaryEntryEditForm(
                initialTitle = title,
                initialContent = content,
                initialAudioUri = entry.audioUri,
                photoUri = photoUri,
                submitButtonText = stringResource(id = R.string.save),
                onSubmit = { newTitle, newContent, newAudioUri, _ ->
                    scope.launch {
                        editViewModel.saveEntry(
                            updatedTitle = newTitle,
                            updatedContent = newContent,
                            updatedAudioUri = newAudioUri,
                            updatedPhotoUri = photoUri
                        )
                        onEntrySavedOrDeleted()
                    }
                },
                onDelete = {
                    scope.launch {
                        editViewModel.deleteEntry()
                        onEntrySavedOrDeleted()
                    }
                },
                latitude = entry.latitude,
                longitude = entry.longitude,
                onPhotoClick = {
                    val route = photoUri?.let {
                        "/entries/photoEdit?uri=${it.toUri().encodeForRoute()}"
                    } ?: "/entries/photoEdit"
                    navController.navigate(route)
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
    initialAudioUri: String?,
    photoUri: String?,
    submitButtonText: String,
    onSubmit: (String, String, String?, String?) -> Unit,
    onDelete: () -> Unit,
    onPhotoClick: () -> Unit,
    latitude: Double? = null,
    longitude: Double? = null
) {
    DiaryEntryForm(
        initialTitle = initialTitle,
        initialContent = initialContent,
        initialAudioUri = initialAudioUri,
        photoUri = photoUri,
        submitButtonText = submitButtonText,
        onSubmit = onSubmit,
        extraButtons = {
            Button(
                onClick = { onDelete() },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text(stringResource(id = R.string.delete))
            }
        },
        latitude = latitude,
        longitude = longitude,
        isEdit = true,
        onPhotoClick = onPhotoClick
    )
}

@Preview(showBackground = true)
@Composable
fun DiaryEditScreenPreview() {
    val sampleEntry = DiaryEntry(
        id = "42",
        title = "Sample Entry",
        content = "This is an example diary entry.",
        audioUri = "dummy_audio_uri",
        photoUri = null
    )
    DiaryAppTheme {
        DiaryEntryEditForm(
            initialTitle = sampleEntry.title,
            initialContent = sampleEntry.content,
            initialAudioUri = sampleEntry.audioUri,
            photoUri = sampleEntry.photoUri,
            submitButtonText = stringResource(id = R.string.save),
            onSubmit = { _, _, _, _ -> },
            onDelete = {},
            latitude = sampleEntry.latitude,
            longitude = sampleEntry.longitude,
            onPhotoClick = { },
        )
    }
}
