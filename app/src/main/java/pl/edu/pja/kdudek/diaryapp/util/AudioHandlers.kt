package pl.edu.pja.kdudek.diaryapp.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.widget.Toast
import pl.edu.pja.kdudek.diaryapp.util.LogHelper
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import java.io.File

private const val TAG = "AudioHandlers"

// MediaRecorder is flagged as deprecated from API 34. For now it is still
// supported and stable so this app continues to use it. A future improvement
// could migrate to `androidx.media3`'s recording APIs when they mature.

fun startRecording(
    context: Context,
    onMediaRecorderChange: (MediaRecorder?) -> Unit,
    onAudioUriChange: (String?) -> Unit,
    onIsRecordingChange: (Boolean) -> Unit
) {
    val permission = Manifest.permission.RECORD_AUDIO
    if (ContextCompat.checkSelfPermission(
            context,
            permission
        ) != PackageManager.PERMISSION_GRANTED
    ) {
        ActivityCompat.requestPermissions(context.findActivity(), arrayOf(permission), 0)
    }
    if (ContextCompat.checkSelfPermission(
            context,
            permission
        ) == PackageManager.PERMISSION_GRANTED
    ) {
        var recorder: MediaRecorder? = null
        val outputFile = File(
            context.cacheDir,
            "audio_temp_${'$'}{System.currentTimeMillis()}.m4a"
        )
        try {
            @Suppress("DEPRECATION")
            MediaRecorder().apply {
                recorder = this
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(outputFile.absolutePath)
                prepare()
                start()
            }
            // The caller takes ownership of the MediaRecorder and must release it
            onMediaRecorderChange(recorder)
            recorder = null
            onAudioUriChange(outputFile.toUri().toString())
            onIsRecordingChange(true)
        } catch (e: Exception) {
            LogHelper.e(TAG, "Failed to start recording", e)
            Toast.makeText(
                context,
                "Failed to start recording. Please try again.",
                Toast.LENGTH_LONG
            ).show()
        } finally {
            // Ensure recorder is freed if setup failed
            recorder?.release()
        }
    }
}

fun playRecording(
    context: Context,
    audioUri: String,
    currentPlayer: MediaPlayer?,
    onMediaPlayerChange: (MediaPlayer?) -> Unit
) {
    var player: MediaPlayer? = null
    try {
        currentPlayer?.release()
        player = MediaPlayer().apply {
            setDataSource(context, audioUri.toUri())
            setOnPreparedListener { it.start() }
            setOnCompletionListener { mp ->
                mp.release()
                onMediaPlayerChange(null)
            }
            prepareAsync()
        }
        // The caller is responsible for releasing this MediaPlayer later
        onMediaPlayerChange(player)
        player = null
    } catch (e: Exception) {
        LogHelper.e(TAG, "Failed to play recording", e)
    } finally {
        // Release the player if setup did not complete successfully
        player?.release()
    }
    }
}

fun deleteRecording(
    mediaRecorder: MediaRecorder?,
    onMediaRecorderChange: (MediaRecorder?) -> Unit,
    mediaPlayer: MediaPlayer?,
    onMediaPlayerChange: (MediaPlayer?) -> Unit,
    audioUri: String?,
    onAudioUriChange: (String?) -> Unit,
    onIsRecordingChange: (Boolean) -> Unit
) {
    // Stop and release any active recorder/player before clearing state
    mediaRecorder?.let {
        try {
            it.stop()
        } catch (e: Exception) {
            LogHelper.e(TAG, "Failed to stop and release recorder", e)
        }
        it.release()
    }
    onMediaRecorderChange(null)
    mediaPlayer?.let {
        it.stop()
        it.release()
    }
    onMediaPlayerChange(null)
    audioUri?.let { uriPath ->
        val file = File(uriPath)
        if (file.exists()) file.delete()
    }
    onAudioUriChange(null)
    onIsRecordingChange(false)
}

fun stopRecording(
    context: Context,
    mediaRecorder: MediaRecorder?,
    onMediaRecorderChange: (MediaRecorder?) -> Unit,
    onIsRecordingChange: (Boolean) -> Unit
) {
    // Stop recording if active and free the recorder
    mediaRecorder?.apply {
        try {
            stop()
        } catch (e: Exception) {
            LogHelper.e(TAG, "Failed to stop recording", e)
            Toast.makeText(
                context,
                "Failed to stop recording. Please try again.",
                Toast.LENGTH_LONG
            ).show()
        }
        release()
    }
    onMediaRecorderChange(null)
    onIsRecordingChange(false)
}
