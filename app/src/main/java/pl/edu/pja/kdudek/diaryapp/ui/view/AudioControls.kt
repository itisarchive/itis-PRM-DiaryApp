package pl.edu.pja.kdudek.diaryapp.ui.view

import android.media.MediaPlayer
import android.media.MediaRecorder
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import pl.edu.pja.kdudek.diaryapp.R
import pl.edu.pja.kdudek.diaryapp.ui.theme.DiaryAppTheme
import pl.edu.pja.kdudek.diaryapp.util.AudioHandler

@Composable
internal fun AudioControls(
    audioUri: String?,
    onAudioUriChange: (String?) -> Unit,
    isRecording: Boolean,
    onIsRecordingChange: (Boolean) -> Unit,
    mediaRecorder: MediaRecorder?,
    onMediaRecorderChange: (MediaRecorder?) -> Unit,
    mediaPlayer: MediaPlayer?,
    onMediaPlayerChange: (MediaPlayer?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        if (!isRecording) {
            if (audioUri == null) {
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        AudioHandler.startRecording(
                            context = context,
                            onMediaRecorderChange = onMediaRecorderChange,
                            onAudioUriChange = onAudioUriChange,
                            onIsRecordingChange = onIsRecordingChange
                        )
                    }) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = stringResource(id = R.string.start_recording_desc)
                    )
                }
            } else {
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        AudioHandler.playRecording(
                            context = context,
                            audioUri = audioUri,
                            currentPlayer = mediaPlayer,
                            onMediaPlayerChange = onMediaPlayerChange
                        )
                    }) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = stringResource(id = R.string.play_recording_desc)
                    )
                }
                Spacer(modifier = Modifier.weight(0.1f))
                Button(
                    modifier = Modifier.weight(1f),
                    onClick = {
                        AudioHandler.deleteRecording(
                            mediaRecorder = mediaRecorder,
                            onMediaRecorderChange = onMediaRecorderChange,
                            mediaPlayer = mediaPlayer,
                            onMediaPlayerChange = onMediaPlayerChange,
                            audioUri = audioUri,
                            onAudioUriChange = onAudioUriChange,
                            onIsRecordingChange = onIsRecordingChange
                        )
                    }) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = stringResource(id = R.string.delete_recording_desc)
                    )
                }
            }
        } else {
            Button(
                modifier = Modifier.weight(1f),
                onClick = {
                    AudioHandler.stopRecording(
                        context = context,
                        mediaRecorder = mediaRecorder,
                        onMediaRecorderChange = onMediaRecorderChange,
                        onIsRecordingChange = onIsRecordingChange
                    )
                }) {
                Icon(
                    imageVector = Icons.Filled.Stop,
                    contentDescription = stringResource(id = R.string.stop_recording_desc)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AudioControlsPreview() {
    DiaryAppTheme {
        AudioControls(
            audioUri = "dummy_audio_uri",
            onAudioUriChange = {},
            isRecording = false,
            onIsRecordingChange = {},
            mediaRecorder = null,
            onMediaRecorderChange = {},
            mediaPlayer = null,
            onMediaPlayerChange = {}
        )
    }
}
