package pl.edu.pja.kdudek.diaryapp.ui.view

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import pl.edu.pja.kdudek.diaryapp.ui.theme.DiaryAppTheme
import java.io.File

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

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (!isRecording) {
                if (audioUri == null) {
                    Button(onClick = {
                        val permission = Manifest.permission.RECORD_AUDIO
                        if (ContextCompat.checkSelfPermission(
                                context,
                                permission
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            ActivityCompat.requestPermissions(
                                context.findActivity(),
                                arrayOf(permission),
                                0
                            )
                        }
                        if (ContextCompat.checkSelfPermission(
                                context,
                                permission
                            ) == PackageManager.PERMISSION_GRANTED
                        ) {
                            try {
                                val outputFile = File(
                                    context.cacheDir,
                                    "audio_temp_${System.currentTimeMillis()}.m4a"
                                )
                                @Suppress("DEPRECATION")
                                mediaRecorder = MediaRecorder().apply {
                                    setAudioSource(MediaRecorder.AudioSource.MIC)
                                    setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                                    setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                                    setOutputFile(outputFile.absolutePath)
                                    prepare()
                                    start()
                                }
                                audioUri = File(outputFile.absolutePath).toUri().toString()
                                isRecording = true
                            } catch (_: Exception) {
                                Toast.makeText(
                                    context,
                                    "Failed to start recording. Please try again.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = "Start Recording"
                        )
                    }
                } else {
                    Button(onClick = {
                        try {
                            mediaPlayer?.release()
                            mediaPlayer = MediaPlayer().apply {
                                setDataSource(context, audioUri!!.toUri())
                                setOnPreparedListener { it.start() }
                                setOnCompletionListener { mp ->
                                    mp.release()
                                    mediaPlayer = null
                                }
                                prepareAsync()
                            }
                        } catch (_: Exception) {
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "Play Recording"
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        mediaRecorder?.let {
                            try {
                                it.stop()
                            } catch (_: Exception) {
                            }
                            it.release()
                        }
                        mediaRecorder = null
                        mediaPlayer?.let {
                            it.stop()
                            it.release()
                        }
                        mediaPlayer = null
                        audioUri?.let { uriPath ->
                            val file = File(uriPath)
                            if (file.exists()) file.delete()
                        }
                        audioUri = null
                        isRecording = false
                    }) {
                        Icon(
                            imageVector = Icons.Filled.Delete,
                            contentDescription = "Delete Recording"
                        )
                    }
                }
            } else {
                Button(onClick = {
                    mediaRecorder?.apply {
                        try {
                            stop()
                        } catch (_: Exception) {
                            Toast.makeText(
                                context,
                                "Failed to stop recording. Please try again.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                        release()
                    }
                    mediaRecorder = null
                    isRecording = false
                }) {
                    Icon(
                        imageVector = Icons.Filled.Stop,
                        contentDescription = "Stop Recording"
                    )
                }
            }
        }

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
