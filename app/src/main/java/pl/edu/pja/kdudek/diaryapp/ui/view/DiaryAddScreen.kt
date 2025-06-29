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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.net.toUri
import androidx.navigation.NavHostController
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.launch
import pl.edu.pja.kdudek.diaryapp.R
import pl.edu.pja.kdudek.diaryapp.ui.state.DiaryAddMode
import pl.edu.pja.kdudek.diaryapp.ui.theme.DiaryAppTheme
import pl.edu.pja.kdudek.diaryapp.ui.viewmodel.DiaryAddViewModel
import pl.edu.pja.kdudek.diaryapp.util.encodeForRoute
import pl.edu.pja.kdudek.diaryapp.util.getGeoLocation

@Composable

fun DiaryAddScreen(
    navController: NavHostController,
    addViewModel: DiaryAddViewModel,
    onEntryAdded: () -> Unit
) {
    val state by addViewModel.state.collectAsState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var currentLocation by remember { mutableStateOf<LatLng?>(null) }
    var photoUri by rememberSaveable { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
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

    LaunchedEffect(navController) {
        navController.currentBackStackEntryFlow.collect { entry ->
            entry.savedStateHandle
                .get<String>("photoUri")
                ?.let { uri ->
                    photoUri = uri
                    entry.savedStateHandle.remove<String>("photoUri")
                }
        }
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
                photoUri = photoUri,
                onSubmit = { title, content, audio, photo ->
                    scope.launch {
                        addViewModel.addEntry(
                            title = title,
                            content = content,
                            audioUri = audio,
                            photoUri = photo,
                            latitude = currentLocation?.latitude,
                            longitude = currentLocation?.longitude
                        )
                        onEntryAdded()
                    }
                },
                onPhotoClick = {
                    val route = photoUri?.let {
                        "/entries/photoEdit?uri=${it.toUri().encodeForRoute()}"
                    } ?: "/entries/photoEdit"
                    navController.navigate(route)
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
    photoUri: String?,
    onSubmit: (String, String, String?, String?) -> Unit,
    onPhotoClick: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var audioUri by remember { mutableStateOf<String?>(null) }

    DiaryEntryForm(
        initialTitle = title,
        initialContent = content,
        photoUri = photoUri,
        submitButtonText = stringResource(id = R.string.add),
        onSubmit = { newTitle, newContent, newAudioUri, _ ->
            title = newTitle
            content = newContent
            audioUri = newAudioUri
            onSubmit(title, content, audioUri, photoUri)
        },
        onPhotoClick = { onPhotoClick() },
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
            photoUri = null,
            onSubmit = { _, _, _, _ -> },
            onPhotoClick = { }
        )
    }
}
