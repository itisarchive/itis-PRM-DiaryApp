package pl.edu.pja.kdudek.diaryapp.ui.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.createBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import pl.edu.pja.kdudek.diaryapp.ui.model.Drawing
import pl.edu.pja.kdudek.diaryapp.ui.state.PhotoEditState
import java.net.URL

class PhotoEditViewModel : ViewModel() {

    private val _state = MutableStateFlow<PhotoEditState>(emptyState())
    val state: StateFlow<PhotoEditState> = _state.asStateFlow()

    fun loadImage(context: Context, uri: Uri) {
        viewModelScope.launch {
            val previous = _state.value
            _state.value = PhotoEditState.Loading
            val bmp = withContext(Dispatchers.IO) {
                when (uri.scheme) {
                    "http", "https" -> {
                        runCatching {
                            val bytes = FirebaseStorage.getInstance()
                                .getReferenceFromUrl(uri.toString())
                                .getBytes(10 * 1024 * 1024)
                                .await()
                            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                        }.getOrElse {
                            URL(uri.toString()).openStream().use { BitmapFactory.decodeStream(it) }
                        }
                    }

                    else -> context.contentResolver.openInputStream(uri)?.use {
                        BitmapFactory.decodeStream(it)
                    }
                }
            }
            val drawings = (previous as? PhotoEditState.Data)?.drawings ?: emptyList()
            val color = (previous as? PhotoEditState.Data)?.currentColor ?: Color.Red
            val stroke = (previous as? PhotoEditState.Data)?.currentStrokeWidth ?: 5f
            _state.value = PhotoEditState.Data(
                image = bmp,
                drawings = drawings,
                currentColor = color,
                currentStrokeWidth = stroke
            )
        }
    }

    fun addDrawing(path: Path) {
        val current = _state.value as? PhotoEditState.Data ?: return
        _state.update {
            current.copy(
                drawings = current.drawings + Drawing(
                    path = path,
                    color = current.currentColor,
                    strokeWidth = current.currentStrokeWidth
                )
            )
        }
    }

    fun undoLast() {
        val current = _state.value as? PhotoEditState.Data ?: return
        _state.update { current.copy(drawings = current.drawings.dropLast(1)) }
    }

    fun clearAll() {
        val current = _state.value as? PhotoEditState.Data ?: return
        _state.update { current.copy(drawings = emptyList()) }
    }

    fun setColor(color: Color) {
        val current = _state.value as? PhotoEditState.Data ?: return
        _state.update { current.copy(currentColor = color) }
    }

    fun setStrokeWidth(width: Float) {
        val current = _state.value as? PhotoEditState.Data ?: return
        _state.update { current.copy(currentStrokeWidth = width) }
    }

    fun saveImage(context: Context, targetUri: Uri, onSaved: () -> Unit) {
        viewModelScope.launch {
            val current = _state.value as? PhotoEditState.Data ?: return@launch
            val baseImage = current.image ?: return@launch
            val resultBitmap =
                createBitmap(baseImage.width, baseImage.height)
            val canvas = Canvas(resultBitmap)
            withContext(Dispatchers.Default) {
                canvas.drawBitmap(baseImage, 0f, 0f, Paint())
                current.drawings.forEach { drawing ->
                    val paint = Paint().apply {
                        color = drawing.color.toArgb()
                        strokeWidth = drawing.strokeWidth
                        style = Paint.Style.STROKE
                        strokeCap = Paint.Cap.ROUND
                        strokeJoin = Paint.Join.ROUND
                        isAntiAlias = true
                    }
                    canvas.drawPath(drawing.path.asAndroidPath(), paint)
                }
            }
            withContext(Dispatchers.IO) {
                context.contentResolver.openOutputStream(targetUri)?.use { output ->
                    resultBitmap.compress(Bitmap.CompressFormat.JPEG, 90, output)
                }
            }
            onSaved()
        }
    }

    private fun emptyState() = PhotoEditState.Data(
        image = null,
        drawings = emptyList(),
        currentColor = Color.Red,
        currentStrokeWidth = 5f
    )

    fun reset() {
        _state.value = emptyState()
    }
}
