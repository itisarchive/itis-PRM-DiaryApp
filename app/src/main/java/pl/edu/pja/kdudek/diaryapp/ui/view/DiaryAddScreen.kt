package pl.edu.pja.kdudek.diaryapp.ui.view

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.google.android.gms.maps.model.LatLng
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import kotlinx.coroutines.launch
import pl.edu.pja.kdudek.diaryapp.ui.state.DiaryAddMode
import pl.edu.pja.kdudek.diaryapp.ui.theme.DiaryAppTheme
import pl.edu.pja.kdudek.diaryapp.ui.viewmodel.DiaryAddViewModel
import pl.edu.pja.kdudek.diaryapp.util.getGeoLocation
import pl.edu.pja.kdudek.diaryapp.R

@Composable
fun DiaryAddScreen(
    addViewModel: DiaryAddViewModel,
    onEntryAdded: () -> Unit
) {
    val state by addViewModel.state.collectAsState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var currentLocation by remember { mutableStateOf<LatLng?>(null) }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val granted = permissions.values.any { it }
            if (granted) {
                scope.launch {
                    currentLocation = getGeoLocation(context)
                }
            }
        }

    LaunchedEffect(Unit) {
        addViewModel.resetState()
        currentLocation = getGeoLocation(context, permissionLauncher)
    }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let { msgRes ->
            Toast.makeText(context, context.getString(msgRes), Toast.LENGTH_LONG).show()
        }
    }

    when (state.mode) {
        DiaryAddMode.Idle -> {
            DiaryAddForm(
                latitude = currentLocation?.latitude,
                longitude = currentLocation?.longitude,
                onSubmit = { title, content, audioUri ->
                    scope.launch {
                        addViewModel.addEntry(
                            title,
                            content,
                            audioUri,
                            currentLocation?.latitude,
                            currentLocation?.longitude
                        )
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
    latitude: Double?,
    longitude: Double?,
    onSubmit: (String, String, String?) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var audioUri by remember { mutableStateOf<String?>(null) }

    DiaryEntryForm(
        initialTitle = title,
        initialContent = content,
        submitButtonText = stringResource(id = R.string.add),
        onSubmit = { newTitle, newContent, newAudioUri ->
            title = newTitle
            content = newContent
            audioUri = newAudioUri
            onSubmit(title, content, audioUri)
        },
        latitude = latitude,
        longitude = longitude
    )
}

@Preview(showBackground = true)
@Composable
fun DiaryAddScreenPreview() {
    DiaryAppTheme {
        DiaryAddForm(
            latitude = 52.0,
            longitude = 21.0,
            onSubmit = { _, _, _ -> }
        )
    }
}
