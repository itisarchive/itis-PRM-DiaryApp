package pl.edu.pja.kdudek.diaryapp.ui.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.core.graphics.createBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import pl.edu.pja.kdudek.diaryapp.ui.model.Drawing

class PhotoEditViewModel : ViewModel() {
    val image = MutableStateFlow<Bitmap?>(null)
    val drawings = MutableStateFlow(listOf<Drawing>())
    var currentColor = MutableStateFlow(Color.Red)
    var currentStrokeWidth = MutableStateFlow(5f)

    fun loadImage(context: Context, uri: Uri) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                context.contentResolver.openInputStream(uri)?.use { input ->
                    val bmp = BitmapFactory.decodeStream(input)
                    image.update { bmp }
                }
            }
        }
    }

    fun addDrawing(path: Path) {
        drawings.update { it + Drawing(path, currentColor.value, currentStrokeWidth.value) }
    }

    fun undoLast() {
        drawings.update { it.dropLast(1) }
    }

    fun clearAll() {
        drawings.update { emptyList() }
    }

    fun saveImage(context: Context, targetUri: Uri, onSaved: () -> Unit) {
        viewModelScope.launch {
            val baseImage = image.value ?: return@launch
            val resultBitmap =
                createBitmap(baseImage.width, baseImage.height)
            val canvas = Canvas(resultBitmap)
            withContext(Dispatchers.Default) {
                canvas.drawBitmap(baseImage, 0f, 0f, Paint())
                drawings.value.forEach { drawing ->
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
}
