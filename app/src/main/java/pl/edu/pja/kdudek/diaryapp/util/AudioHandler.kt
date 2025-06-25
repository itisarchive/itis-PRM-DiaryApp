package pl.edu.pja.kdudek.diaryapp.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import pl.edu.pja.kdudek.diaryapp.R
import java.io.File

object AudioHandler {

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
            try {
                val outputFile =
                    File(context.cacheDir, "audio_temp_${'$'}{System.currentTimeMillis()}.m4a")

                @Suppress("DEPRECATION")
                val recorder = MediaRecorder().apply {
                    setAudioSource(MediaRecorder.AudioSource.MIC)
                    setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                    setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                    setOutputFile(outputFile.absolutePath)
                    prepare()
                    start()
                }
                onMediaRecorderChange(recorder)
                onAudioUriChange(File(outputFile.absolutePath).toUri().toString())
                onIsRecordingChange(true)
            } catch (e: Exception) {
                LogHelper.e(javaClass.simpleName, "Failed to start recording", e)
                Toast.makeText(
                    context,
                    context.getString(R.string.error_start_recording),
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    fun playRecording(
        context: Context,
        audioUri: String,
        currentPlayer: MediaPlayer?,
        onMediaPlayerChange: (MediaPlayer?) -> Unit
    ) {
        try {
            currentPlayer?.release()
            val player = MediaPlayer().apply {
                setDataSource(context, audioUri.toUri())
                setOnPreparedListener { it.start() }
                setOnCompletionListener { mp ->
                    mp.release()
                    onMediaPlayerChange(null)
                }
                prepareAsync()
            }
            onMediaPlayerChange(player)
        } catch (e: Exception) {
            LogHelper.e(javaClass.simpleName, "Failed to play recording", e)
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
        mediaRecorder?.let {
            try {
                it.stop()
            } catch (e: Exception) {
                LogHelper.e(javaClass.simpleName, "Failed to stop and release recorder", e)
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
        mediaRecorder?.apply {
            try {
                stop()
            } catch (e: Exception) {
                LogHelper.e(javaClass.simpleName, "Failed to stop recording", e)
                Toast.makeText(
                    context,
                    context.getString(R.string.error_stop_recording),
                    Toast.LENGTH_LONG
                ).show()
            }
            release()
        }
        onMediaRecorderChange(null)
        onIsRecordingChange(false)
    }
}
