package pl.edu.pja.kdudek.diaryapp.ui.view

import android.media.MediaPlayer
import android.media.MediaRecorder
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.rememberAsyncImagePainter
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import pl.edu.pja.kdudek.diaryapp.R
import pl.edu.pja.kdudek.diaryapp.ui.theme.DiaryAppTheme

@Composable
internal fun DiaryEntryForm(
    initialTitle: String,
    initialContent: String,
    initialAudioUri: String? = null,
    photoUri: String? = null,
    latitude: Double? = null,
    longitude: Double? = null,
    isEdit: Boolean = false,
    submitButtonText: String,
    onSubmit: (String, String, String?, String?) -> Unit,
    onPhotoClick: () -> Unit,
    extraButtons: @Composable (() -> Unit)? = null
) {
    var title by remember { mutableStateOf(initialTitle) }
    var content by remember { mutableStateOf(initialContent) }
    var audioUri by remember { mutableStateOf(initialAudioUri) }
    var isRecording by remember { mutableStateOf(false) }
    var mediaRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    val displayLocation: LatLng? = if (latitude != null && longitude != null) {
        LatLng(latitude, longitude)
    } else {
        null
    }


    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text(stringResource(id = R.string.title_label)) },
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text(stringResource(id = R.string.content_label)) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )
        Spacer(modifier = Modifier.height(8.dp))
        AudioControls(
            audioUri = audioUri,
            onAudioUriChange = { audioUri = it },
            isRecording = isRecording,
            onIsRecordingChange = { isRecording = it },
            mediaRecorder = mediaRecorder,
            onMediaRecorderChange = { mediaRecorder = it },
            mediaPlayer = mediaPlayer,
            onMediaPlayerChange = { mediaPlayer = it }
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (displayLocation != null) {
            val cameraPositionState = rememberCameraPositionState {
                position = CameraPosition.fromLatLngZoom(displayLocation, 15f)
            }
            GoogleMap(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                cameraPositionState = cameraPositionState,
                uiSettings = MapUiSettings(
                    scrollGesturesEnabled = true,
                    zoomControlsEnabled = false
                )
            ) {
                Marker(
                    state = rememberUpdatedMarkerState(position = displayLocation),
                    title = if (isEdit) stringResource(id = R.string.entry_location_title) else stringResource(
                        id = R.string.your_location
                    )
                )
            }
        } else {
            Text(stringResource(id = R.string.location_unavailable))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clickable { onPhotoClick() },
            contentAlignment = Alignment.Center
        ) {
            if (photoUri == null) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(4.dp)
                        .background(color = androidx.compose.ui.graphics.Color.LightGray),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Camera,
                        contentDescription = stringResource(R.string.add_photo_desc),
                        tint = androidx.compose.ui.graphics.Color.DarkGray,
                        modifier = Modifier.size(50.dp)
                    )
                }
            } else {
                Image(
                    painter = rememberAsyncImagePainter(model = photoUri),
                    contentDescription = stringResource(R.string.photo_preview_desc),
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.FillWidth,
                    alignment = Alignment.TopCenter
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row {
            extraButtons?.invoke()
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = { onSubmit(title, content, audioUri, photoUri) },
            ) {
                Text(text = submitButtonText)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun DiaryEntryFormPreview() {
    DiaryAppTheme {
        DiaryEntryForm(
            initialTitle = "Sample Title",
            initialContent = "This is a sample content for the diary entry.",
            initialAudioUri = "dummy_audio_uri",
            photoUri = null,
            submitButtonText = stringResource(id = R.string.save),
            onSubmit = { _, _, _, _ -> },
            onPhotoClick = {},
            latitude = 52.0,
            longitude = 21.0
        )
    }
}
