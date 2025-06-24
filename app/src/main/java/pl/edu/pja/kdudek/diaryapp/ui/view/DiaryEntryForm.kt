package pl.edu.pja.kdudek.diaryapp.ui.view

import android.media.MediaPlayer
import android.media.MediaRecorder
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import pl.edu.pja.kdudek.diaryapp.ui.theme.DiaryAppTheme
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper

@Composable
internal fun DiaryEntryForm(
    initialTitle: String,
    initialContent: String,
    initialAudioUri: String? = null,
    submitButtonText: String,
    onSubmit: (String, String, String?) -> Unit,
    extraButtons: @Composable (() -> Unit)? = null
) {
    var title by remember { mutableStateOf(initialTitle) }
    var content by remember { mutableStateOf(initialContent) }
    var audioUri by remember { mutableStateOf(initialAudioUri) }
    var isRecording by remember { mutableStateOf(false) }
    var mediaRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize()
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("Content") },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )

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

        Spacer(modifier = Modifier.height(16.dp))
        Row {
            extraButtons?.invoke()
            Spacer(modifier = Modifier.weight(1f))
            Button(
                onClick = { onSubmit(title, content, audioUri) },
            ) {
                Text(text = submitButtonText)
            }
        }
    }
}

fun Context.findActivity(): Activity {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    throw IllegalStateException("Permissions should be requested in an Activity context")
}

@Preview(showBackground = true)
@Composable
private fun DiaryEntryFormPreview() {
    DiaryAppTheme {
        DiaryEntryForm(
            initialTitle = "Sample Title",
            initialContent = "This is a sample content for the diary entry.",
            submitButtonText = "Save",
            onSubmit = { _, _, _ -> }
        )
    }
}
